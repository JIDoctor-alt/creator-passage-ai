package com.creator.passage.context;

/**
 * 当前线程关联的文章 ID，供 Agent AOP 写入 agent_log。
 */
public final class AgentLogContext {

    private static final ThreadLocal<Long> ARTICLE_ID = new ThreadLocal<>();

    private AgentLogContext() {
    }

    public static void setArticleId(Long articleId) {
        ARTICLE_ID.set(articleId);
    }

    public static Long getArticleId() {
        return ARTICLE_ID.get();
    }

    public static void clear() {
        ARTICLE_ID.remove();
    }
}
