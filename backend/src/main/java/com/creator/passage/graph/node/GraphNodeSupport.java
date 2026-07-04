package com.creator.passage.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.creator.passage.graph.ArticleGraphKeys;

public final class GraphNodeSupport {

    private GraphNodeSupport() {
    }

    public static Long requireArticleId(OverAllState state) {
        return state.value(ArticleGraphKeys.ARTICLE_ID)
                .map(v -> ((Number) v).longValue())
                .orElseThrow(() -> new IllegalStateException("article_id missing in graph state"));
    }

    public static String stringValue(OverAllState state, String key, String defaultValue) {
        return state.value(key).map(String::valueOf).orElse(defaultValue);
    }

    public static String requireString(OverAllState state, String key) {
        return state.value(key)
                .map(String::valueOf)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new IllegalStateException(key + " missing in graph state"));
    }
}
