package com.group1.project.swp_project.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "booking_id", referencedColumnName = "id", nullable = false)
    private ConsultationBooking consultationBooking;

    @Column(nullable = false)
    private Long amount;

    @Column(name = "payment_method", columnDefinition = "NVARCHAR(50)")
    private String paymentMethod;

    @Column(name = "payment_status", columnDefinition = "NVARCHAR(50)")
    private String paymentStatus;

    @Column(name = "txn_ref", nullable = false)
    private String txnRef;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "pay_date")
    private LocalDateTime payDate;

    @Column(name = "bank_code", columnDefinition = "NVARCHAR(50)")
    private String bankCode;

    @Column(name = "bank_tran_no")
    private String bankTranNo;

    @Column(name = "vnp_transaction_no")
    private String vnpTransactionNo;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;
}