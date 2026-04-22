package com.claim.mapper;

import org.apache.ibatis.annotations.Mapper; // 关键：导入 MyBatis 的 @Mapper 注解
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import com.claim.entity.EncryptionKey;
@Mapper
public interface EncryptionKeyMapper {

    @Insert("INSERT INTO encryption_key (key_value, iv_value, claim_id, create_time) " +
            "VALUES (#{keyValue}, #{ivValue}, #{claimId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(EncryptionKey key);

    @Select("SELECT * FROM encryption_key WHERE claim_id = #{claimId}")
    EncryptionKey findByClaimId(@Param("claimId") Integer claimId);
}