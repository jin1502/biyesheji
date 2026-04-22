package com.claim.controller;

import com.claim.dto.LoginDTO;
import com.claim.dto.RegisterDTO;
import com.claim.entity.User;
import com.claim.service.UserService;
import com.claim.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody @Valid LoginDTO loginDTO) {
        return Result.success(userService.login(loginDTO));
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success(null);
    }

    @GetMapping("/profile")
    public Result<User> getProfile(@RequestAttribute("userId") Integer userId) {
        return Result.success(userService.getProfile(userId));
    }
}