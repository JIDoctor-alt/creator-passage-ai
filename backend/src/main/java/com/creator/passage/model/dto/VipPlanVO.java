package com.creator.passage.model.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class VipPlanVO {

    private String name;
    private long amount;
    private String currency;
    private String priceDisplay;
    private int durationDays;
    private int dailyQuota;
    private int normalDailyQuota;
    private List<String> benefits;
    private boolean currentVip;
    private LocalDateTime vipExpireTime;
}
