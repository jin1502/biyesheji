package com.claim.service;

import com.claim.dto.ClaimAuditDTO;
import com.claim.dto.ClaimSubmitDTO;
import com.claim.dto.ClaimVO;
import com.claim.entity.ClaimMaterial;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

public interface ClaimService {
    Map<String, Object> getList(Integer userId, Integer role, String claimNo, Integer status,
                                Integer pageNum, Integer pageSize);
    ClaimVO getDetail(Integer id, Integer userId, Integer role);
    Integer submitClaim(ClaimSubmitDTO dto, Integer userId);
    void auditClaim(ClaimAuditDTO dto, Integer auditorId);
    String uploadMaterial(Integer claimId, MultipartFile file, Integer userId);
    List<ClaimMaterial> getMaterials(Integer claimId);
    void deleteMaterial(Integer id);
}