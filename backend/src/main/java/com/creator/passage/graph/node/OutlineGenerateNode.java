package com.creator.passage.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.creator.passage.agent.OutlineGeneratorAgent;
import com.creator.passage.graph.ArticleGraphKeys;
import com.creator.passage.graph.ArticleGraphSseHelper;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class OutlineGenerateNode implements NodeAction {

    private final OutlineGeneratorAgent outlineGeneratorAgent;
    private final ArticleMapper articleMapper;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Long articleId = GraphNodeSupport.requireArticleId(state);
        String title = GraphNodeSupport.requireString(state, ArticleGraphKeys.TITLE);
        String topic = GraphNodeSupport.requireString(state, ArticleGraphKeys.TOPIC);
        String style = GraphNodeSupport.stringValue(state, ArticleGraphKeys.STYLE, "professional");
        String userDescription = GraphNodeSupport.stringValue(state, ArticleGraphKeys.USER_DESCRIPTION, "");

        Article phaseUpdate = new Article();
        phaseUpdate.setId(articleId);
        phaseUpdate.setPhase(ArticlePhaseEnum.OUTLINE_GENERATING.getValue());
        articleMapper.update(phaseUpdate);

        StringBuilder outlineBuilder = new StringBuilder();
        Flux<String> outlineFlux = outlineGeneratorAgent.generateStream(title, topic, style, userDescription);
        outlineFlux.doOnNext(chunk -> {
            outlineBuilder.append(chunk);
            ArticleGraphSseHelper.send(articleId, "outline", Map.of("chunk", chunk));
        }).blockLast();

        String outline = outlineBuilder.toString();
        Article saved = new Article();
        saved.setId(articleId);
        saved.setOutline(outline);
        saved.setPhase(ArticlePhaseEnum.OUTLINE_EDIT.getValue());
        articleMapper.update(saved);

        ArticleGraphSseHelper.sendPhaseConfirm(
                articleId,
                ArticlePhaseEnum.OUTLINE_EDIT.getValue(),
                "请编辑大纲或请求 AI 优化",
                Map.of("outline", outline));

        return Map.of(
                ArticleGraphKeys.OUTLINE, outline,
                ArticleGraphKeys.PHASE, ArticlePhaseEnum.OUTLINE_EDIT.getValue()
        );
    }
}
