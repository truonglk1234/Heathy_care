package com.group1.project.swp_project.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateConsultantRequestDTO {
    private String email;
    private String password;
    private String phone;
    private String fullName;
    private String address;
    private LocalDate dateOfBirth;
    private Boolean gender;
}
