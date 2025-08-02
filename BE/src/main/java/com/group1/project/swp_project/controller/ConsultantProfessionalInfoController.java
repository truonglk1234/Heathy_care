package com.group1.project.swp_project.controller;

import com.group1.project.swp_project.dto.ConsultantProfessionalInfoDTO;
import com.group1.project.swp_project.entity.ConsultantProfessionalInfo;
import com.group1.project.swp_project.service.ConsultantProfessionalInfoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consultants")
@Tag(name = "Hồ sơ chuyên môn tư vấn viên")
public class ConsultantProfessionalInfoController {

    @Autowired
    private ConsultantProfessionalInfoService infoService;

    @GetMapping("/me/professional-info")
    public ResponseEntity<?> getMyProfessionalInfo(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User userDetails) {
        Long userId = infoService.getUserIdByEmail(userDetails.getUsername());
        return ResponseEntity.ok(infoService.getInfo(userId));
    }

    @PutMapping("/me/professional-info")
    public ResponseEntity<?> updateMyProfessionalInfo(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User userDetails,
            @RequestBody ConsultantProfessionalInfoDTO dto) {
        Long userId = infoService.getUserIdByEmail(userDetails.getUsername());
        return ResponseEntity.ok(infoService.updateInfo(userId, dto));
    }
}