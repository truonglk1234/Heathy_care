package com.group1.project.swp_project.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ConsultationBookingRequestDTO {
    private int serviceId;
    private Long consultantId;
    private LocalDateTime appointmentDate;
    private String name;
    private String phone;
    private String email;
    private String note;
}