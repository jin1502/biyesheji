package com.claim.service.impl;

import com.claim.entity.Policy;
import com.claim.mapper.PolicyMapper;
import com.claim.service.PolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PolicyServiceImpl implements PolicyService {

    @Autowired
    private PolicyMapper policyMapper;

    @Override
    public List<Policy> getUserPolicies(Integer userId) {
        return policyMapper.findByUserId(userId);
    }

    @Override
    public Policy getByPolicyNo(String policyNo) {
        return policyMapper.findByPolicyNo(policyNo);
    }

    @Override
    public Policy getById(Integer id) {
        return policyMapper.findById(id);
    }

    @Override
    @Transactional
    public boolean addPolicy(Policy policy) {
        // 生成保单号（如果前端没有传入）
        if (policy.getPolicyNo() == null || policy.getPolicyNo().isEmpty()) {
            policy.setPolicyNo(generatePolicyNo());
        }

        // 设置创建时间
        policy.setCreateTime(LocalDateTime.now());

        // 默认状态为有效
        if (policy.getStatus() == null) {
            policy.setStatus(0);
        }

        return policyMapper.insert(policy) > 0;
    }

    @Override
    @Transactional
    public boolean updateStatus(Integer id, Integer status) {
        // 参数校验
        if (id == null || id <= 0) {
            throw new RuntimeException("保单ID无效");
        }
        if (status == null || (status < 0 || status > 2)) {
            throw new RuntimeException("状态值无效，必须为0、1或2");
        }

        // 检查保单是否存在
        Policy policy = policyMapper.findById(id);
        if (policy == null) {
            throw new RuntimeException("保单不存在");
        }

        // 更新状态
        int result = policyMapper.updateStatus(id, status);
        return result > 0;
    }

    /**
     * 生成保单号
     * 格式：POL + 年份 + 月份 + 6位随机数
     */
    private String generatePolicyNo() {
        LocalDate now = LocalDate.now();
        String year = String.valueOf(now.getYear());
        String month = String.valueOf(now.getMonthValue());
        String random = String.valueOf((int)(Math.random() * 900000) + 100000);
        return "POL" + year + month + random;
    }
}