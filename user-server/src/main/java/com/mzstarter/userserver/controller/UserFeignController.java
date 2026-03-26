package com.mzstarter.userserver.controller;

import com.mzstarter.common.core.R;
import com.mzstarter.feignapi.user.dto.UserFeignDTO;
import com.mzstarter.userserver.entity.User;
import com.mzstarter.userserver.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feign/user")
@RequiredArgsConstructor
public class UserFeignController {

    private final UserService userService;

    @GetMapping("/getByOpenid")
    public R<UserFeignDTO> getByOpenid(@RequestParam String openid) {
        User user = userService.getByOpenid(openid);
        if (user == null) return R.ok(null);

        UserFeignDTO dto = new UserFeignDTO();
        BeanUtils.copyProperties(user, dto);
        return R.ok(dto);
    }

    @PostMapping("/save")
    public R<Long> save(@RequestBody UserFeignDTO dto) {
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        userService.save(user);
        return R.ok(user.getId());
    }
}