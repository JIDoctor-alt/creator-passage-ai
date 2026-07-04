package com.creator.passage.image.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "image.cos")
public class CosProperties {

    private boolean enabled;
    private String secretId;
    private String secretKey;
    private String region;
    private String bucket;
    private String cdnDomain;

    public boolean isConfigured() {
        return enabled
                && secretId != null && !secretId.isBlank()
                && secretKey != null && !secretKey.isBlank()
                && bucket != null && !bucket.isBlank();
    }
}
