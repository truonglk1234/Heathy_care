package com.group1.project.swp_project.repository;

import com.group1.project.swp_project.entity.ConsultationBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ConsultationBookingRepository extends JpaRepository<ConsultationBooking, Long> {
    List<ConsultationBooking> findByUser_Id(Long userId);

    List<ConsultationBooking> findByConsultantId(Long consultantId);
    @Query("SELECT b FROM ConsultationBooking b " +
            "WHERE b.consultant.id = :consultantId " +
            "AND b.appointmentDate >= :startOfDay " +
            "AND b.appointmentDate < :endOfDay")
    List<ConsultationBooking> findByConsultantAndDate(
            @Param("consultantId") Long consultantId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay);

    @Query(value = """
    SELECT YEAR(c.appointment_date) AS year, MONTH(c.appointment_date) AS month, COUNT(*) AS total
    FROM consultation_bookings c
    WHERE c.appointment_date IS NOT NULL
    GROUP BY YEAR(c.appointment_date), MONTH(c.appointment_date)
    ORDER BY YEAR(c.appointment_date), MONTH(c.appointment_date)
    """, nativeQuery = true)
    List<Object[]> countMonthlyConsultations();
}
