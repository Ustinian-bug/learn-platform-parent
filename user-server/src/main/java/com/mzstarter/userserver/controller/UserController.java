package com.mzstarter.userserver.controller;

import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.core.R;
import com.mzstarter.userserver.entity.dto.UserDTO;
import com.mzstarter.userserver.entity.query.UserQuery;
import com.mzstarter.userserver.entity.vo.UserVO;
import com.mzstarter.userserver.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public R<PageResult<UserVO>> list(UserQuery query) {
        PageResult<UserVO> result = userService.pageList(query);
        return R.ok(result);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public R<UserVO> detail(@PathVariable Long id) {
        UserVO vo = userService.getDetail(id);
        return R.ok(vo);
    }

    /**
     * 新增用户
     */
    @PostMapping
    public R<Long> add(@RequestBody UserDTO dto) {
        Long id = userService.addUser(dto);
        return R.ok(id);
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody UserDTO dto) {
        userService.updateUser(id, dto);
        return R.ok();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return R.ok();
    }

    /**
     * 修改用户状态
     */
    @PutMapping("/{id}/status")
    public R<?> changeStatus(@PathVariable Long id, @RequestBody UserDTO dto) {
        userService.changeStatus(id, dto.getStatus());
        return R.ok();
    }

    /**
     * 重置密码
     */
    @PostMapping("/{id}/reset-password")
    public R<?> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return R.ok();
    }

    /**
     * 获取用户总数
     */
    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(userService.countTotal());
    }
}
