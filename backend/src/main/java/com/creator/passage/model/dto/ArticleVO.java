package com.creator.passage.model.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ArticleVO {

    private Long id;
    private String topic;
    private String style;
    private String title;
    private String userDescription;
    private String outline;
    private String content;
    private String finalContent;
    private String phase;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
