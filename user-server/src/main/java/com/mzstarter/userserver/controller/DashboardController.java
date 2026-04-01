package com.mzstarter.userserver.controller;

import com.mzstarter.common.core.R;
import com.mzstarter.userserver.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 仪表盘统计控制器
 */
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;

    /**
     * 获取统计数据
     * 注意：这里只返回用户数，其他统计数据需要通过各自服务的/count接口获取
     */
    @GetMapping("/stats")
    public R<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userService.countTotal());
        return R.ok(stats);
    }
}
