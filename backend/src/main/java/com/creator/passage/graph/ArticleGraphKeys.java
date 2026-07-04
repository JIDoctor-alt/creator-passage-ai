package com.creator.passage.graph;

/**
 * StateGraph 共享状态键。
 */
public final class ArticleGraphKeys {

    public static final String ARTICLE_ID = "article_id";
    public static final String TOPIC = "topic";
    public static final String STYLE = "style";
    public static final String TITLE = "title";
    public static final String USER_DESCRIPTION = "user_description";
    public static final String TITLES = "titles";
    public static final String OUTLINE = "outline";
    public static final String CONTENT = "content";
    public static final String FINAL_CONTENT = "final_content";
    public static final String PHASE = "phase";
    public static final String ERROR_MESSAGE = "error_message";

    private ArticleGraphKeys() {
    }

    public static String threadId(Long articleId) {
        return "article-" + articleId;
    }
}
