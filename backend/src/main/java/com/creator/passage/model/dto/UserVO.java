package com.creator.passage.model.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserVO {

    private Long id;
    private String username;
    private String email;
    private String role;
    private LocalDateTime vipExpireTime;
    private String avatar;
    private LocalDateTime createTime;
}
