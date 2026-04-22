package com.claim.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ClaimSubmitDTO {
    private String policyType;
    private LocalDate claimDate;
    private BigDecimal claimAmount;
    private String bankCard;        // 明文，后端加密
    private String diagnosis;       // 明文，后端加密
    private String materialPath;    // 理赔材料路径
}