package com.mzstarter.authserver.service;

import com.mzstarter.authserver.entity.dto.AdminLoginDTO;
import com.mzstarter.authserver.entity.vo.LoginVO;

/**
 * 管理员登录服务
 */
public interface AdminLoginService {
    
    /**
     * 管理员账号密码登录
     */
    LoginVO adminLogin(AdminLoginDTO dto);
    
    /**
     * 获取当前登录用户信息
     */
    LoginVO getCurrentUser(String token);
}
