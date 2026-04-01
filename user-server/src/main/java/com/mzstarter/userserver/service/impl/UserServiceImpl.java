package com.mzstarter.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mzstarter.common.constant.CommonConstant;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.common.util.PasswordUtil;
import com.mzstarter.userserver.entity.User;
import com.mzstarter.userserver.entity.dto.UserDTO;
import com.mzstarter.userserver.entity.query.UserQuery;
import com.mzstarter.userserver.entity.vo.UserVO;
import com.mzstarter.userserver.mapper.UserMapper;
import com.mzstarter.userserver.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User getByOpenid(String openid) {
        return getOne(new LambdaQueryWrapper<User>()
                .eq(User::getOpenid, openid)
                .last("LIMIT 1"));
    }

    @Override
    public User getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .last("LIMIT 1"));
    }

    @Override
    public PageResult<UserVO> pageList(UserQuery query) {
        Page<User> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索：用户名或昵称
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(User::getUsername, query.getKeyword())
                    .or()
                    .like(User::getNickname, query.getKeyword())
                    .or()
                    .like(User::getPhone, query.getKeyword())
            );
        }
        
        // 角色筛选
        if (query.getRole() != null) {
            wrapper.eq(User::getRole, query.getRole());
        }
        
        // 状态筛选
        if (query.getStatus() != null) {
            wrapper.eq(User::getStatus, query.getStatus());
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(User::getCreateTime);
        
        Page<User> result = page(page, wrapper);
        
        // 转换为VO
        List<UserVO> voList = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), 
                query.getPageNum(), query.getPageSize());
    }

    @Override
    public UserVO getDetail(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return toVO(user);
    }

    @Override
    public Long addUser(UserDTO dto) {
        // 检查用户名是否已存在
        if (StringUtils.hasText(dto.getUsername())) {
            User existUser = getByUsername(dto.getUsername());
            if (existUser != null) {
                throw new BusinessException("用户名已存在");
            }
        }
        
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        
        // 设置默认密码
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword(PasswordUtil.simpleEncrypt(CommonConstant.DEFAULT_PASSWORD));
        } else {
            user.setPassword(PasswordUtil.simpleEncrypt(user.getPassword()));
        }
        
        // 设置默认值
        if (user.getRole() == null) {
            user.setRole(CommonConstant.ROLE_USER);
        }
        if (user.getStatus() == null) {
            user.setStatus(CommonConstant.STATUS_ENABLED);
        }
        
        save(user);
        return user.getId();
    }

    @Override
    public void updateUser(Long id, UserDTO dto) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 如果修改了用户名，检查是否冲突
        if (StringUtils.hasText(dto.getUsername()) && 
            !dto.getUsername().equals(user.getUsername())) {
            User existUser = getByUsername(dto.getUsername());
            if (existUser != null) {
                throw new BusinessException("用户名已存在");
            }
        }
        
        // 更新字段
        if (StringUtils.hasText(dto.getUsername())) {
            user.setUsername(dto.getUsername());
        }
        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        if (StringUtils.hasText(dto.getAvatar())) {
            user.setAvatar(dto.getAvatar());
        }
        if (StringUtils.hasText(dto.getPhone())) {
            user.setPhone(dto.getPhone());
        }
        if (StringUtils.hasText(dto.getEmail())) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getRole() != null) {
            user.setRole(dto.getRole());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        
        // 如果传了密码，则更新密码
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(PasswordUtil.simpleEncrypt(dto.getPassword()));
        }
        
        updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 管理员不能删除自己
        if (user.getRole() == CommonConstant.ROLE_ADMIN) {
            throw new BusinessException("不能删除管理员账号");
        }
        
        removeById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public void resetPassword(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setPassword(PasswordUtil.simpleEncrypt(CommonConstant.DEFAULT_PASSWORD));
        updateById(user);
    }

    @Override
    public long countTotal() {
        return count();
    }

    @Override
    public UserVO getMyInfo(Long userId) {
        return getDetail(userId);
    }

    @Override
    public void updateMyInfo(Long userId, UserDTO dto) {
        User user = getById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        if (StringUtils.hasText(dto.getNickname())) user.setNickname(dto.getNickname());
        if (StringUtils.hasText(dto.getAvatar()))   user.setAvatar(dto.getAvatar());
        if (StringUtils.hasText(dto.getPhone()))    user.setPhone(dto.getPhone());
        if (StringUtils.hasText(dto.getEmail()))    user.setEmail(dto.getEmail());
        updateById(user);
    }

    /**
     * 实体转VO
     */
    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}