package com.creator.passage.model.enums;

import lombok.Getter;

@Getter
public enum ArticlePhaseEnum {

    TITLE_GENERATING("title_generating", "标题生成中"),
    TITLE_CONFIRM("title_confirm", "待确认标题"),
    OUTLINE_GENERATING("outline_generating", "大纲生成中"),
    OUTLINE_EDIT("outline_edit", "待编辑大纲"),
    CONTENT_GENERATING("content_generating", "正文生成中"),
    IMAGE_PROCESSING("image_processing", "配图处理中"),
    MERGING("merging", "图文合并中"),
    COMPLETED("completed", "已完成"),
    FAILED("failed", "生成失败");

    private final String value;
    private final String text;

    ArticlePhaseEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }

    public static ArticlePhaseEnum fromValue(String value) {
        for (ArticlePhaseEnum phase : values()) {
            if (phase.value.equals(value)) {
                return phase;
            }
        }
        return TITLE_GENERATING;
    }
}
