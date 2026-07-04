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
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
public class PexelsService implements ImageServiceStrategy {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Value("${image.pexels.api-key:}")
    private String apiKey;

    public PexelsService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ImageTypeEnum getType() {
        return ImageTypeEnum.PHOTO;
    }

    @Override
    public ImageGenerateResult generate(ImageRequirement request) throws Exception {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("Pexels API Key 未配置");
        }
        String query = URLEncoder.encode(
                StringUtils.hasText(request.getKeywords()) ? request.getKeywords() : "nature",
                StandardCharsets.UTF_8);
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.pexels.com/v1/search?query=" + query + "&per_page=1"))
                .header("Authorization", apiKey)
                .GET()
                .timeout(Duration.ofSeconds(15))
                .build();
        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Pexels API 错误: " + response.statusCode());
        }
        JsonNode root = objectMapper.readTree(response.body());
        JsonNode photos = root.path("photos");
        if (!photos.isArray() || photos.isEmpty()) {
            throw new IllegalStateException("Pexels 无搜索结果");
        }
        String url = photos.get(0).path("src").path("large").asText();
        return ImageGenerateResult.builder().sourceUrl(url).build();
    }
}
