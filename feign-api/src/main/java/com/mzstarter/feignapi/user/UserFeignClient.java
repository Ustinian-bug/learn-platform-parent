package com.mzstarter.feignapi.user;

import com.mzstarter.common.core.R;
import com.mzstarter.feignapi.user.dto.UserFeignDTO;
import com.mzstarter.feignapi.user.fallback.UserFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "user-server",
        fallback = UserFeignFallback.class,
        path = "/feign/user"
)
public interface UserFeignClient {

    @GetMapping("/getByOpenid")
    R<UserFeignDTO> getByOpenid(@RequestParam("openid") String openid);

    @GetMapping("/getByUsername")
    R<UserFeignDTO> getByUsername(@RequestParam("username") String username);

    @PostMapping("/save")
    R<Long> save(@RequestBody UserFeignDTO dto);

    @PutMapping("/update")
    R<?> update(@RequestBody UserFeignDTO dto);

    @GetMapping("/getById/{id}")
    R<UserFeignDTO> getById(@PathVariable("id") Long id);
}
