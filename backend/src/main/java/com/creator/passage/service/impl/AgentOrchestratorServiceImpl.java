package com.creator.passage.service.impl;

import com.creator.passage.graph.ArticleGraphRunner;
import com.creator.passage.model.entity.Article;
import com.creator.passage.service.AgentOrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 基于 Spring AI Alibaba StateGraph 的文章创作编排器。
 */
@Service
@RequiredArgsConstructor
public class AgentOrchestratorServiceImpl implements AgentOrchestratorService {

    private final ArticleGraphRunner articleGraphRunner;

    @Override
    public void runTitleStage(Article article, SseEmitter emitter) {
        articleGraphRunner.runTitleStage(article, emitter);
    }

    @Override
    public void runOutlineStage(Article article, SseEmitter emitter) {
        articleGraphRunner.runOutlineStage(article, emitter);
    }

    @Override
    public void runContentStage(Article article, SseEmitter emitter) {
        articleGraphRunner.runContentStage(article, emitter);
    }
}
