package com.creator.passage.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConfirmTitleRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 256, message = "标题最多 256 字")
    private String title;

    @Size(max = 512, message = "补充描述最多 512 字")
    private String userDescription;
}
