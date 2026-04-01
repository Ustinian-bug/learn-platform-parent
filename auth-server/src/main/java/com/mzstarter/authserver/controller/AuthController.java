package com.mzstarter.authserver.controller;

import com.mzstarter.authserver.entity.dto.AdminLoginDTO;
import com.mzstarter.authserver.entity.dto.WxLoginDTO;
import com.mzstarter.authserver.entity.vo.LoginVO;
import com.mzstarter.authserver.service.AdminLoginService;
import com.mzstarter.authserver.service.WxLoginService;
import com.mzstarter.common.core.R;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.common.util.JwtUtil;
import com.mzstarter.feignapi.user.UserFeignClient;
import com.mzstarter.feignapi.user.dto.UserFeignDTO;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证模块控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    @Resource
    private WxLoginService wxLoginService;
    @Resource
    private AdminLoginService adminLoginService;
    @Resource
    private JwtUtil jwtUtil;
    @Resource
    private UserFeignClient userFeignClient;

    /**
     * 微信小程序登录
     */
    @PostMapping("/wxLogin")
    public R<LoginVO> wxLogin(@RequestBody WxLoginDTO dto) {
        if (dto.getCode() == null || dto.getCode().isEmpty()) {
            return R.fail("code不能为空");
        }
        LoginVO vo = wxLoginService.wxLogin(dto);
        return R.ok(vo);
    }

    /**
     * 管理员账号密码登录
     */
    @PostMapping("/login")
    public R<LoginVO> adminLogin(@RequestBody AdminLoginDTO dto) {
        LoginVO vo = adminLoginService.adminLogin(dto);
        return R.ok(vo);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public R<LoginVO> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
        LoginVO vo = adminLoginService.getCurrentUser(token);
        return R.ok(vo);
    }

    /**
     * 刷新 token
     */
    @PostMapping("/refreshToken")
    public R<LoginVO> refreshToken(@RequestHeader("token") String token) {
        try {
            // 解析旧 token
            Long userId = jwtUtil.getUserId(token);
            if (userId == null) {
                return R.fail(401, "token无效");
            }

            // 查询用户
            R<UserFeignDTO> userR = userFeignClient.getById(userId);
            if (userR == null || userR.getData() == null) {
                return R.fail(401, "用户不存在");
            }
            UserFeignDTO user = userR.getData();

            // 生成新 token
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", userId);
            String newToken = jwtUtil.generateToken(claims);

            LoginVO vo = LoginVO.builder()
                    .token(newToken)
                    .userId(user.getId())
                    .nickname(user.getNickname())
                    .avatar(user.getAvatar())
                    .build();

            return R.ok(vo);
        } catch (Exception e) {
            log.error("刷新token失败", e);
            throw new BusinessException(401, "token已过期，请重新登录");
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public R<?> logout() {
        // 可扩展：加入黑名单、Redis清除状态
        return R.ok("退出成功");
    }
}