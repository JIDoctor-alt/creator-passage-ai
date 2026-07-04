package com.creator.passage.service.impl;

import com.creator.passage.common.BusinessException;
import com.creator.passage.common.ErrorCode;
import com.creator.passage.mapper.AgentLogMapper;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.model.dto.AgentLogVO;
import com.creator.passage.model.dto.AgentStatItem;
import com.creator.passage.model.dto.StatisticsSummaryVO;
import com.creator.passage.model.entity.AgentLog;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.entity.User;
import com.creator.passage.model.enums.AgentLogStatusEnum;
import com.creator.passage.model.enums.UserRoleEnum;
import com.creator.passage.service.StatisticsService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final AgentLogMapper agentLogMapper;
    private final ArticleMapper articleMapper;

    @Override
    public Page<AgentLogVO> listAgentLogs(
            User user,
            Long articleId,
            String agentName,
            int pageNum,
            int pageSize) {
        QueryWrapper query = buildLogQuery(user, articleId, agentName, null);
        Page<AgentLog> page = agentLogMapper.paginate(pageNum, pageSize, query);

        Page<AgentLogVO> voPage = new Page<>();
        voPage.setPageNumber(page.getPageNumber());
        voPage.setPageSize(page.getPageSize());
        voPage.setTotalRow(page.getTotalRow());
        voPage.setRecords(page.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    public StatisticsSummaryVO getSummary(User user, int days) {
        int safeDays = Math.max(1, Math.min(days, 90));
        LocalDateTime since = LocalDateTime.now().minusDays(safeDays);

        QueryWrapper query = buildLogQuery(user, null, null, since);
        List<AgentLog> logs = agentLogMapper.selectListByQuery(query);

        long totalCalls = logs.size();
        long successCount = logs.stream()
                .filter(log -> AgentLogStatusEnum.SUCCESS.getValue().equals(log.getStatus()))
                .count();
        long failCount = totalCalls - successCount;
        long avgDuration = totalCalls == 0 ? 0
                : logs.stream().mapToLong(log -> log.getDurationMs() != null ? log.getDurationMs() : 0).sum() / totalCalls;

        Map<String, AgentStatItem> statMap = new LinkedHashMap<>();
        for (AgentLog log : logs) {
            String name = log.getAgentName();
            AgentStatItem item = statMap.computeIfAbsent(name, key -> AgentStatItem.builder()
                    .agentName(key)
                    .callCount(0L)
                    .avgDurationMs(0L)
                    .successCount(0L)
                    .failCount(0L)
                    .build());
            item.setCallCount(item.getCallCount() + 1);
            if (AgentLogStatusEnum.SUCCESS.getValue().equals(log.getStatus())) {
                item.setSuccessCount(item.getSuccessCount() + 1);
            } else {
                item.setFailCount(item.getFailCount() + 1);
            }
        }

        List<AgentStatItem> agentStats = new ArrayList<>();
        for (AgentStatItem item : statMap.values()) {
            long agentTotalDuration = logs.stream()
                    .filter(log -> Objects.equals(log.getAgentName(), item.getAgentName()))
                    .mapToLong(log -> log.getDurationMs() != null ? log.getDurationMs() : 0)
                    .sum();
            item.setAvgDurationMs(item.getCallCount() == 0 ? 0 : agentTotalDuration / item.getCallCount());
            agentStats.add(item);
        }
        agentStats.sort(Comparator.comparing(AgentStatItem::getCallCount).reversed());

        return StatisticsSummaryVO.builder()
                .totalCalls(totalCalls)
                .successCount(successCount)
                .failCount(failCount)
                .avgDurationMs(avgDuration)
                .agentStats(agentStats)
                .build();
    }

    private QueryWrapper buildLogQuery(User user, Long articleId, String agentName, LocalDateTime since) {
        QueryWrapper query = QueryWrapper.create();
        boolean scoped = false;

        if (articleId != null) {
            assertArticleAccessible(user, articleId);
            query.where("article_id = ?", articleId);
            scoped = true;
        } else if (!isAdmin(user)) {
            query.where("article_id IN (SELECT id FROM article WHERE user_id = ? AND is_delete = 0)", user.getId());
            scoped = true;
        }

        if (since != null) {
            if (scoped) {
                query.and("create_time >= ?", since);
            } else {
                query.where("create_time >= ?", since);
                scoped = true;
            }
        }

        if (StringUtils.hasText(agentName)) {
            if (scoped) {
                query.and("agent_name = ?", agentName.trim());
            } else {
                query.where("agent_name = ?", agentName.trim());
            }
        }

        return query.orderBy("create_time", false);
    }

    private void assertArticleAccessible(User user, Long articleId) {
        if (isAdmin(user)) {
            return;
        }
        Article article = articleMapper.selectOneById(articleId);
        if (article == null || !Objects.equals(article.getUserId(), user.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH);
        }
    }

    private boolean isAdmin(User user) {
        return UserRoleEnum.fromValue(user.getRole()) == UserRoleEnum.ADMIN;
    }

    private AgentLogVO toVO(AgentLog log) {
        return AgentLogVO.builder()
                .id(log.getId())
                .articleId(log.getArticleId())
                .agentName(log.getAgentName())
                .input(log.getInput())
                .output(log.getOutput())
                .durationMs(log.getDurationMs())
                .status(log.getStatus())
                .errorMessage(log.getErrorMessage())
                .createTime(log.getCreateTime())
                .build();
    }
}
