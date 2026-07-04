package com.creator.passage.agent;

import com.creator.passage.annotation.AgentExecution;
import com.creator.passage.model.dto.agent.ImageAnalysisResult;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.enums.ImageTypeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class ImageAnalyzerAgent {

    private static final Pattern PLACEHOLDER_PATTERN =
            Pattern.compile("!\\[(.*?)]\\((image-placeholder-\\d+)\\)");

    private final ChatClient chatClient;

    @AgentExecution(agentName = "ImageAnalyzerAgent")
    public List<ImageRequirement> analyze(String content) {
        List<ImageRequirement> detected = detectFromMarkdown(content);
        if (!detected.isEmpty()) {
            return detected;
        }
        return analyzeByLlm(content);
    }

    private List<ImageRequirement> detectFromMarkdown(String content) {
        List<ImageRequirement> requirements = new ArrayList<>();
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(content);
        while (matcher.find()) {
            String alt = matcher.group(1);
            requirements.add(ImageRequirement.builder()
                    .placeholder(matcher.group(2))
                    .description(alt)
                    .keywords(alt)
                    .type(inferTypeFromAlt(alt))
                    .build());
        }
        return requirements;
    }

    private ImageTypeEnum inferTypeFromAlt(String alt) {
        if (!StringUtils.hasText(alt)) {
            return ImageTypeEnum.PHOTO;
        }
        String lower = alt.toLowerCase();
        if (lower.contains("流程") || lower.contains("flowchart") || lower.contains("flow")) {
            return ImageTypeEnum.FLOWCHART;
        }
        if (lower.contains("图标") || lower.contains("icon")) {
            return ImageTypeEnum.ICON;
        }
        if (lower.contains("表情") || lower.contains("emoji") || lower.contains("梗")) {
            return ImageTypeEnum.EMOJI;
        }
        if (lower.contains("ai") || lower.contains("生成图") || lower.contains("文生图")) {
            return ImageTypeEnum.AI_GENERATED;
        }
        if (lower.contains("概念") || lower.contains("示意") || lower.contains("diagram")) {
            return ImageTypeEnum.DIAGRAM;
        }
        return ImageTypeEnum.PHOTO;
    }

    private List<ImageRequirement> analyzeByLlm(String content) {
        String prompt = """
                分析以下 Markdown 文章中的配图需求，返回 JSON：
                {"requirements": [{"placeholder": "image-placeholder-1", "type": "photo", "keywords": "关键词", "description": "描述"}]}
                
                type 可选值：photo, diagram, icon, flowchart, emoji, ai_generated
                
                文章内容：
                %s
                """.formatted(content);

        ImageAnalysisResult result = chatClient.prompt()
                .user(prompt)
                .call()
                .entity(ImageAnalysisResult.class);

        if (result == null || result.getRequirements() == null) {
            return List.of();
        }

        List<ImageRequirement> requirements = new ArrayList<>();
        for (ImageAnalysisResult.ImageRequirementItem item : result.getRequirements()) {
            requirements.add(ImageRequirement.builder()
                    .placeholder(item.getPlaceholder())
                    .type(parseType(item.getType()))
                    .keywords(item.getKeywords())
                    .description(item.getDescription())
                    .build());
        }
        return requirements;
    }

    private ImageTypeEnum parseType(String typeStr) {
        if (!StringUtils.hasText(typeStr)) {
            return ImageTypeEnum.PHOTO;
        }
        return switch (typeStr.toLowerCase()) {
            case "diagram" -> ImageTypeEnum.DIAGRAM;
            case "icon" -> ImageTypeEnum.ICON;
            case "flowchart" -> ImageTypeEnum.FLOWCHART;
            case "emoji" -> ImageTypeEnum.EMOJI;
            case "ai_generated" -> ImageTypeEnum.AI_GENERATED;
            default -> ImageTypeEnum.PHOTO;
        };
    }
}
