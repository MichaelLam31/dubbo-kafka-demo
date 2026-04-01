package com.example.demo.service;

import com.example.demo.api.UserService;
import com.example.demo.model.User;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户服务实现（Dubbo服务提供者）
 */
@Slf4j
@Service
@DubboService(version = "1.0.0", group = "user-service")
public class UserServiceImpl implements UserService {
    
    // 模拟用户数据库
    private final Map<Long, User> userDatabase = new ConcurrentHashMap<>();
    
    public UserServiceImpl() {
        // 初始化测试数据
        userDatabase.put(1L, new User(1L, "张三", "zhangsan@example.com", 100, "13800138001"));
        userDatabase.put(2L, new User(2L, "李四", "lisi@example.com", 200, "13800138002"));
        userDatabase.put(3L, new User(3L, "王五", "wangwu@example.com", 300, "13800138003"));
    }
    
    @Override
    public User getUserById(Long userId) {
        log.info("Dubbo服务被调用：查询用户ID={}", userId);
        User user = userDatabase.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在: " + userId);
        }
        return user;
    }
    
    @Override
    public User updateUserPoints(Long userId, Integer points) {
        log.info("Dubbo服务被调用：更新用户积分，userId={}, points={}", userId, points);
        User user = userDatabase.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在: " + userId);
        }
        user.setPoints(user.getPoints() + points);
        userDatabase.put(userId, user);
        log.info("用户积分更新成功：{} -> {}", user.getUsername(), user.getPoints());
        return user;
    }
    
    /**
     * 内部方法：获取用户信息（不通过Dubbo暴露）
     */
    public User getUserInternal(Long userId) {
        return userDatabase.get(userId);
    }
    
    /**
     * 内部方法：创建新用户
     */
    public User createUser(User user) {
        userDatabase.put(user.getId(), user);
        return user;
    }
}