package com.claim.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ClaimVO {
    private Integer id;
    private String claimNo;
    private Integer userId;
    private String userName;
    private String policyNo;
    private String policyType;
    private String idCard;           // 解密后
    private String diagnosis;        // 解密后
    private String bankCard;         // 解密后
    private BigDecimal claimAmount;
    private LocalDate claimDate;
    private LocalDateTime submitTime;
    private Integer status;
    private String auditorName;
    private LocalDateTime auditTime;
    private String auditComment;
}