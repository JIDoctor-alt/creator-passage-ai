package com.creator.passage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsSummaryVO {

    private Long totalCalls;

    private Long successCount;

    private Long failCount;

    private Long avgDurationMs;

    private List<AgentStatItem> agentStats;
}
