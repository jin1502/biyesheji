package com.claim.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClaimMaterial {
    private Integer id;
    private Integer claimId;
    private String fileName;
    private String filePath;
    private String fileType;
    private Long fileSize;
    private Integer uploadUserId;
    private LocalDateTime uploadTime;
}
