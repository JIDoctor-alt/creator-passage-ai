package com.creator.passage.model.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("agent_log")
public class AgentLog {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long articleId;

    private String agentName;

    private String input;

    private String output;

    private Long durationMs;

    private String status;

    private String errorMessage;

    @Column(onInsertValue = "NOW()")
    private LocalDateTime createTime;
}
