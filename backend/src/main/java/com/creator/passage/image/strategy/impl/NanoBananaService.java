package com.creator.passage.image.strategy.impl;

import com.creator.passage.image.model.ImageGenerateResult;
import com.creator.passage.image.strategy.ImageServiceStrategy;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.enums.ImageTypeEnum;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@Component
public class NanoBananaService implements ImageServiceStrategy {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    @Value("${image.nano-banana.api-key:}")
    private String apiKey;

    @Value("${image.nano-banana.api-url:https://api.nanobanana.ai/v1/generate}")
    private String apiUrl;

    public NanoBananaService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ImageTypeEnum getType() {
        return ImageTypeEnum.AI_GENERATED;
    }

    @Override
    public ImageGenerateResult generate(ImageRequirement request) throws Exception {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("Nano Banana API Key 未配置");
        }
        String prompt = StringUtils.hasText(request.getDescription())
                ? request.getDescription()
                : request.getKeywords();
        String body = objectMapper.writeValueAsString(Map.of("prompt", prompt, "size", "1024x576"));
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .timeout(Duration.ofSeconds(60))
                .build();
        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Nano Banana API 错误: " + response.statusCode());
        }
        JsonNode root = objectMapper.readTree(response.body());
        if (root.has("url")) {
            return ImageGenerateResult.builder().sourceUrl(root.get("url").asText()).build();
        }
        if (root.has("data") && root.get("data").has("url")) {
            return ImageGenerateResult.builder().sourceUrl(root.get("data").get("url").asText()).build();
        }
        throw new IllegalStateException("Nano Banana 响应格式未知");
    }
}
