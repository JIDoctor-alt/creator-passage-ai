package com.creator.passage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentStatItem {

    private String agentName;

    private Long callCount;

    private Long avgDurationMs;

    private Long successCount;

    private Long failCount;
}
