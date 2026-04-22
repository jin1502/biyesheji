package com.claim.controller;

import com.claim.dto.ClaimAuditDTO;
import com.claim.dto.ClaimSubmitDTO;
import com.claim.entity.ClaimMaterial;

import com.claim.service.ClaimService;
import com.claim.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/claim")
public class ClaimController {

    @Autowired
    private ClaimService claimService;

    @GetMapping("/list")
    public Result<Map<String, Object>> getList(
            @RequestParam(required = false) String claimNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {

        Integer userId = (Integer) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");

        Map<String, Object> result = claimService.getList(userId, role, claimNo, status, pageNum, pageSize);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<com.claim.dto.ClaimVO> getDetail(@PathVariable Integer id, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Integer role = (Integer) request.getAttribute("role");

            com.claim.dto.ClaimVO vo = claimService.getDetail(id, userId, role);
            return Result.success(vo);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/submit")
    public Result<Map<String, Integer>> submit(@RequestBody ClaimSubmitDTO dto, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Integer claimId = claimService.submitClaim(dto, userId);
            Map<String, Integer> result = new HashMap<>();
            result.put("id", claimId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody ClaimAuditDTO dto, HttpServletRequest request) {
        Integer auditorId = (Integer) request.getAttribute("userId");
        claimService.auditClaim(dto, auditorId);
        return Result.success();
    }

    @PostMapping("/material/upload")
    public Result<Map<String, String>> uploadMaterial(
            @RequestParam Integer claimId,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {

        Integer userId = (Integer) request.getAttribute("userId");
        String filePath = claimService.uploadMaterial(claimId, file, userId);
        return Result.success(Map.of("path", filePath));
    }

    @GetMapping("/material/list/{claimId}")
    public Result<List<ClaimMaterial>> getMaterials(@PathVariable Integer claimId) {
        List<ClaimMaterial> materials = claimService.getMaterials(claimId);
        return Result.success(materials);
    }

    @DeleteMapping("/material/{id}")
    public Result<Void> deleteMaterial(@PathVariable Integer id) {
        claimService.deleteMaterial(id);
        return Result.success();
    }

}