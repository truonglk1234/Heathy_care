package com.group1.project.swp_project.dto;

import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationBookingResponseDTO {
    private Long id;
    private String serviceName;
    private Long price;
    private String consultantName;
    private LocalDateTime appointmentDate;
    private String status;
    private String note;
}
