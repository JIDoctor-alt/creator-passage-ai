package com.creator.passage.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.creator.passage.graph.ArticleGraphConfig;
import com.creator.passage.graph.ArticleGraphKeys;
import com.creator.passage.graph.HitlPauseException;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * HITL 检查点：用户确认标题后，此节点同步状态并进入大纲生成。
 */
@Component
@RequiredArgsConstructor
public class TitleConfirmNode implements NodeAction {

    private final ArticleMapper articleMapper;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Long articleId = GraphNodeSupport.requireArticleId(state);
        String title = state.value(ArticleGraphKeys.TITLE)
                .map(String::valueOf)
                .filter(s -> !s.isBlank())
                .orElse(null);
        if (title == null) {
            throw new HitlPauseException(ArticleGraphConfig.NODE_TITLE_CONFIRM);
        }
        String userDescription = GraphNodeSupport.stringValue(state, ArticleGraphKeys.USER_DESCRIPTION, "");

        Article article = articleMapper.selectOneById(articleId);
        if (article == null) {
            throw new IllegalStateException("Article not found: " + articleId);
        }

        Article update = new Article();
        update.setId(articleId);
        update.setTitle(title);
        update.setUserDescription(userDescription);
        update.setPhase(ArticlePhaseEnum.OUTLINE_GENERATING.getValue());
        articleMapper.update(update);

        return Map.of(
                ArticleGraphKeys.TITLE, title,
                ArticleGraphKeys.USER_DESCRIPTION, userDescription,
                ArticleGraphKeys.TOPIC, article.getTopic(),
                ArticleGraphKeys.STYLE, article.getStyle(),
                ArticleGraphKeys.PHASE, ArticlePhaseEnum.OUTLINE_GENERATING.getValue()
        );
    }
}
