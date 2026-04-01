package com.mzstarter.userserver.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息VO（返回给前端，不包含敏感信息）
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer role;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
