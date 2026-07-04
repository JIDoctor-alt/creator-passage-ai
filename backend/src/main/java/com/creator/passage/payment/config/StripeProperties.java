package com.creator.passage.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "stripe")
public class StripeProperties {

    private String apiKey;
    private String webhookSecret;
    private String successUrl;
    private String cancelUrl;
    private VipPlan vip = new VipPlan();

    @Data
    public static class VipPlan {
        private String productName = "Creator Passage VIP";
        private long amount = 999;
        private String currency = "usd";
        private int durationDays = 30;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
