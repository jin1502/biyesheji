package com.claim.service;

import com.claim.entity.Policy;
import java.util.List;

public interface PolicyService {

    /**
     * 获取用户的所有有效保单
     * @param userId 用户ID
     * @return 保单列表
     */
    List<Policy> getUserPolicies(Integer userId);

    /**
     * 根据保单号查询保单
     * @param policyNo 保单号
     * @return 保单信息
     */
    Policy getByPolicyNo(String policyNo);

    /**
     * 根据ID查询保单
     * @param id 保单ID
     * @return 保单信息
     */
    Policy getById(Integer id);

    /**
     * 添加保单
     * @param policy 保单信息
     * @return 是否成功
     */
    boolean addPolicy(Policy policy);

    /**
     * 更新保单状态
     * @param id 保单ID
     * @param status 状态：0有效 1过期 2退保
     * @return 是否成功
     */
    boolean updateStatus(Integer id, Integer status);
}