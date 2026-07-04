package com.creator.passage.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.creator.passage.agent.ImageAnalyzerAgent;
import com.creator.passage.graph.ArticleGraphKeys;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ImageAnalyzeNode implements NodeAction {

    private final ImageAnalyzerAgent imageAnalyzerAgent;
    private final ArticleMapper articleMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Long articleId = GraphNodeSupport.requireArticleId(state);
        String content = GraphNodeSupport.requireString(state, ArticleGraphKeys.CONTENT);

        List<ImageRequirement> requirements = imageAnalyzerAgent.analyze(content);
        Article update = new Article();
        update.setId(articleId);
        update.setImageRequirements(objectMapper.writeValueAsString(requirements));
        update.setPhase(ArticlePhaseEnum.IMAGE_PROCESSING.getValue());
        articleMapper.update(update);

        return Map.of(
                "image_requirements", requirements,
                ArticleGraphKeys.PHASE, ArticlePhaseEnum.IMAGE_PROCESSING.getValue()
        );
    }
}
