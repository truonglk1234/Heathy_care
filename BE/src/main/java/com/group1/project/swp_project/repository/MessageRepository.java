package com.group1.project.swp_project.repository;

import com.group1.project.swp_project.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByBookingIdAndIdGreaterThanOrderByCreatedAtAsc(Long bookingId, Long lastId);
}
