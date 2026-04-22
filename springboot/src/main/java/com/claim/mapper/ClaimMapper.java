package com.claim.mapper;

import com.claim.dto.ClaimVO;
import com.claim.entity.Claim;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Options;
import java.util.List;

@Mapper
public interface ClaimMapper {

    @Select("SELECT * FROM claim WHERE id = #{id}")
    Claim findById(@Param("id") Integer id);

    @Select("SELECT * FROM claim WHERE id = #{id}")
    Claim findDetailById(@Param("id") Integer id);

    @Select("<script>" +
            "SELECT c.*, u.real_name as userName, p.policy_no, p.policy_type " +
            "FROM claim c " +
            "LEFT JOIN user u ON c.user_id = u.id " +
            "LEFT JOIN policy p ON c.policy_id = p.id " +
            "WHERE 1=1 " +
            "<if test='userId != null'> AND c.user_id = #{userId} </if>" +
            "<if test='claimNo != null and claimNo != \"\"'> AND c.claim_no LIKE CONCAT('%', #{claimNo}, '%') </if>" +
            "<if test='status != null'> AND c.status = #{status} </if>" +
            "ORDER BY c.submit_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<ClaimVO> findList(@Param("userId") Integer userId,
                           @Param("claimNo") String claimNo,
                           @Param("status") Integer status,
                           @Param("offset") Integer offset,
                           @Param("pageSize") Integer pageSize);

    @Select("<script>" +
            "SELECT COUNT(*) FROM claim c WHERE 1=1 " +
            "<if test='userId != null'> AND c.user_id = #{userId} </if>" +
            "<if test='claimNo != null and claimNo != \"\"'> AND c.claim_no LIKE CONCAT('%', #{claimNo}, '%') </if>" +
            "<if test='status != null'> AND c.status = #{status} </if>" +
            "</script>")
    Long countList(@Param("userId") Integer userId,
                   @Param("claimNo") String claimNo,
                   @Param("status") Integer status);

    @Insert("INSERT INTO claim (claim_no, user_id, policy_id, id_card_encrypted, " +
            "diagnosis_encrypted, bank_card_encrypted, claim_amount, claim_date, " +
            "submit_time, status) " +
            "VALUES (#{claimNo}, #{userId}, #{policyId}, #{idCardEncrypted}, " +
            "#{diagnosisEncrypted}, #{bankCardEncrypted}, #{claimAmount}, #{claimDate}, " +
            "#{submitTime}, 0)" )
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Claim claim);

    @Update("UPDATE claim SET status = #{status}, auditor_id = #{auditorId}, " +
            "audit_time = #{auditTime}, audit_comment = #{auditComment} " +
            "WHERE id = #{id}")
    int updateAudit(Claim claim);
    
    @Update("UPDATE claim SET key_id = #{keyId} WHERE id = #{id}")
    int updateKeyId(@Param("id") Integer id, @Param("keyId") Integer keyId);
}