package com.creator.passage.controller;

import com.creator.passage.annotation.AuthCheck;
import com.creator.passage.common.Result;
import com.creator.passage.model.dto.CheckoutResponse;
import com.creator.passage.model.dto.PaymentVO;
import com.creator.passage.model.dto.VipPlanVO;
import com.creator.passage.model.entity.User;
import com.creator.passage.service.PaymentService;
import com.creator.passage.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    @GetMapping("/vip-plan")
    @AuthCheck
    public Result<VipPlanVO> getVipPlan(HttpServletRequest request) {
        User user = userService.refreshAndGetUser(request);
        return Result.success(paymentService.getVipPlan(user));
    }

    @PostMapping("/create-checkout")
    @AuthCheck
    public Result<CheckoutResponse> createCheckout(HttpServletRequest request) {
        User user = userService.refreshAndGetUser(request);
        return Result.success(paymentService.createCheckoutSession(user));
    }

    /** Stripe Webhook，无需登录，需验签 */
    @PostMapping("/webhook")
    public ResponseEntity<String> webhook(
            @RequestBody String payload,
            @RequestHeader(value = "Stripe-Signature", required = false) String signature) {
        paymentService.handleWebhook(payload, signature);
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/list")
    @AuthCheck
    public Result<List<PaymentVO>> listPayments(HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        return Result.success(paymentService.listMyPayments(user));
    }
}
