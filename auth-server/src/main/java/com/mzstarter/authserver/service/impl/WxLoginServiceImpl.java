package com.mzstarter.authserver.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mzstarter.authserver.entity.dto.WxLoginDTO;
import com.mzstarter.authserver.entity.vo.LoginVO;
import com.mzstarter.authserver.service.WxLoginService;
import com.mzstarter.common.core.R;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.common.util.JwtUtil;
import com.mzstarter.feignapi.user.UserFeignClient;
import com.mzstarter.feignapi.user.dto.UserFeignDTO;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WxLoginServiceImpl implements WxLoginService {

    @Value("${wx.miniapp.appid}")
    private String appid;

    @Value("${wx.miniapp.secret}")
    private String secret;

    @Resource
    private UserFeignClient userFeignClient;
    @Resource
    private JwtUtil jwtUtil;
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    public LoginVO wxLogin(WxLoginDTO dto) {
        log.info("微信登录请求，code={}", dto.getCode());

        // 1. 获取微信 openid
        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appid, secret, dto.getCode()
        );

        Map<String, Object> res;
        try {
            // 使用 ResponseEntity 获取原始响应
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            String body = response.getBody();
            log.info("微信接口返回: {}", body);

            // 解析 JSON
            res = objectMapper.readValue(body, Map.class);
        } catch (Exception e) {
            log.error("调用微信接口失败", e);
            throw new BusinessException("微信登录服务异常，请稍后重试");
        }

        // 检查错误码
        if (res.containsKey("errcode")) {
            Integer errcode = (Integer) res.get("errcode");
            String errmsg = (String) res.get("errmsg");
            log.error("微信登录失败，errcode={}, errmsg={}", errcode, errmsg);

            // 常见错误提示
            if (errcode == 40029) {
                throw new BusinessException("登录码无效，请重新登录");
            } else if (errcode == 40163) {
                throw new BusinessException("登录码已被使用，请重新登录");
            }
            throw new BusinessException("微信登录验证失败: " + errmsg);
        }

        String openid = (String) res.get("openid");
        if (openid == null || openid.isEmpty()) {
            throw new BusinessException("微信授权失败，未获取到用户标识");
        }

        log.info("获取到 openid={}", openid);

        // 2. 查询用户是否存在
        R<UserFeignDTO> userR;
        try {
            userR = userFeignClient.getByOpenid(openid);
        } catch (Exception e) {
            log.error("调用 user-server 失败", e);
            throw new BusinessException("用户服务异常，请稍后重试");
        }

        if (userR == null || userR.getData() == null) {
            // 3. 不存在 → 自动注册
            log.info("用户不存在，自动注册");
            UserFeignDTO userDTO = new UserFeignDTO();
            userDTO.setOpenid(openid);
            userDTO.setNickname(dto.getNickName() != null ? dto.getNickName() : "微信用户");
            userDTO.setAvatar(dto.getAvatarUrl());
            userDTO.setStatus(1);

            R<Long> userIdR;
            try {
                userIdR = userFeignClient.save(userDTO);
            } catch (Exception e) {
                log.error("创建用户失败", e);
                throw new BusinessException("用户创建失败");
            }

            if (userIdR == null || userIdR.getData() == null) {
                throw new BusinessException("用户创建失败");
            }
            userDTO.setId(userIdR.getData());

            // 4. 生成 Token
            return buildLoginVO(userDTO);
        }

        // 5. 已存在 → 直接登录
        log.info("用户已存在，直接登录，userId={}", userR.getData().getId());
        UserFeignDTO user = userR.getData();
        return buildLoginVO(user);
    }

    /**
     * 构建登录返回信息
     */
    private LoginVO buildLoginVO(UserFeignDTO user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        String token = jwtUtil.generateToken(claims);

        return LoginVO.builder()
                .token(token)
                .userId(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
    }
}