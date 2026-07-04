package com.creator.passage.service;

import com.creator.passage.model.dto.CheckoutResponse;
import com.creator.passage.model.dto.PaymentVO;
import com.creator.passage.model.dto.VipPlanVO;
import com.creator.passage.model.entity.User;

import java.util.List;

public interface PaymentService {

    VipPlanVO getVipPlan(User user);

    CheckoutResponse createCheckoutSession(User user);

    void handleWebhook(String payload, String signatureHeader);

    List<PaymentVO> listMyPayments(User user);
}
