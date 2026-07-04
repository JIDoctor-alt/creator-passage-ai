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
@Table("image")
public class Image {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long articleId;

    private String placeholder;

    private String type;

    private String sourceUrl;

    private String cosUrl;

    private String keywords;

    @Column(isLogicDelete = true)
    private Integer isDelete;

    @Column(onInsertValue = "NOW()")
    private LocalDateTime createTime;
}
