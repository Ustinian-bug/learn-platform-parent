package com.mzstarter.authserver.service.impl;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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

    @Override
    public LoginVO wxLogin(WxLoginDTO dto) {
        // 1. 获取微信 openid
        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appid, secret, dto.getCode()
        );

        Map<String, Object> res;
        try {
            res = restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            log.error("调用微信接口失败", e);
            throw new BusinessException("微信登录服务异常，请稍后重试");
        }

        if (res == null || res.containsKey("errcode")) {
            log.error("微信登录失败，返回：{}", res);
            throw new BusinessException("微信登录验证失败");
        }

        String openid = (String) res.get("openid");
        if (openid == null || openid.isEmpty()) {
            throw new BusinessException("微信授权失败，未获取到用户标识");
        }

        // 2. 查询用户是否存在
        R<UserFeignDTO> userR = userFeignClient.getByOpenid(openid);
        if (userR == null || userR.getData() == null) {
            // 3. 不存在 → 自动注册
            UserFeignDTO userDTO = new UserFeignDTO();
            userDTO.setOpenid(openid);
            userDTO.setNickname(dto.getNickName());
            userDTO.setAvatar(dto.getAvatarUrl());
            userDTO.setStatus(1);

            R<Long> userIdR = userFeignClient.save(userDTO);
            if (userIdR == null || userIdR.getData() == null) {
                throw new BusinessException("用户创建失败");
            }
            userDTO.setId(userIdR.getData());

            // 4. 生成 Token
            return buildLoginVO(userDTO);
        }

        // 5. 已存在 → 直接登录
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