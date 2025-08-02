package com.group1.project.swp_project.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter
@Setter
@Builder
public class ConsultationBookingDetailRes {
    private Long id;
    private String serviceName;
    private Long price;
    private String consultantName;
    private LocalDateTime appointmentDate;
    private String status;
    private String note;
}
