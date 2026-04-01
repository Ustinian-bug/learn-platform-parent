package com.mzstarter.userserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.userserver.entity.User;
import com.mzstarter.userserver.entity.dto.UserDTO;
import com.mzstarter.userserver.entity.query.UserQuery;
import com.mzstarter.userserver.entity.vo.UserVO;

public interface UserService extends IService<User> {
    
    /**
     * 根据openid获取用户
     */
    User getByOpenid(String openid);
    
    /**
     * 根据用户名获取用户
     */
    User getByUsername(String username);
    
    /**
     * 分页查询用户
     */
    PageResult<UserVO> pageList(UserQuery query);
    
    /**
     * 获取用户详情
     */
    UserVO getDetail(Long id);
    
    /**
     * 新增用户
     */
    Long addUser(UserDTO dto);
    
    /**
     * 更新用户
     */
    void updateUser(Long id, UserDTO dto);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
    
    /**
     * 修改用户状态
     */
    void changeStatus(Long id, Integer status);
    
    /**
     * 重置密码
     */
    void resetPassword(Long id);
    
    /**
     * 获取统计数据
     */
    long countTotal();

    /**
     * 获取当前登录用户信息（通过 userId）
     */
    UserVO getMyInfo(Long userId);

    /**
     * 更新当前登录用户信息
     */
    void updateMyInfo(Long userId, UserDTO dto);
}