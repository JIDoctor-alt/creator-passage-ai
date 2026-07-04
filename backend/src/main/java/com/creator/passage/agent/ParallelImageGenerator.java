package com.creator.passage.agent;

import com.creator.passage.annotation.AgentExecution;
import com.creator.passage.image.service.ImageService;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.dto.agent.ImageResult;
import com.creator.passage.model.enums.ImageTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Component
public class ParallelImageGenerator {

    private final ImageService imageService;
    private final Executor agentExecutor;

    public ParallelImageGenerator(
            ImageService imageService,
            @Qualifier("agentExecutor") Executor agentExecutor) {
        this.imageService = imageService;
        this.agentExecutor = agentExecutor;
    }

    @AgentExecution(agentName = "ParallelImageGenerator")
    public List<ImageResult> generateParallel(List<ImageRequirement> requirements, Long articleId, SseEmitter emitter) {
        List<CompletableFuture<ImageResult>> futures = requirements.stream()
                .map(req -> CompletableFuture.supplyAsync(() -> generateOne(req, articleId, emitter), agentExecutor))
                .toList();

        return futures.stream()
                .map(CompletableFuture::join)
                .toList();
    }

    private ImageResult generateOne(ImageRequirement requirement, Long articleId, SseEmitter emitter) {
        String url = imageService.generateAndSave(requirement, articleId);
        ImageTypeEnum type = requirement.getType() != null ? requirement.getType() : ImageTypeEnum.PHOTO;

        ImageResult result = ImageResult.builder()
                .placeholder(requirement.getPlaceholder())
                .url(url)
                .type(type.getValue())
                .build();

        try {
            emitter.send(SseEmitter.event()
                    .name("image")
                    .data(result));
        } catch (Exception e) {
            log.warn("SSE push image failed: {}", e.getMessage());
        }

        return result;
    }
}
