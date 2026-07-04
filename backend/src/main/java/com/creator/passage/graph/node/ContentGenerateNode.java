package com.creator.passage.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.creator.passage.agent.ContentGeneratorAgent;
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
public class ContentGenerateNode implements NodeAction {

    private final ContentGeneratorAgent contentGeneratorAgent;
    private final ArticleMapper articleMapper;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Long articleId = GraphNodeSupport.requireArticleId(state);
        String title = GraphNodeSupport.requireString(state, ArticleGraphKeys.TITLE);
        String outline = GraphNodeSupport.requireString(state, ArticleGraphKeys.OUTLINE);
        String style = GraphNodeSupport.stringValue(state, ArticleGraphKeys.STYLE, "professional");

        Article phaseUpdate = new Article();
        phaseUpdate.setId(articleId);
        phaseUpdate.setPhase(ArticlePhaseEnum.CONTENT_GENERATING.getValue());
        articleMapper.update(phaseUpdate);

        StringBuilder contentBuilder = new StringBuilder();
        Flux<String> contentFlux = contentGeneratorAgent.generateStream(title, outline, style);
        contentFlux.doOnNext(chunk -> {
            contentBuilder.append(chunk);
            ArticleGraphSseHelper.send(articleId, "content", Map.of("chunk", chunk));
        }).blockLast();

        String content = contentBuilder.toString();
        Article saved = new Article();
        saved.setId(articleId);
        saved.setContent(content);
        saved.setPhase(ArticlePhaseEnum.IMAGE_PROCESSING.getValue());
        articleMapper.update(saved);

        return Map.of(
                ArticleGraphKeys.CONTENT, content,
                ArticleGraphKeys.PHASE, ArticlePhaseEnum.IMAGE_PROCESSING.getValue()
        );
    }
}
