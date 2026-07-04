package com.creator.passage.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.creator.passage.agent.TitleGeneratorAgent;
import com.creator.passage.graph.ArticleGraphKeys;
import com.creator.passage.graph.ArticleGraphSseHelper;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.dto.agent.TitleResult;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class TitleGenerateNode implements NodeAction {

    private final TitleGeneratorAgent titleGeneratorAgent;
    private final ArticleMapper articleMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Long articleId = GraphNodeSupport.requireArticleId(state);
        String topic = GraphNodeSupport.requireString(state, ArticleGraphKeys.TOPIC);
        String style = GraphNodeSupport.stringValue(state, ArticleGraphKeys.STYLE, "professional");

        Article update = new Article();
        update.setId(articleId);
        update.setPhase(ArticlePhaseEnum.TITLE_GENERATING.getValue());
        articleMapper.update(update);

        TitleResult titleResult = titleGeneratorAgent.generate(topic, style);
        List<String> titles = titleResult != null ? titleResult.getTitles() : List.of();
        if (CollectionUtils.isEmpty(titles)) {
            titles = List.of(topic + "：深度解读");
        }

        Article saved = new Article();
        saved.setId(articleId);
        saved.setTitleCandidates(objectMapper.writeValueAsString(titles));
        saved.setPhase(ArticlePhaseEnum.TITLE_CONFIRM.getValue());
        articleMapper.update(saved);

        ArticleGraphSseHelper.send(articleId, "titles", Map.of("titles", titles, "articleId", articleId));
        ArticleGraphSseHelper.sendPhaseConfirm(
                articleId,
                ArticlePhaseEnum.TITLE_CONFIRM.getValue(),
                "请选择标题并补充描述",
                null);

        return Map.of(
                ArticleGraphKeys.TITLES, titles,
                ArticleGraphKeys.PHASE, ArticlePhaseEnum.TITLE_CONFIRM.getValue()
        );
    }
}
