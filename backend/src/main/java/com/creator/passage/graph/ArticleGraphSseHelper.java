package com.creator.passage.graph;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@Slf4j
public final class ArticleGraphSseHelper {

    private ArticleGraphSseHelper() {
    }

    public static void send(Long articleId, String eventName, Object data) {
        SseEmitter emitter = ArticleGraphContext.getEmitter(articleId);
        if (emitter == null) {
            log.warn("Graph SSE emitter missing, articleId={}, event={}", articleId, eventName);
            return;
        }
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (Exception e) {
            log.warn("Graph SSE send failed, articleId={}, event={}: {}", articleId, eventName, e.getMessage());
        }
    }

    public static void sendPhaseConfirm(
            Long articleId,
            String phase,
            String message,
            Map<String, Object> extra) {
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("phase", phase);
        payload.put("articleId", articleId);
        payload.put("message", message);
        if (extra != null) {
            payload.putAll(extra);
        }
        send(articleId, "phase_confirm", payload);
    }

    public static void complete(Long articleId) {
        SseEmitter emitter = ArticleGraphContext.getEmitter(articleId);
        if (emitter != null) {
            emitter.complete();
        }
    }

    public static void completeWithError(Long articleId, Throwable error) {
        SseEmitter emitter = ArticleGraphContext.getEmitter(articleId);
        if (emitter != null) {
            emitter.completeWithError(error);
        }
    }
}
