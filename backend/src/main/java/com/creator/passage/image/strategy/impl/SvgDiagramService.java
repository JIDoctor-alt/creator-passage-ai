package com.creator.passage.image.strategy.impl;

import com.creator.passage.image.model.ImageGenerateResult;
import com.creator.passage.image.strategy.ImageServiceStrategy;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.enums.ImageTypeEnum;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

@Component
public class SvgDiagramService implements ImageServiceStrategy {

    @Override
    public ImageTypeEnum getType() {
        return ImageTypeEnum.DIAGRAM;
    }

    @Override
    public ImageGenerateResult generate(ImageRequirement request) {
        String title = StringUtils.hasText(request.getDescription()) ? request.getDescription() : "概念图";
        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="800" height="450" viewBox="0 0 800 450">
                  <rect width="800" height="450" fill="#f0f5ff"/>
                  <rect x="300" y="40" width="200" height="60" rx="8" fill="#1677ff"/>
                  <text x="400" y="78" text-anchor="middle" fill="white" font-size="18" font-family="sans-serif">%s</text>
                  <line x1="400" y1="100" x2="400" y2="160" stroke="#1677ff" stroke-width="2"/>
                  <rect x="150" y="160" width="140" height="50" rx="6" fill="#69b1ff"/>
                  <rect x="330" y="160" width="140" height="50" rx="6" fill="#69b1ff"/>
                  <rect x="510" y="160" width="140" height="50" rx="6" fill="#69b1ff"/>
                  <text x="220" y="192" text-anchor="middle" fill="white" font-size="14" font-family="sans-serif">输入</text>
                  <text x="400" y="192" text-anchor="middle" fill="white" font-size="14" font-family="sans-serif">处理</text>
                  <text x="580" y="192" text-anchor="middle" fill="white" font-size="14" font-family="sans-serif">输出</text>
                </svg>
                """.formatted(escapeXml(title));
        return ImageGenerateResult.builder()
                .data(svg.getBytes(StandardCharsets.UTF_8))
                .contentType("image/svg+xml")
                .fileExtension("svg")
                .build();
    }

    private String escapeXml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
