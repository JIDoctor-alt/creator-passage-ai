package com.creator.passage.model.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("article")
public class Article implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long userId;

    private String topic;

    private String style;

    private String title;

    private String titleCandidates;

    private String userDescription;

    private String outline;

    private String content;

    private String finalContent;

    private String phase;

    private String imageRequirements;

    @Column(isLogicDelete = true)
    private Integer isDelete;

    @Column(onInsertValue = "NOW()")
    private LocalDateTime createTime;

    @Column(onInsertValue = "NOW()", onUpdateValue = "NOW()")
    private LocalDateTime updateTime;
}
