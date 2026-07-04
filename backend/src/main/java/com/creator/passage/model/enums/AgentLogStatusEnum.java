package com.creator.passage.model.enums;

import lombok.Getter;

@Getter
public enum AgentLogStatusEnum {

    SUCCESS("success", "成功"),
    FAILED("failed", "失败");

    private final String value;
    private final String text;

    AgentLogStatusEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }
}
