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
 * HITL 检查点：用户确认大纲后，此节点同步状态并进入正文生成。
 */
@Component
@RequiredArgsConstructor
public class OutlineEditNode implements NodeAction {

    private final ArticleMapper articleMapper;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Long articleId = GraphNodeSupport.requireArticleId(state);
        String outline = state.value(ArticleGraphKeys.OUTLINE)
                .map(String::valueOf)
                .filter(s -> !s.isBlank())
                .orElse(null);
        if (outline == null) {
            throw new HitlPauseException(ArticleGraphConfig.NODE_OUTLINE_EDIT);
        }

        Article article = articleMapper.selectOneById(articleId);
        if (article == null) {
            throw new IllegalStateException("Article not found: " + articleId);
        }

        Article update = new Article();
        update.setId(articleId);
        update.setOutline(outline);
        update.setPhase(ArticlePhaseEnum.CONTENT_GENERATING.getValue());
        articleMapper.update(update);

        return Map.of(
                ArticleGraphKeys.OUTLINE, outline,
                ArticleGraphKeys.TITLE, article.getTitle(),
                ArticleGraphKeys.STYLE, article.getStyle(),
                ArticleGraphKeys.PHASE, ArticlePhaseEnum.CONTENT_GENERATING.getValue()
        );
    }
}
