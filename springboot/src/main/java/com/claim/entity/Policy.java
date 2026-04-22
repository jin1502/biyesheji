package com.claim.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Policy {
    private Integer id;
    private String policyNo;
    private Integer userId;
    private String policyType;     // 车险/健康险/意外险
    private BigDecimal insuredAmount;
    private BigDecimal premium;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;        // 0有效 1过期 2退保
    private String materialPath;   // 理赔材料路径
    private LocalDateTime createTime;
}