package com.claim.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Integer id;
    private String username;
    private String password;        // BCrypt 哈希值，不可逆
    private String salt;            // 盐值，用于敏感信息加密
    private String realName;
    private String phone;           // 加盐加密密文
    private String idCard;          // 加盐加密密文
    private Integer role;           // 1:管理员 2:理赔员 3:普通用户
    private LocalDateTime createTime;
}