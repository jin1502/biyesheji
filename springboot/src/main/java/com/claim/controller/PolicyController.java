package com.claim.controller;

import com.claim.entity.Policy;
import com.claim.service.PolicyService;
import com.claim.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/policy")
public class PolicyController {

    @Autowired
    private PolicyService policyService;

    @GetMapping("/list")
    public Result<List<Policy>> getUserPolicies(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        List<Policy> policies = policyService.getUserPolicies(userId);
        return Result.success(policies);
    }
}