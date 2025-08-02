package com.group1.project.swp_project.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationBookingDTO {
    private Long id;
    private String serviceName;
    private Long price;
    private String consultantName;
    private LocalDateTime appointmentDate;
    private String status;
}
