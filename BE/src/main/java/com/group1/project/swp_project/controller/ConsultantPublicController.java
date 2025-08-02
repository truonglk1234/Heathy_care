package com.group1.project.swp_project.controller;

import com.group1.project.swp_project.dto.ConsultantDetailDTO;
import com.group1.project.swp_project.service.ManagerConsultantService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Tư vấn viên công khai", description = "Các API công khai liên quan đến tư vấn viên")
@RestController
@RequestMapping("/api/public/consultants-view")
public class ConsultantPublicController {

    @Autowired
    private ManagerConsultantService managerConsultantService;

    @GetMapping
    public ResponseEntity<List<ConsultantDetailDTO>> getAllConsultants() {
        List<ConsultantDetailDTO> consultants = managerConsultantService.getAllConsultants();
        return ResponseEntity.ok(consultants);
    }


    @GetMapping("/{id}")
    public ResponseEntity<ConsultantDetailDTO> getConsultantById(@PathVariable Long id) {
        ConsultantDetailDTO consultant = managerConsultantService.getConsultantById(id);
        return ResponseEntity.ok(consultant);
    }
}