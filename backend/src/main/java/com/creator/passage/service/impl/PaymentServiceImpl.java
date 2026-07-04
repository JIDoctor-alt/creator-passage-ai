package com.creator.passage.service.impl;

import com.creator.passage.common.BusinessException;
import com.creator.passage.common.ErrorCode;
import com.creator.passage.mapper.PaymentMapper;
import com.creator.passage.model.dto.CheckoutResponse;
import com.creator.passage.model.dto.PaymentVO;
import com.creator.passage.model.dto.VipPlanVO;
import com.creator.passage.model.entity.Payment;
import com.creator.passage.model.entity.User;
import com.creator.passage.model.enums.PaymentStatusEnum;
import com.creator.passage.model.enums.UserRoleEnum;
import com.creator.passage.payment.config.StripeProperties;
import com.creator.passage.service.PaymentService;
import com.creator.passage.service.UserService;
import com.mybatisflex.core.query.QueryWrapper;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final UserService userService;
    private final StripeProperties stripeProperties;

    @Value("${user.quota.daily-limit:3}")
    private int dailyLimit;

    @Value("${user.quota.vip-daily-limit:100}")
    private int vipDailyLimit;

    @PostConstruct
    void initStripe() {
        if (stripeProperties.isConfigured()) {
            Stripe.apiKey = stripeProperties.getApiKey();
        }
    }

    @Override
    public VipPlanVO getVipPlan(User user) {
        userService.refreshVipStatus(user);
        boolean isVip = UserRoleEnum.VIP.getValue().equals(user.getRole());
        StripeProperties.VipPlan plan = stripeProperties.getVip();
        return VipPlanVO.builder()
                .name(plan.getProductName())
                .amount(plan.getAmount())
                .currency(plan.getCurrency())
                .priceDisplay("$" + (plan.getAmount() / 100.0))
                .durationDays(plan.getDurationDays())
                .dailyQuota(vipDailyLimit)
                .normalDailyQuota(dailyLimit)
                .benefits(List.of(
                        "每日 " + vipDailyLimit + " 次 AI 创作（普通用户 " + dailyLimit + " 次）",
                        "全部 7 种配图策略",
                        "Nano Banana AI 生图",
                        "优先队列处理"
                ))
                .currentVip(isVip)
                .vipExpireTime(user.getVipExpireTime())
                .build();
    }

    @Override
    @Transactional
    public CheckoutResponse createCheckoutSession(User user) {
        if (!stripeProperties.isConfigured()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "Stripe 未配置，请设置 STRIPE_SECRET_KEY");
        }
        userService.refreshVipStatus(user);
        if (UserRoleEnum.VIP.getValue().equals(user.getRole())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "您已是 VIP 会员");
        }

        StripeProperties.VipPlan plan = stripeProperties.getVip();
        Payment payment = Payment.builder()
                .userId(user.getId())
                .amount((int) plan.getAmount())
                .currency(plan.getCurrency())
                .status(PaymentStatusEnum.PENDING.getValue())
                .planType("vip_monthly")
                .build();
        paymentMapper.insert(payment);

        try {
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(stripeProperties.getSuccessUrl() + "&session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl(stripeProperties.getCancelUrl())
                    .putMetadata("userId", String.valueOf(user.getId()))
                    .putMetadata("paymentId", String.valueOf(payment.getId()))
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setQuantity(1L)
                            .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                    .setCurrency(plan.getCurrency())
                                    .setUnitAmount(plan.getAmount())
                                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                            .setName(plan.getProductName())
                                            .setDescription("VIP 会员 " + plan.getDurationDays() + " 天")
                                            .build())
                                    .build())
                            .build())
                    .build();

            Session session = Session.create(params);

            payment.setStripeSessionId(session.getId());
            paymentMapper.update(payment);

            return CheckoutResponse.builder()
                    .checkoutUrl(session.getUrl())
                    .sessionId(session.getId())
                    .build();
        } catch (Exception e) {
            log.error("Create Stripe session failed", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "创建支付会话失败");
        }
    }

    @Override
    @Transactional
    public void handleWebhook(String payload, String signatureHeader) {
        if (stripeProperties.getWebhookSecret() == null || stripeProperties.getWebhookSecret().isBlank()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "Webhook Secret 未配置");
        }
        Event event;
        try {
            event = Webhook.constructEvent(payload, signatureHeader, stripeProperties.getWebhookSecret());
        } catch (SignatureVerificationException e) {
            log.warn("Stripe webhook signature invalid");
            throw new BusinessException(ErrorCode.NO_AUTH, "Webhook 签名校验失败");
        }

        if (!"checkout.session.completed".equals(event.getType())) {
            return;
        }

        Session session = null;
        if (event.getDataObjectDeserializer().getObject().isPresent()) {
            session = (Session) event.getDataObjectDeserializer().getObject().get();
        }
        if (session == null) {
            return;
        }

        completePayment(session.getId(), session.getMetadata());
    }

    @Transactional
    protected void completePayment(String sessionId, Map<String, String> metadata) {
        Payment payment = paymentMapper.selectOneByQuery(
                QueryWrapper.create().where("stripe_session_id = ?", sessionId));
        if (payment == null) {
            log.warn("Payment not found for session {}", sessionId);
            return;
        }
        if (PaymentStatusEnum.PAID.getValue().equals(payment.getStatus())) {
            log.info("Payment already processed, sessionId={}", sessionId);
            return;
        }

        payment.setStatus(PaymentStatusEnum.PAID.getValue());
        paymentMapper.update(payment);

        Long userId = payment.getUserId();
        if (metadata != null && metadata.get("userId") != null) {
            userId = Long.parseLong(metadata.get("userId"));
        }
        userService.upgradeToVip(userId, stripeProperties.getVip().getDurationDays());
        log.info("VIP upgraded for userId={}, sessionId={}", userId, sessionId);
    }

    @Override
    public List<PaymentVO> listMyPayments(User user) {
        List<Payment> payments = paymentMapper.selectListByQuery(
                QueryWrapper.create()
                        .where("user_id = ?", user.getId())
                        .orderBy("create_time", false));
        return payments.stream().map(p -> PaymentVO.builder()
                .id(p.getId())
                .amount(p.getAmount())
                .currency(p.getCurrency())
                .status(p.getStatus())
                .planType(p.getPlanType())
                .createTime(p.getCreateTime())
                .build()).toList();
    }
}
