package com.example.demo.model;

import lombok.Data;
import java.io.Serializable;

/**
 * 用户实体类
 */
@Data
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String username;
    private String email;
    private Integer points; // 用户积分
    private String phone;
    
    public User() {}
    
    public User(Long id, String username, String email, Integer points, String phone) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.points = points;
        this.phone = phone;
    }
}