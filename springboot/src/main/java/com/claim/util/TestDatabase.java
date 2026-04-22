package com.claim.util;

import com.claim.entity.User;
import com.claim.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TestDatabase implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Override
    public void run(String... args) throws Exception {
        // System.out.println("测试数据库连接...");
        // User user = userMapper.findById(1);
        // if (user != null) {
        //     System.out.println("用户ID: " + user.getId());
        //     System.out.println("用户名: " + user.getUsername());
        //     System.out.println("真实姓名: " + user.getRealName());
        //     System.out.println("手机号(加密): " + user.getPhone());
        //     System.out.println("身份证号(加密): " + user.getIdCard());
        //     System.out.println("角色: " + user.getRole());
        //     
        //     // 解密测试
        //     if (user.getPhone() != null) {
        //         String decryptedPhone = DESUtil.decrypt(user.getPhone());
        //         System.out.println("手机号(解密): " + decryptedPhone);
        //     }
        //     if (user.getIdCard() != null) {
        //         String decryptedIdCard = DESUtil.decrypt(user.getIdCard());
        //         System.out.println("身份证号(解密): " + decryptedIdCard);
        //     }
        // } else {
        //     System.out.println("未找到用户");
        // }
    }
}
