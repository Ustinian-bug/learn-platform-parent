package com.mzstarter.userserver.entity.dto;

import lombok.Data;

/**
 * 用户新增/修改DTO
 */
@Data
public class UserDTO {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer role;
    private Integer status;
}
