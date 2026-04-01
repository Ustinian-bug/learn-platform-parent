package com.mzstarter.userserver.controller;

import com.mzstarter.common.core.R;
import com.mzstarter.feignapi.user.dto.UserFeignDTO;
import com.mzstarter.userserver.entity.User;
import com.mzstarter.userserver.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 用户服务 Feign 接口
 */
@Slf4j
@RestController
@RequestMapping("/feign/user")
@RequiredArgsConstructor
public class UserFeignController {

    private final UserService userService;

    /**
     * 根据 openid 获取用户
     */
    @GetMapping("/getByOpenid")
    public R<UserFeignDTO> getByOpenid(@RequestParam String openid) {
        try {
            log.info("Feign 接口调用：getByOpenid, openid={}", openid);
            
            if (openid == null || openid.isEmpty()) {
                log.warn("openid 为空");
                return R.ok(null);
            }
            
            User user = userService.getByOpenid(openid);
            if (user == null) {
                log.info("openid={} 对应的用户不存在", openid);
                return R.ok(null);
            }

            UserFeignDTO dto = new UserFeignDTO();
            BeanUtils.copyProperties(user, dto);
            log.info("成功获取用户信息，userId={}", user.getId());
            return R.ok(dto);
        } catch (Exception e) {
            log.error("getByOpenid 处理异常，openid={}", openid, e);
            throw e; // 让全局异常处理器捕获
        }
    }

    /**
     * 根据用户名获取用户（用于管理员登录）
     */
    @GetMapping("/getByUsername")
    public R<UserFeignDTO> getByUsername(@RequestParam String username) {
        try {
            log.info("Feign 接口调用：getByUsername, username={}", username);
                
            if (username == null || username.isEmpty()) {
                log.warn("username 为空");
                return R.ok(null);
            }
                
            User user = userService.getByUsername(username);
            if (user == null) {
                log.info("username={} 对应的用户不存在", username);
                return R.ok(null);
            }
    
            UserFeignDTO dto = new UserFeignDTO();
            BeanUtils.copyProperties(user, dto);
            dto.setPassword(user.getPassword()); // 登录验证需要密码
            dto.setRole(user.getRole());
            log.info("成功获取用户信息，userId={}", user.getId());
            return R.ok(dto);
        } catch (Exception e) {
            log.error("getByUsername 处理异常，username={}", username, e);
            throw e;
        }
    }
    
    /**
     * 根据 ID 获取用户
     */
    @GetMapping("/getById/{id}")
    public R<UserFeignDTO> getById(@PathVariable Long id) {
        try {
            log.info("Feign 接口调用：getById, id={}", id);
                
            if (id == null) {
                log.warn("id 为空");
                return R.ok(null);
            }
                
            User user = userService.getById(id);
            if (user == null) {
                log.info("id={} 对应的用户不存在", id);
                return R.ok(null);
            }
    
            UserFeignDTO dto = new UserFeignDTO();
            BeanUtils.copyProperties(user, dto);
            log.info("成功获取用户信息，userId={}", user.getId());
            return R.ok(dto);
        } catch (Exception e) {
            log.error("getById 处理异常，id={}", id, e);
            throw e;
        }
    }
    
    /**
     * 保存用户
     */
    @PostMapping("/save")
    public R<Long> save(@RequestBody UserFeignDTO dto) {
        try {
            log.info("Feign 接口调用：save, dto={}", dto);
                
            if (dto == null) {
                log.warn("保存的用户 DTO 为空");
                return R.fail("参数不能为空");
            }
                
            User user = new User();
            BeanUtils.copyProperties(dto, user);
            userService.save(user);
            log.info("成功保存用户，userId={}", user.getId());
            return R.ok(user.getId());
        } catch (Exception e) {
            log.error("save 处理异常，dto={}", dto, e);
            throw e;
        }
    }
    
    /**
     * 更新用户
     */
    @PutMapping("/update")
    public R<?> update(@RequestBody UserFeignDTO dto) {
        try {
            log.info("Feign 接口调用：update, dto={}", dto);
                
            if (dto == null || dto.getId() == null) {
                log.warn("更新的用户 DTO 或 ID 为空");
                return R.fail("参数不能为空");
            }
                
            User user = userService.getById(dto.getId());
            if (user == null) {
                log.info("id={} 对应的用户不存在", dto.getId());
                return R.fail("用户不存在");
            }
            BeanUtils.copyProperties(dto, user);
            userService.updateById(user);
            log.info("成功更新用户，userId={}", user.getId());
            return R.ok();
        } catch (Exception e) {
            log.error("update 处理异常，dto={}", dto, e);
            throw e;
        }
    }
}