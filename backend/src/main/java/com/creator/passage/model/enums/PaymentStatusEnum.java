package com.creator.passage.model.enums;

import lombok.Getter;

@Getter
public enum PaymentStatusEnum {

    PENDING("pending", "待支付"),
    PAID("paid", "已支付"),
    FAILED("failed", "失败");

    private final String value;
    private final String text;

    PaymentStatusEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }
}
