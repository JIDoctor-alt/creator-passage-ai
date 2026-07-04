package com.creator.passage.graph;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 图执行期间的 SSE 上下文（按 articleId 绑定，支持 node_async 跨线程推送）。
 */
public final class ArticleGraphContext {

    private static final ConcurrentHashMap<Long, SseEmitter> EMITTERS = new ConcurrentHashMap<>();

    private ArticleGraphContext() {
    }

    public static void bind(Long articleId, SseEmitter emitter) {
        if (articleId != null && emitter != null) {
            EMITTERS.put(articleId, emitter);
        }
    }

    public static SseEmitter getEmitter(Long articleId) {
        if (articleId == null) {
            return null;
        }
        return EMITTERS.get(articleId);
    }

    public static void unbind(Long articleId) {
        if (articleId != null) {
            EMITTERS.remove(articleId);
        }
    }
}
