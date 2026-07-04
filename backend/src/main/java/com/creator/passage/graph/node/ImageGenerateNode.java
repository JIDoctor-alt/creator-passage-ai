package com.creator.passage.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.creator.passage.agent.ParallelImageGenerator;
import com.creator.passage.graph.ArticleGraphContext;
import com.creator.passage.graph.ArticleGraphKeys;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.dto.agent.ImageResult;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ImageGenerateNode implements NodeAction {

    private final ParallelImageGenerator parallelImageGenerator;
    private final ArticleMapper articleMapper;
    private final ObjectMapper objectMapper;

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Long articleId = GraphNodeSupport.requireArticleId(state);
        List<ImageRequirement> requirements = state.value("image_requirements")
                .map(value -> {
                    if (value instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof ImageRequirement) {
                        return (List<ImageRequirement>) list;
                    }
                    return loadRequirementsFromDb(articleId);
                })
                .orElseGet(() -> loadRequirementsFromDb(articleId));

        if (CollectionUtils.isEmpty(requirements)) {
            return Map.of("images", List.of(), ArticleGraphKeys.PHASE, ArticlePhaseEnum.MERGING.getValue());
        }

        Article update = new Article();
        update.setId(articleId);
        update.setPhase(ArticlePhaseEnum.MERGING.getValue());
        articleMapper.update(update);

        List<ImageResult> images = parallelImageGenerator.generateParallel(
                requirements,
                articleId,
                ArticleGraphContext.getEmitter(articleId));

        return Map.of(
                "images", images,
                ArticleGraphKeys.PHASE, ArticlePhaseEnum.MERGING.getValue()
        );
    }

    private List<ImageRequirement> loadRequirementsFromDb(Long articleId) {
        Article article = articleMapper.selectOneById(articleId);
        if (article == null || article.getImageRequirements() == null) {
            return List.of();
        }
        try {
            return objectMapper.readValue(article.getImageRequirements(), new TypeReference<>() {
            });
        } catch (Exception e) {
            return List.of();
        }
    }
}
