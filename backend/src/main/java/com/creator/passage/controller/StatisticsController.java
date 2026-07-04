package com.creator.passage.controller;

import com.creator.passage.annotation.AuthCheck;
import com.creator.passage.common.Result;
import com.creator.passage.model.dto.AgentLogVO;
import com.creator.passage.model.dto.StatisticsSummaryVO;
import com.creator.passage.model.entity.User;
import com.creator.passage.service.StatisticsService;
import com.creator.passage.service.UserService;
import com.mybatisflex.core.paginate.Page;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final UserService userService;

    @GetMapping("/agent-logs")
    @AuthCheck
    public Result<Page<AgentLogVO>> listAgentLogs(
            HttpServletRequest request,
            @RequestParam(required = false) Long articleId,
            @RequestParam(required = false) String agentName,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        User user = userService.getLoginUser(request);
        return Result.success(statisticsService.listAgentLogs(user, articleId, agentName, pageNum, pageSize));
    }

    @GetMapping("/summary")
    @AuthCheck
    public Result<StatisticsSummaryVO> getSummary(
            HttpServletRequest request,
            @RequestParam(defaultValue = "7") int days) {
        User user = userService.getLoginUser(request);
        return Result.success(statisticsService.getSummary(user, days));
    }
}
