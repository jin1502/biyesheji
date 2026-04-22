package com.claim.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EncryptionKey {
    private Integer id;
    private String keyValue;      // DES密钥（Base64）
    private String ivValue;       // 初始向量（Base64）
    private Integer claimId;
    private LocalDateTime createTime;
}