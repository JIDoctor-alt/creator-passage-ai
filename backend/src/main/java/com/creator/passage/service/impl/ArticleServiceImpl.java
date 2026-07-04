package com.creator.passage.service.impl;

import com.creator.passage.agent.OutlineOptimizerAgent;
import com.creator.passage.context.AgentLogContext;
import com.creator.passage.common.BusinessException;
import com.creator.passage.common.ErrorCode;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.dto.ArticleCreateRequest;
import com.creator.passage.model.dto.ArticleVO;
import com.creator.passage.model.dto.ConfirmOutlineRequest;
import com.creator.passage.model.dto.ConfirmTitleRequest;
import com.creator.passage.model.dto.OptimizeOutlineRequest;
import com.creator.passage.model.dto.OptimizeOutlineResponse;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.entity.User;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import com.creator.passage.service.AgentOrchestratorService;
import com.creator.passage.service.ArticleService;
import com.creator.passage.service.UserService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.Executor;

@Slf4j
@Service
public class ArticleServiceImpl implements ArticleService {

    private static final long SSE_TIMEOUT = 30 * 60 * 1000L;

    private final ArticleMapper articleMapper;
    private final UserService userService;
    private final AgentOrchestratorService agentOrchestratorService;
    private final OutlineOptimizerAgent outlineOptimizerAgent;
    private final Executor agentExecutor;

    public ArticleServiceImpl(
            ArticleMapper articleMapper,
            UserService userService,
            AgentOrchestratorService agentOrchestratorService,
            OutlineOptimizerAgent outlineOptimizerAgent,
            @Qualifier("agentExecutor") Executor agentExecutor) {
        this.articleMapper = articleMapper;
        this.userService = userService;
        this.agentOrchestratorService = agentOrchestratorService;
        this.outlineOptimizerAgent = outlineOptimizerAgent;
        this.agentExecutor = agentExecutor;
    }

    @Override
    public SseEmitter createAndStream(ArticleCreateRequest request, User user) {
        userService.deductQuota(user);
        Article article = Article.builder()
                .userId(user.getId())
                .topic(request.getTopic())
                .style(request.getStyle() != null ? request.getStyle() : "professional")
                .phase(ArticlePhaseEnum.TITLE_GENERATING.getValue())
                .build();
        articleMapper.insert(article);
        return runAsync(article, emitter -> agentOrchestratorService.runTitleStage(article, emitter));
    }

    @Override
    public SseEmitter confirmTitleAndStream(Long id, ConfirmTitleRequest request, User user) {
        Article article = getOwnedArticle(id, user.getId());
        assertPhase(article, ArticlePhaseEnum.TITLE_CONFIRM);

        article.setTitle(request.getTitle());
        article.setUserDescription(request.getUserDescription());
        articleMapper.update(article);

        return runAsync(article, emitter -> agentOrchestratorService.runOutlineStage(article, emitter));
    }

    @Override
    public SseEmitter confirmOutlineAndStream(Long id, ConfirmOutlineRequest request, User user) {
        Article article = getOwnedArticle(id, user.getId());
        assertPhase(article, ArticlePhaseEnum.OUTLINE_EDIT);

        article.setOutline(request.getOutline());
        articleMapper.update(article);

        return runAsync(article, emitter -> agentOrchestratorService.runContentStage(article, emitter));
    }

    @Override
    public OptimizeOutlineResponse optimizeOutline(Long id, OptimizeOutlineRequest request, User user) {
        Article article = getOwnedArticle(id, user.getId());
        assertPhase(article, ArticlePhaseEnum.OUTLINE_EDIT);

        AgentLogContext.setArticleId(article.getId());
        try {
            String optimized = outlineOptimizerAgent.optimize(
                    article.getTitle(),
                    request.getOutline(),
                    article.getStyle());
            return OptimizeOutlineResponse.builder().outline(optimized).build();
        } finally {
            AgentLogContext.clear();
        }
    }

    @Override
    public Page<ArticleVO> listMyArticles(HttpServletRequest request, int pageNum, int pageSize) {
        User user = userService.getLoginUser(request);
        Page<Article> page = articleMapper.paginate(
                pageNum, pageSize,
                QueryWrapper.create()
                        .where("user_id = ?", user.getId())
                        .orderBy("create_time", false)
        );
        Page<ArticleVO> voPage = new Page<>();
        voPage.setPageNumber(page.getPageNumber());
        voPage.setPageSize(page.getPageSize());
        voPage.setTotalRow(page.getTotalRow());
        voPage.setRecords(page.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    public ArticleVO getArticle(Long id, HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        return toVO(getOwnedArticle(id, user.getId()));
    }

    @Override
    public void deleteArticle(Long id, HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        getOwnedArticle(id, user.getId());
        articleMapper.deleteById(id);
    }

    private SseEmitter runAsync(Article article, PipelineTask task) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);
        emitter.onTimeout(emitter::complete);
        emitter.onError(e -> emitter.complete());
        agentExecutor.execute(() -> task.run(emitter));
        return emitter;
    }

    private void assertPhase(Article article, ArticlePhaseEnum expected) {
        if (!expected.getValue().equals(article.getPhase())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "当前阶段为「" + ArticlePhaseEnum.fromValue(article.getPhase()).getText() + "」，无法执行此操作");
        }
    }

    private Article getOwnedArticle(Long id, Long userId) {
        Article article = articleMapper.selectOneById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        if (!article.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH);
        }
        return article;
    }

    private ArticleVO toVO(Article article) {
        return ArticleVO.builder()
                .id(article.getId())
                .topic(article.getTopic())
                .style(article.getStyle())
                .title(article.getTitle())
                .userDescription(article.getUserDescription())
                .outline(article.getOutline())
                .content(article.getContent())
                .finalContent(article.getFinalContent())
                .phase(article.getPhase())
                .createTime(article.getCreateTime())
                .updateTime(article.getUpdateTime())
                .build();
    }

    @FunctionalInterface
    private interface PipelineTask {
        void run(SseEmitter emitter);
    }
}
