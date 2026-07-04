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
@Table("payment")
public class Payment {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private Long userId;

    private String stripeSessionId;

    private Integer amount;

    private String currency;

    private String status;

    private String planType;

    @Column(isLogicDelete = true)
    private Integer isDelete;

    @Column(onInsertValue = "NOW()")
    private LocalDateTime createTime;

    @Column(onInsertValue = "NOW()", onUpdateValue = "NOW()")
    private LocalDateTime updateTime;
}
