package com.creator.passage.graph;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.creator.passage.context.AgentLogContext;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleGraphRunner {

    private final CompiledGraph articleCreationGraph;
    private final ArticleMapper articleMapper;

    public void runTitleStage(Article article, SseEmitter emitter) {
        Map<String, Object> initialState = Map.of(
                ArticleGraphKeys.ARTICLE_ID, article.getId(),
                ArticleGraphKeys.TOPIC, article.getTopic(),
                ArticleGraphKeys.STYLE, article.getStyle() != null ? article.getStyle() : "professional"
        );
        RunnableConfig config = RunnableConfig.builder()
                .threadId(ArticleGraphKeys.threadId(article.getId()))
                .build();
        executeGraph(article, emitter, initialState, config, false);
    }

    public void runOutlineStage(Article article, SseEmitter emitter) {
        RunnableConfig config = RunnableConfig.builder()
                .threadId(ArticleGraphKeys.threadId(article.getId()))
                .build();
        Map<String, Object> updates = new HashMap<>();
        updates.put(ArticleGraphKeys.TITLE, article.getTitle());
        updates.put(ArticleGraphKeys.USER_DESCRIPTION,
                article.getUserDescription() != null ? article.getUserDescription() : "");
        updates.put(ArticleGraphKeys.TOPIC, article.getTopic());
        updates.put(ArticleGraphKeys.STYLE, article.getStyle());
        try {
            RunnableConfig resumedConfig = articleCreationGraph.updateState(config, updates, null);
            executeGraph(article, emitter, null, resumedConfig, true);
        } catch (Exception e) {
            if (findHitlPause(e) == null) {
                handleError(article, emitter, e);
            }
        }
    }

    public void runContentStage(Article article, SseEmitter emitter) {
        RunnableConfig config = RunnableConfig.builder()
                .threadId(ArticleGraphKeys.threadId(article.getId()))
                .build();
        Map<String, Object> updates = Map.of(
                ArticleGraphKeys.OUTLINE, article.getOutline(),
                ArticleGraphKeys.TITLE, article.getTitle(),
                ArticleGraphKeys.STYLE, article.getStyle()
        );
        try {
            RunnableConfig resumedConfig = articleCreationGraph.updateState(config, updates, null);
            executeGraph(article, emitter, null, resumedConfig, true);
        } catch (Exception e) {
            if (findHitlPause(e) == null) {
                handleError(article, emitter, e);
            }
        }
    }

    private void executeGraph(
            Article article,
            SseEmitter emitter,
            Map<String, Object> initialState,
            RunnableConfig config,
            boolean resume) {
        AgentLogContext.setArticleId(article.getId());
        ArticleGraphContext.bind(article.getId(), emitter);
        try {
            if (resume) {
                articleCreationGraph.stream(null, config)
                        .doOnNext(output -> log.debug("Graph node finished: {}", output.node()))
                        .blockLast();
            } else {
                articleCreationGraph.stream(initialState, config)
                        .doOnNext(output -> log.debug("Graph node finished: {}", output.node()))
                        .blockLast();
            }
            ArticleGraphSseHelper.complete(article.getId());
        } catch (Exception e) {
            HitlPauseException pause = findHitlPause(e);
            if (pause != null) {
                log.debug("Graph paused at HITL checkpoint {}, articleId={}",
                        pause.getCheckpoint(), article.getId());
                ArticleGraphSseHelper.complete(article.getId());
                return;
            }
            handleError(article, emitter, e);
        } finally {
            AgentLogContext.clear();
            ArticleGraphContext.unbind(article.getId());
        }
    }

    private void handleError(Article article, SseEmitter emitter, Exception e) {
        log.error("Graph pipeline failed, articleId={}", article.getId(), e);
        Article update = new Article();
        update.setId(article.getId());
        update.setPhase(ArticlePhaseEnum.FAILED.getValue());
        articleMapper.update(update);
        ArticleGraphSseHelper.send(article.getId(), "error", Map.of(
                "message", e.getMessage() != null ? e.getMessage() : "生成失败"));
        ArticleGraphSseHelper.completeWithError(article.getId(), e);
    }

    private HitlPauseException findHitlPause(Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof HitlPauseException pause) {
                return pause;
            }
            current = current.getCause();
        }
        return null;
    }
}
