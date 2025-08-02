package com.group1.project.swp_project.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "consultant_professional_info")
public class ConsultantProfessionalInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Column(name = "specialty", columnDefinition = "NVARCHAR(200)")
    private String specialty;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "description", columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @Column(name = "education", columnDefinition = "NVARCHAR(200)")
    private String education;

    @Column(name = "certification", columnDefinition = "NVARCHAR(200)")
    private String certification;


}
