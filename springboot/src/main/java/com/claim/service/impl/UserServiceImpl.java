package com.claim.service.impl;

import com.claim.dto.LoginDTO;
import com.claim.dto.RegisterDTO;
import com.claim.entity.User;
import com.claim.mapper.UserMapper;
import com.claim.service.UserService;
import com.claim.util.DESUtil;
import com.claim.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        User user = userMapper.findByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (!encoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 解密敏感信息（使用用户盐值）
        if (user.getPhone() != null && user.getSalt() != null) user.setPhone(decryptWithSalt(user.getPhone(), user.getSalt()));
        if (user.getIdCard() != null && user.getSalt() != null) user.setIdCard(decryptWithSalt(user.getIdCard(), user.getSalt()));

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);
        return result;
    }

    @Override
    public void register(RegisterDTO dto) {
        User existing = userMapper.findByUsername(dto.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 生成随机盐值
        String salt = generateSalt();
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setSalt(salt);
        user.setRealName(dto.getRealName());
        if (dto.getPhone() != null) user.setPhone(encryptWithSalt(dto.getPhone(), salt));
        if (dto.getIdCard() != null) user.setIdCard(encryptWithSalt(dto.getIdCard(), salt));
        user.setRole(3); // 普通用户
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    @Override
    public User getProfile(Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 解密敏感信息（使用用户盐值）
        if (user.getPhone() != null && user.getSalt() != null) user.setPhone(decryptWithSalt(user.getPhone(), user.getSalt()));
        if (user.getIdCard() != null && user.getSalt() != null) user.setIdCard(decryptWithSalt(user.getIdCard(), user.getSalt()));
        return user;
    }
    
    // 生成随机盐值
    private String generateSalt() {
        return DESUtil.generateKey();
    }
    
    // 使用盐值加密
    private String encryptWithSalt(String plainText, String salt) {
        // 将盐值作为密钥使用，使用固定的 IV 以确保解密一致性
        return DESUtil.encrypt(plainText, salt, "Ti6XCPWxfRk=");
    }
    
    // 使用盐值解密
    private String decryptWithSalt(String cipherText, String salt) {
        // 使用与加密相同的 IV
        return DESUtil.decrypt(cipherText, salt, "Ti6XCPWxfRk=");
    }
}