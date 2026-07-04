package com.creator.passage.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserQuotaVO {

    private Integer dailyLimit;
    private Integer used;
    private Integer remaining;
}
