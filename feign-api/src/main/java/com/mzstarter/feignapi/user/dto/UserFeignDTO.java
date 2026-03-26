package com.mzstarter.feignapi.user.dto;


import lombok.Data;

@Data
public class UserFeignDTO {
    private Long id;
    private String openid;
    private String nickname;
    private String avatar;
    private Integer status;
}