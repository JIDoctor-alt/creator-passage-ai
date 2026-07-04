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
import java.util.Base64;

@Component
public class MermaidService implements ImageServiceStrategy {

    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Override
    public ImageTypeEnum getType() {
        return ImageTypeEnum.FLOWCHART;
    }

    @Override
    public ImageGenerateResult generate(ImageRequirement request) throws Exception {
        String desc = StringUtils.hasText(request.getDescription()) ? request.getDescription() : "流程图";
        String mermaid = """
                flowchart TD
                    A[%s] --> B[处理]
                    B --> C[输出]
                """.formatted(desc.replace("]", ""));
        String encoded = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mermaid.getBytes(StandardCharsets.UTF_8));
        String imageUrl = "https://mermaid.ink/img/" + encoded;
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(imageUrl))
                .GET()
                .timeout(Duration.ofSeconds(20))
                .build();
        HttpResponse<byte[]> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Mermaid 渲染失败");
        }
        return ImageGenerateResult.builder()
                .data(response.body())
                .contentType("image/png")
                .fileExtension("png")
                .build();
    }
}
