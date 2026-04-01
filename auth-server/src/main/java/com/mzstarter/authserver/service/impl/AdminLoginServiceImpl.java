package com.mzstarter.authserver.service.impl;

import com.mzstarter.authserver.entity.dto.AdminLoginDTO;
import com.mzstarter.authserver.entity.vo.LoginVO;
import com.mzstarter.authserver.service.AdminLoginService;
import com.mzstarter.common.constant.CommonConstant;
import com.mzstarter.common.core.R;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.common.util.JwtUtil;
import com.mzstarter.common.util.PasswordUtil;
import com.mzstarter.feignapi.user.UserFeignClient;
import com.mzstarter.feignapi.user.dto.UserFeignDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员登录服务实现
 */
@Slf4j
@Service
public class AdminLoginServiceImpl implements AdminLoginService {

    @Resource
    private UserFeignClient userFeignClient;
    
    @Resource
    private JwtUtil jwtUtil;

    @Override
    public LoginVO adminLogin(AdminLoginDTO dto) {
        log.info("管理员登录请求，username={}", dto.getUsername());
        
        // 参数校验
        if (!StringUtils.hasText(dto.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException("密码不能为空");
        }
        
        // 查询用户
        R<UserFeignDTO> userR;
        try {
            userR = userFeignClient.getByUsername(dto.getUsername());
        } catch (Exception e) {
            log.error("调用user-server失败", e);
            throw new BusinessException("用户服务异常，请稍后重试");
        }
        
        if (userR == null || userR.getData() == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        UserFeignDTO user = userR.getData();
        
        // 校验角色（只有管理员才能登录后台）
        if (user.getRole() == null || user.getRole() != CommonConstant.ROLE_ADMIN) {
            throw new BusinessException("无权访问管理后台");
        }
        
        // 校验状态
        if (user.getStatus() == null || user.getStatus() != CommonConstant.STATUS_ENABLED) {
            throw new BusinessException("账号已被禁用");
        }
        
        // 校验密码
        String encryptedPassword = PasswordUtil.simpleEncrypt(dto.getPassword());
        if (!encryptedPassword.equals(user.getPassword())) {
            // 兼容明文密码（初始数据可能是明文）
            if (!dto.getPassword().equals(user.getPassword())) {
                throw new BusinessException("用户名或密码错误");
            }
        }
        
        // 生成Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("role", user.getRole());
        String token = jwtUtil.generateToken(claims);
        
        log.info("管理员登录成功，userId={}", user.getId());
        
        return LoginVO.builder()
                .token(token)
                .userId(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
    }

    @Override
    public LoginVO getCurrentUser(String token) {
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(401, "未登录");
        }
        
        // 去除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        try {
            Long userId = jwtUtil.getUserId(token);
            if (userId == null) {
                throw new BusinessException(401, "token无效");
            }
            
            R<UserFeignDTO> userR = userFeignClient.getById(userId);
            if (userR == null || userR.getData() == null) {
                throw new BusinessException(401, "用户不存在");
            }
            
            UserFeignDTO user = userR.getData();
            
            return LoginVO.builder()
                    .userId(user.getId())
                    .nickname(user.getNickname())
                    .avatar(user.getAvatar())
                    .build();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("解析token失败", e);
            throw new BusinessException(401, "token已过期，请重新登录");
        }
    }
}
