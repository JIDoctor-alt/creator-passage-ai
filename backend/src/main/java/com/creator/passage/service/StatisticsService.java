package com.creator.passage.service;

import com.creator.passage.model.dto.AgentLogVO;
import com.creator.passage.model.dto.StatisticsSummaryVO;
import com.creator.passage.model.entity.User;
import com.mybatisflex.core.paginate.Page;

public interface StatisticsService {

    Page<AgentLogVO> listAgentLogs(
            User user,
            Long articleId,
            String agentName,
            int pageNum,
            int pageSize);

    StatisticsSummaryVO getSummary(User user, int days);
}
