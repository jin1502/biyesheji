package com.claim.service;

import com.claim.dto.LoginDTO;
import com.claim.dto.RegisterDTO;
import com.claim.entity.User;
import java.util.Map;

public interface UserService {
    Map<String, Object> login(LoginDTO loginDTO);
    void register(RegisterDTO registerDTO);
    User getProfile(Integer userId);
}