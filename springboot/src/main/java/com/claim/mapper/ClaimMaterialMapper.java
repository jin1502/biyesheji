package com.claim.mapper;

import com.claim.entity.ClaimMaterial;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Options;
import java.util.List;

@Mapper
public interface ClaimMaterialMapper {

    @Select("SELECT * FROM claim_material WHERE id = #{id}")
    ClaimMaterial findById(@Param("id") Integer id);

    @Select("SELECT * FROM claim_material WHERE claim_id = #{claimId}")
    List<ClaimMaterial> findByClaimId(@Param("claimId") Integer claimId);

    @Insert("INSERT INTO claim_material (claim_id, file_name, file_path, file_type, file_size, upload_user_id, upload_time) " +
            "VALUES (#{claimId}, #{fileName}, #{filePath}, #{fileType}, #{fileSize}, #{uploadUserId}, #{uploadTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ClaimMaterial material);

    @Delete("DELETE FROM claim_material WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);
}
