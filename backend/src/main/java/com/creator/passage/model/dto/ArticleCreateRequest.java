package com.creator.passage.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ArticleCreateRequest {

    @NotBlank(message = "主题不能为空")
    @Size(max = 256, message = "主题最多 256 字")
    private String topic;

    private String style = "professional";
}
