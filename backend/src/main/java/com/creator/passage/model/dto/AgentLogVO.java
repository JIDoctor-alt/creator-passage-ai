package com.creator.passage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentLogVO {

    private Long id;

    private Long articleId;

    private String agentName;

    private String input;

    private String output;

    private Long durationMs;

    private String status;

    private String errorMessage;

    private LocalDateTime createTime;
}
