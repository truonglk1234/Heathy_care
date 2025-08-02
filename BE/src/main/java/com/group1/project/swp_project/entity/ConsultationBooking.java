package com.group1.project.swp_project.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "consultation_bookings")
public class ConsultationBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Khách hàng đặt tư vấn (User)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private Users user;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    @JsonIgnore
    private ServicePrice service;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultant_id")
    @JsonIgnore
    private Users consultant;

    @Column(name = "appointment_date", nullable = false)
    private LocalDateTime appointmentDate;

    @Column(name = "name", columnDefinition = "NVARCHAR(200)")
    private String name;

    @Column(name = "phone", columnDefinition = "NVARCHAR(11)")
    private String phone;

    @Column(name = "email", columnDefinition = "NVARCHAR(200)")
    private String email;

    @Column(name = "note", columnDefinition = "NVARCHAR(MAX)")
    private String note;


    @OneToOne(mappedBy = "consultationBooking", cascade = CascadeType.ALL)
    private ConsultationPayment consultationPayment;

    @Column(name = "status", columnDefinition = "NVARCHAR(MAX)")
    private String status;
}
