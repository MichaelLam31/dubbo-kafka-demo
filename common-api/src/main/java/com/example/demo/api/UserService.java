package com.example.demo.api;

import com.example.demo.model.User;

/**
 * 用户服务接口（Dubbo服务提供者接口）
 */
public interface UserService {
    
    /**
     * 根据用户ID查询用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserById(Long userId);
    
    /**
     * 更新用户积分
     * @param userId 用户ID
     * @param points 增加的积分
     * @return 更新后的用户信息
     */
    User updateUserPoints(Long userId, Integer points);
}