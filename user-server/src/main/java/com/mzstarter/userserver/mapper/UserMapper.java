package com.mzstarter.userserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mzstarter.userserver.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}