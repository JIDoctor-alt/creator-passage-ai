package com.creator.passage.model.enums;

import lombok.Getter;

@Getter
public enum ImageTypeEnum {

    PHOTO("photo", "摄影图"),
    DIAGRAM("diagram", "概念示意图"),
    ICON("icon", "图标"),
    FLOWCHART("flowchart", "流程图"),
    EMOJI("emoji", "表情包"),
    AI_GENERATED("ai_generated", "AI 生图"),
    FALLBACK("fallback", "降级占位");

    private final String value;
    private final String text;

    ImageTypeEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }
}
