package com.mzstarter.userserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mzstarter.userserver.entity.User;

public interface UserService extends IService<User> {
    User getByOpenid(String openid);
}