package com.mzstarter.authserver.entity.dto;

import lombok.Data;

@Data
public class WxLoginDTO {
    private String code; // 小程序wx.login获取的code
    private String avatarUrl; // 头像
    private String nickName;  // 昵称
}