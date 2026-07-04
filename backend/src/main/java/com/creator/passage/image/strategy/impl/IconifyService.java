package com.creator.passage.image.strategy.impl;

import com.creator.passage.image.model.ImageGenerateResult;
import com.creator.passage.image.strategy.ImageServiceStrategy;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.enums.ImageTypeEnum;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
public class IconifyService implements ImageServiceStrategy {

    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Override
    public ImageTypeEnum getType() {
        return ImageTypeEnum.ICON;
    }

    @Override
    public ImageGenerateResult generate(ImageRequirement request) throws Exception {
        String keywords = StringUtils.hasText(request.getKeywords()) ? request.getKeywords() : "star";
        String icon = mapKeywordToIcon(keywords);
        String url = "https://api.iconify.design/" + icon + ".svg?height=128&color=%231677ff";
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .timeout(Duration.ofSeconds(10))
                .build();
        HttpResponse<byte[]> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Iconify 获取失败");
        }
        return ImageGenerateResult.builder()
                .data(response.body())
                .contentType("image/svg+xml")
                .fileExtension("svg")
                .build();
    }

    private String mapKeywordToIcon(String keywords) {
        String lower = keywords.toLowerCase();
        if (lower.contains("用户") || lower.contains("user")) return "mdi:account";
        if (lower.contains("数据") || lower.contains("data")) return "mdi:database";
        if (lower.contains("安全") || lower.contains("security")) return "mdi:shield-check";
        if (lower.contains("云") || lower.contains("cloud")) return "mdi:cloud";
        return "mdi:star";
    }
}
