package com.mzstarter.feignapi.user.dto;

import lombok.Data;

@Data
public class UserFeignDTO {
    private Long id;
    private String openid;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer role;
    private Integer status;
}