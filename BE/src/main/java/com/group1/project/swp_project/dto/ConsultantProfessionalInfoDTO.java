package com.group1.project.swp_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultantProfessionalInfoDTO {
    private String specialty;
    private Integer experienceYears;
    private String description;
    private String education;
    private String certification;
}
