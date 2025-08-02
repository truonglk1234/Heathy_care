package com.group1.project.swp_project.service;

import com.group1.project.swp_project.entity.Message;
import com.group1.project.swp_project.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    public Message save(Message message) {
        return messageRepository.save(message);
    }

    public List<Message> getNewMessages(Long bookingId, Long lastId) {
        return messageRepository.findByBookingIdAndIdGreaterThanOrderByCreatedAtAsc(bookingId, lastId);
    }
}
