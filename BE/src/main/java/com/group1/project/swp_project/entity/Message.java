package com.group1.project.swp_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Data
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bookingId;


    @Column(columnDefinition = "nvarchar(255)")
    private String sender;


    @Column(columnDefinition = "nvarchar(max)")
    private String content;

    private LocalDateTime createdAt = LocalDateTime.now();
}
