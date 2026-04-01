package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务REST控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserServiceImpl userService;
    
    public UserController(UserServiceImpl userService) {
        this.userService = userService;
    }
    
    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        log.info("查询用户信息：id={}", id);
        User user = userService.getUserInternal(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user;
    }
    
    @GetMapping
    public List<User> getAllUsers() {
        // 这里只是示例，实际应该从数据库查询
        return List.of(
            new User(1L, "张三", "zhangsan@example.com", 100, "13800138001"),
            new User(2L, "李四", "lisi@example.com", 200, "13800138002"),
            new User(3L, "王五", "wangwu@example.com", 300, "13800138003")
        );
    }
    
    @PostMapping
    public User createUser(@RequestBody User user) {
        log.info("创建用户：{}", user.getUsername());
        return userService.createUser(user);
    }
    
    @GetMapping("/health")
    public String health() {
        return "User Service is running";
    }
}