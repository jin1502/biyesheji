package com.claim.service.impl;

import com.claim.dto.ClaimAuditDTO;
import com.claim.dto.ClaimSubmitDTO;
import com.claim.dto.ClaimVO;
import com.claim.entity.*;
import com.claim.mapper.*;
import com.claim.service.ClaimService;
import com.claim.util.DESUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ClaimServiceImpl implements ClaimService {

    @Autowired
    private ClaimMapper claimMapper;

    @Autowired
    private PolicyMapper policyMapper;

    @Autowired
    private EncryptionKeyMapper encryptionKeyMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ClaimMaterialMapper claimMaterialMapper;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public Map<String, Object> getList(Integer userId, Integer role, String claimNo,
                                       Integer status, Integer pageNum, Integer pageSize) {
        // 普通用户只能看到自己的理赔记录
        Integer queryUserId = (role == 3) ? userId : null;
        Integer offset = (pageNum - 1) * pageSize;

        List<ClaimVO> list = claimMapper.findList(queryUserId, claimNo, status, offset, pageSize);
        Long total = claimMapper.countList(queryUserId, claimNo, status);

        // 解密敏感信息（仅当有权限时）
        for (ClaimVO vo : list) {
            // 只有审核员或管理员才能看到解密后的敏感信息
            if (role == 1 || role == 2) {
                if (vo.getIdCard() != null) {
                    vo.setIdCard(DESUtil.decrypt(vo.getIdCard()));
                }
                if (vo.getDiagnosis() != null) {
                    vo.setDiagnosis(DESUtil.decrypt(vo.getDiagnosis()));
                }
                if (vo.getBankCard() != null) {
                    vo.setBankCard(DESUtil.decrypt(vo.getBankCard()));
                }
            } else {
                // 普通用户：敏感信息脱敏展示
                if (vo.getIdCard() != null) {
                    vo.setIdCard(maskIdCard(vo.getIdCard()));
                }
                if (vo.getBankCard() != null) {
                    vo.setBankCard(maskBankCard(vo.getBankCard()));
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    @Override
    public ClaimVO getDetail(Integer id, Integer userId, Integer role) {
        Claim claim = claimMapper.findDetailById(id);
        if (claim == null) {
            throw new RuntimeException("理赔记录不存在");
        }

        ClaimVO vo = new ClaimVO();
        vo.setId(claim.getId());
        vo.setClaimNo(claim.getClaimNo());
        vo.setUserId(claim.getUserId());
        vo.setClaimAmount(claim.getClaimAmount());
        vo.setClaimDate(claim.getClaimDate());
        vo.setSubmitTime(claim.getSubmitTime());
        vo.setStatus(claim.getStatus());
        vo.setAuditTime(claim.getAuditTime());
        vo.setAuditComment(claim.getAuditComment());

        User user = userMapper.findById(claim.getUserId());
        if (user != null) {
            vo.setUserName(user.getRealName());
        }

        Policy policy = policyMapper.findById(claim.getPolicyId());
        if (policy != null) {
            vo.setPolicyNo(policy.getPolicyNo());
            vo.setPolicyType(policy.getPolicyType());
        }

        if (claim.getAuditorId() != null) {
            User auditor = userMapper.findById(claim.getAuditorId());
            if (auditor != null) {
                vo.setAuditorName(auditor.getRealName());
            }
        }

        EncryptionKey key = encryptionKeyMapper.findByClaimId(id);
        if (key != null) {
            // 从用户信息中获取盐值，用于解密身份证号
            if (user != null && user.getSalt() != null) {
                if (claim.getIdCardEncrypted() != null) {
                    vo.setIdCard(decryptWithSalt(claim.getIdCardEncrypted(), user.getSalt()));
                }
            } else {
                if (claim.getIdCardEncrypted() != null) {
                    vo.setIdCard(DESUtil.decrypt(claim.getIdCardEncrypted(), key.getKeyValue(), key.getIvValue()));
                }
            }
            if (claim.getDiagnosisEncrypted() != null) {
                vo.setDiagnosis(DESUtil.decrypt(claim.getDiagnosisEncrypted(), key.getKeyValue(), key.getIvValue()));
            }
            if (claim.getBankCardEncrypted() != null) {
                vo.setBankCard(DESUtil.decrypt(claim.getBankCardEncrypted(), key.getKeyValue(), key.getIvValue()));
            }
        }

        if (role == 3) {
            if (vo.getIdCard() != null) {
                vo.setIdCard(maskIdCard(vo.getIdCard()));
            }
            if (vo.getBankCard() != null) {
                vo.setBankCard(maskBankCard(vo.getBankCard()));
            }
        }

        return vo;
    }

    @Override
    @Transactional
    public Integer submitClaim(ClaimSubmitDTO dto, Integer userId) {
        // 1. 获取当前用户信息
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 2. 自动生成保单号
        String policyNo = generatePolicyNo();
        
        // 3. 创建保单记录
        Policy policy = new Policy();
        policy.setPolicyNo(policyNo);
        policy.setUserId(userId);
        policy.setPolicyType(dto.getPolicyType());
        policy.setInsuredAmount(dto.getClaimAmount()); // 使用理赔金额作为保险金额
        policy.setPremium(dto.getClaimAmount().multiply(new BigDecimal("0.1"))); // 保费为保额的10%
        policy.setStartDate(LocalDate.now());
        policy.setEndDate(LocalDate.now().plusYears(1));
        policy.setStatus(0);
        policy.setMaterialPath(dto.getMaterialPath()); // 设置理赔材料路径
        policy.setCreateTime(LocalDateTime.now());
        policyMapper.insert(policy);

        // 4. 生成理赔单号
        String claimNo = generateClaimNo();

        // 5. 生成独立的DES密钥和IV,每条记录使用不同密钥
        String keyValue = DESUtil.generateKey();
        String ivValue = DESUtil.generateIv();

        // 6. 加密敏感信息（从用户信息中获取身份证号和手机号）
        // 先解密用户信息中的敏感数据
        String decryptedIdCard = null;
        String decryptedPhone = null;
        if (user.getIdCard() != null && !user.getIdCard().isEmpty()) {
            decryptedIdCard = decryptWithSalt(user.getIdCard(), user.getSalt());
        }
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            decryptedPhone = decryptWithSalt(user.getPhone(), user.getSalt());
        }
        // 再加密存储到理赔记录
        String encryptedIdCard = null;
        String encryptedPhone = null;
        if (decryptedIdCard != null) {
            encryptedIdCard = encryptWithSalt(decryptedIdCard, user.getSalt());
        }
        if (decryptedPhone != null) {
            encryptedPhone = encryptWithSalt(decryptedPhone, user.getSalt());
        }
        String encryptedDiagnosis = DESUtil.encrypt(dto.getDiagnosis(), keyValue, ivValue);
        String encryptedBankCard = DESUtil.encrypt(dto.getBankCard(), keyValue, ivValue);

        // 7. 创建理赔记录
        Claim claim = new Claim();
        claim.setClaimNo(claimNo);
        claim.setUserId(userId);
        claim.setPolicyId(policy.getId());
        claim.setIdCardEncrypted(encryptedIdCard);
        claim.setDiagnosisEncrypted(encryptedDiagnosis);
        claim.setBankCardEncrypted(encryptedBankCard);
        claim.setClaimAmount(dto.getClaimAmount());
        claim.setClaimDate(dto.getClaimDate());
        claim.setSubmitTime(LocalDateTime.now());
        claim.setStatus(0);
        claimMapper.insert(claim);

        // 保存密钥
        EncryptionKey encryptionKey = new EncryptionKey();
        encryptionKey.setKeyValue(keyValue);
        encryptionKey.setIvValue(ivValue);
        encryptionKey.setClaimId(claim.getId());
        encryptionKey.setCreateTime(LocalDateTime.now());
        encryptionKeyMapper.insert(encryptionKey);

        // 更新claim的key_id
        claimMapper.updateKeyId(claim.getId(), encryptionKey.getId());

        return claim.getId();
    }

    @Override
    @Transactional
    public void auditClaim(ClaimAuditDTO dto, Integer auditorId) {
        Claim claim = claimMapper.findById(dto.getClaimId());
        if (claim == null) {
            throw new RuntimeException("理赔记录不存在");
        }

        claim.setStatus(dto.getStatus());
        claim.setAuditorId(auditorId);
        claim.setAuditTime(LocalDateTime.now());
        claim.setAuditComment(dto.getComment());
        claimMapper.updateAudit(claim);
    }





    /**
     * 生成理赔单号
     */
    private String generateClaimNo() {
        return "CLM" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    /**
     * 生成保单号
     */
    private String generatePolicyNo() {
        return "POL" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    /**
     * 身份证号脱敏
     */
    private String maskIdCard(String idCard) {
        if (idCard == null || idCard.isEmpty()) return "****";
        if (idCard.length() < 10) return "****";
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * 银行卡号脱敏
     */
    private String maskBankCard(String bankCard) {
        if (bankCard == null || bankCard.isEmpty()) return "****";
        if (bankCard.length() < 8) return "****";
        return bankCard.substring(0, 4) + "****" + bankCard.substring(bankCard.length() - 4);
    }
    
    /**
     * 使用盐值加密
     */
    private String encryptWithSalt(String plainText, String salt) {
        // 直接使用盐值作为密钥，不做长度处理
        // 盐值是通过 DESUtil.generateKey() 生成的，已经是有效的 Base64 编码密钥
        return DESUtil.encrypt(plainText, salt, "Ti6XCPWxfRk=");
    }
    
    /**
     * 使用盐值解密
     */
    private String decryptWithSalt(String cipherText, String salt) {
        // 直接使用盐值作为密钥，不做长度处理
        // 盐值是通过 DESUtil.generateKey() 生成的，已经是有效的 Base64 编码密钥
        return DESUtil.decrypt(cipherText, salt, "Ti6XCPWxfRk=");
    }

    @Override
    @Transactional
    public String uploadMaterial(Integer claimId, MultipartFile file, Integer userId) {
        // 校验理赔记录是否存在
        Claim claim = claimMapper.findById(claimId);
        if (claim == null) {
            throw new RuntimeException("理赔记录不存在");
        }

        // 获取文件信息
        String originalFilename = file.getOriginalFilename();
        String fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();

        // 生成存储路径
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String newFileName = UUID.randomUUID().toString() + "." + fileType;
        String relativePath = "/uploads/claim/" + dateDir + "/" + newFileName;
        String absolutePath = uploadPath + relativePath;

        // 创建目录
        File destFile = new File(absolutePath);
        if (!destFile.getParentFile().exists()) {
            destFile.getParentFile().mkdirs();
        }

        // 保存文件
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败", e);
        }

        // 保存记录到数据库
        ClaimMaterial material = new ClaimMaterial();
        material.setClaimId(claimId);
        material.setFileName(originalFilename);
        material.setFilePath(relativePath);
        material.setFileType(fileType);
        material.setFileSize(file.getSize());
        material.setUploadUserId(userId);
        material.setUploadTime(LocalDateTime.now());
        claimMaterialMapper.insert(material);

        return relativePath;
    }

    @Override
    public List<ClaimMaterial> getMaterials(Integer claimId) {
        return claimMaterialMapper.findByClaimId(claimId);
    }

    @Override
    public void deleteMaterial(Integer id) {
        ClaimMaterial material = claimMaterialMapper.findById(id);
        if (material == null) {
            throw new RuntimeException("材料不存在");
        }

        // 删除文件
        String absolutePath = uploadPath + material.getFilePath();
        File file = new File(absolutePath);
        if (file.exists()) {
            file.delete();
        }

        // 删除数据库记录
        claimMaterialMapper.deleteById(id);
    }
}