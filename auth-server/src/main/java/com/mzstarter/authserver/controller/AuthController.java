package com.mzstarter.authserver.controller;

import com.mzstarter.authserver.entity.dto.AdminLoginDTO;
import com.mzstarter.authserver.entity.dto.WxLoginDTO;
import com.mzstarter.authserver.entity.vo.LoginVO;
import com.mzstarter.authserver.service.AdminLoginService;
import com.mzstarter.authserver.service.WxLoginService;
import com.mzstarter.common.constant.AuthConstant;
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

    /** 微信小程序登录 */
    @PostMapping("/wxLogin")
    public R<LoginVO> wxLogin(@RequestBody WxLoginDTO dto) {
        if (dto.getCode() == null || dto.getCode().isEmpty()) {
            return R.fail("code不能为空");
        }
        LoginVO vo = wxLoginService.wxLogin(dto);
        return R.ok(vo);
    }

    /** 管理员账号密码登录 */
    @PostMapping("/login")
    public R<LoginVO> adminLogin(@RequestBody AdminLoginDTO dto) {
        LoginVO vo = adminLoginService.adminLogin(dto);
        return R.ok(vo);
    }

    /** 获取当前登录用户信息（token 从请求头读取） */
    @GetMapping("/current")
    public R<LoginVO> getCurrentUser(
            @RequestHeader(value = AuthConstant.TOKEN_HEADER, required = false) String token) {
        if (token == null || token.isEmpty()) {
            return R.fail(401, "未登录");
        }
        try {
            Long userId = jwtUtil.getUserId(token);
            R<UserFeignDTO> userR = userFeignClient.getById(userId);
            if (userR == null || userR.getData() == null) {
                return R.fail(401, "用户不存在");
            }
            UserFeignDTO user = userR.getData();
            LoginVO vo = LoginVO.builder()
                    .token(token)
                    .userId(user.getId())
                    .nickname(user.getNickname())
                    .avatar(user.getAvatar())
                    .build();
            return R.ok(vo);
        } catch (Exception e) {
            log.error("获取当前用户失败", e);
            return R.fail(401, "token无效或已过期");
        }
    }

    /** 刷新 token */
    @PostMapping("/refreshToken")
    public R<LoginVO> refreshToken(
            @RequestHeader(value = AuthConstant.TOKEN_HEADER, required = false) String token) {
        if (token == null || token.isEmpty()) {
            return R.fail(401, "token不能为空");
        }
        try {
            Long userId = jwtUtil.getUserId(token);
            R<UserFeignDTO> userR = userFeignClient.getById(userId);
            if (userR == null || userR.getData() == null) {
                return R.fail(401, "用户不存在");
            }
            UserFeignDTO user = userR.getData();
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

    /** 退出登录 */
    @PostMapping("/logout")
    public R<?> logout() {
        return R.ok("退出成功");
    }
}
