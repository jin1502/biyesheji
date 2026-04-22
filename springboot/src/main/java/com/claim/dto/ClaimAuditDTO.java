package com.claim.dto;

import lombok.Data;

@Data
public class ClaimAuditDTO {
    private Integer claimId;
    private Integer status;    // 1通过 2驳回
    private String comment;
}