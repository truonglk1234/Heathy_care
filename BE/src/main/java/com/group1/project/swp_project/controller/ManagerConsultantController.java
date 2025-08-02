package com.group1.project.swp_project.controller;

import com.group1.project.swp_project.dto.ConsultantDetailDTO;
import com.group1.project.swp_project.dto.CreateConsultantRequestDTO;
import com.group1.project.swp_project.entity.Users;
import com.group1.project.swp_project.service.ManagerConsultantService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Tag(name = "Quản li tư vấn viên", description = "Quản lý thông tin tư vấn viên")
@RestController
@RequestMapping("/api/manager/consultants")
public class ManagerConsultantController {

    @Autowired
    private ManagerConsultantService managerConsultantService;

    @GetMapping
    public ResponseEntity<List<ConsultantDetailDTO>> getAllConsultants() {
        return ResponseEntity.ok(managerConsultantService.getAllConsultants());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConsultantDetailDTO> getConsultantDetail(@PathVariable Long id) {
        return ResponseEntity.ok(managerConsultantService.getConsultantById(id));
    }
    @PostMapping
    public ResponseEntity<Users> createConsultant(@RequestBody CreateConsultantRequestDTO req) {
        Users user = managerConsultantService.createConsultant(req);
        return ResponseEntity.ok(user);
    }
}