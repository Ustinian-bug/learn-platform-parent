package com.mzstarter.feignapi.user;

import com.mzstarter.common.core.R;
import com.mzstarter.feignapi.user.dto.UserFeignDTO;
import com.mzstarter.feignapi.user.fallback.UserFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "user-server",
        fallback = UserFeignFallback.class,
        path = "/feign/user"
)
public interface UserFeignClient {

    @GetMapping("/getByOpenid")
    R<UserFeignDTO> getByOpenid(@RequestParam("openid") String openid);

    @PostMapping("/save")
    R<Long> save(@RequestBody UserFeignDTO dto);

    @GetMapping("/getById/{id}")
    R<UserFeignDTO> getById(@PathVariable("id") Long id);
}