package com.mzstarter.feignapi.user.fallback;

import com.mzstarter.common.core.R;
import com.mzstarter.common.enums.ResultCode;
import com.mzstarter.feignapi.user.UserFeignClient;
import com.mzstarter.feignapi.user.dto.UserFeignDTO;
import org.springframework.stereotype.Component;

@Component
public class UserFeignFallback implements UserFeignClient {

    @Override
    public R<UserFeignDTO> getByOpenid(String openid) {
        return R.fail(ResultCode.ERROR.getCode(), "用户服务调用失败");
    }

    @Override
    public R<UserFeignDTO> getByUsername(String username) {
        return R.fail(ResultCode.ERROR.getCode(), "用户服务调用失败");
    }

    @Override
    public R<Long> save(UserFeignDTO dto) {
        return R.fail(ResultCode.ERROR.getCode(), "用户服务调用失败");
    }

    @Override
    public R<?> update(UserFeignDTO dto) {
        return R.fail(ResultCode.ERROR.getCode(), "用户服务调用失败");
    }

    @Override
    public R<UserFeignDTO> getById(Long id) {
        return R.fail(ResultCode.ERROR.getCode(), "用户服务调用失败");
    }
}