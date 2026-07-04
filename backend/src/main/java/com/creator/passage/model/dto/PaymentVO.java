package com.creator.passage.model.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PaymentVO {

    private Long id;
    private Integer amount;
    private String currency;
    private String status;
    private String planType;
    private LocalDateTime createTime;
}
