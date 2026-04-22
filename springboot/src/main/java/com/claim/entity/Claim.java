package com.claim.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Claim {
    private Integer id;
    private String claimNo;
    private Integer userId;
    private Integer policyId;
    private String idCardEncrypted;      // 身份证号（DES密文）
    private String phoneEncrypted;        // 手机号（DES密文）
    private String diagnosisEncrypted;   // 诊断信息（DES密文）
    private String bankCardEncrypted;    // 银行卡号（DES密文）
    private BigDecimal claimAmount;
    private LocalDate claimDate;
    private LocalDateTime submitTime;
    private Integer status;               // 0待审核 1通过 2驳回
    private Integer auditorId;
    private LocalDateTime auditTime;
    private String auditComment;
    private Integer keyId;                // 关联密钥表ID
}