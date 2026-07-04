package com.creator.passage.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OptimizeOutlineRequest {

    @NotBlank(message = "大纲不能为空")
    private String outline;
}
