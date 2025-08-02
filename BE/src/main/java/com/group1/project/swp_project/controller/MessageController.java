package com.group1.project.swp_project.controller;

import com.group1.project.swp_project.entity.Message;
import com.group1.project.swp_project.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;


    @PostMapping
    public Message sendMessage(@RequestBody Message message) {
        return messageService.save(message);
    }


    @GetMapping
    public List<Message> getMessages(
            @RequestParam Long bookingId,
            @RequestParam(defaultValue = "0") Long lastId
    ) throws InterruptedException {
        int retry = 0;
        List<Message> messages;


        do {
            messages = messageService.getNewMessages(bookingId, lastId);
            if (!messages.isEmpty()) break;

            Thread.sleep(2000);
            retry++;
        } while (messages.isEmpty() && retry < 15);

        return messages;
    }
}
