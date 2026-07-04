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
public class EmojiPackService implements ImageServiceStrategy {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Value("${image.bing.api-key:}")
    private String apiKey;

    public EmojiPackService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ImageTypeEnum getType() {
        return ImageTypeEnum.EMOJI;
    }

    @Override
    public ImageGenerateResult generate(ImageRequirement request) throws Exception {
        if (!StringUtils.hasText(apiKey)) {
            return fallbackEmoji(request);
        }
        String query = URLEncoder.encode(
                (StringUtils.hasText(request.getKeywords()) ? request.getKeywords() : "emoji") + " meme",
                StandardCharsets.UTF_8);
        String url = "https://api.bing.microsoft.com/v7.0/images/search?q=" + query + "&count=1&safeSearch=Moderate";
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Ocp-Apim-Subscription-Key", apiKey)
                .GET()
                .timeout(Duration.ofSeconds(15))
                .build();
        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Bing Image API 错误");
        }
        JsonNode root = objectMapper.readTree(response.body());
        JsonNode value = root.path("value");
        if (!value.isArray() || value.isEmpty()) {
            return fallbackEmoji(request);
        }
        return ImageGenerateResult.builder()
                .sourceUrl(value.get(0).path("contentUrl").asText())
                .build();
    }

    private ImageGenerateResult fallbackEmoji(ImageRequirement request) {
        String seed = request.getPlaceholder().replaceAll("\\W", "");
        return ImageGenerateResult.builder()
                .sourceUrl("https://picsum.photos/seed/emoji" + seed + "/400/400")
                .build();
    }
}
