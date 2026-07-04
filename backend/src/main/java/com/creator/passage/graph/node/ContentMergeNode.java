package com.creator.passage.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.creator.passage.agent.ContentMergerAgent;
import com.creator.passage.graph.ArticleGraphKeys;
import com.creator.passage.graph.ArticleGraphSseHelper;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.dto.agent.ImageResult;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ContentMergeNode implements NodeAction {

    private final ContentMergerAgent contentMergerAgent;
    private final ArticleMapper articleMapper;

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Long articleId = GraphNodeSupport.requireArticleId(state);
        String content = GraphNodeSupport.requireString(state, ArticleGraphKeys.CONTENT);
        List<ImageResult> images = state.value("images")
                .map(value -> (List<ImageResult>) value)
                .orElse(List.of());

        String finalContent = contentMergerAgent.merge(content, images);

        Article article = articleMapper.selectOneById(articleId);
        Article update = new Article();
        update.setId(articleId);
        update.setFinalContent(finalContent);
        update.setPhase(ArticlePhaseEnum.COMPLETED.getValue());
        articleMapper.update(update);

        ArticleGraphSseHelper.send(articleId, "complete", Map.of(
                "articleId", articleId,
                "title", article != null ? article.getTitle() : "",
                "finalContent", finalContent));

        return Map.of(
                ArticleGraphKeys.FINAL_CONTENT, finalContent,
                ArticleGraphKeys.PHASE, ArticlePhaseEnum.COMPLETED.getValue()
        );
    }
}
