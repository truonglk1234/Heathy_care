package com.group1.project.swp_project.controller;

import com.group1.project.swp_project.dto.UserSummary;
import com.group1.project.swp_project.service.UserManagementService;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "2. Management (Admin)", description = "APIs for Admin to manage user accounts")
@RestController
@RequestMapping("/api/auth/admin")
@PreAuthorize("hasAuthority('Admin')")

public class AdminController {
    @Autowired
    private UserManagementService userManagementService;


    @GetMapping("/managers")
    public ResponseEntity<List<UserSummary>> getManagers() {
        return ResponseEntity.ok(userManagementService.getUsersByRole("Manager"));
    }


}
