package com.claim.mapper;

import com.claim.entity.Policy;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PolicyMapper {

    @Select("SELECT * FROM policy WHERE user_id = #{userId} AND status = 0 ORDER BY create_time DESC")
    List<Policy> findByUserId(@Param("userId") Integer userId);

    @Select("SELECT * FROM policy WHERE policy_no = #{policyNo}")
    Policy findByPolicyNo(@Param("policyNo") String policyNo);

    @Select("SELECT policy_no FROM policy ORDER BY policy_no DESC LIMIT 1")
    String getLatestPolicyNo();

    @Select("SELECT * FROM policy WHERE id = #{id}")
    Policy findById(@Param("id") Integer id);

    @Insert("INSERT INTO policy (policy_no, user_id, policy_type, insured_amount, premium, " +
            "start_date, end_date, status, material_path, create_time) " +
            "VALUES (#{policyNo}, #{userId}, #{policyType}, #{insuredAmount}, #{premium}, " +
            "#{startDate}, #{endDate}, #{status}, #{materialPath}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Policy policy);

    @Update("UPDATE policy SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);
}