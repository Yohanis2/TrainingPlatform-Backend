package com.Training.TrainingPlatform.controller;

import com.Training.TrainingPlatform.dto.MessageRequest;
import com.Training.TrainingPlatform.dto.MessageResponse;
import com.Training.TrainingPlatform.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(@Valid @RequestBody MessageRequest request,
                                                       Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.sendMessage(authentication.getName(), request));
    }

    @GetMapping("/with")
    public ResponseEntity<List<MessageResponse>> getConversation(@RequestParam("userEmail") String userEmail,
                                                                 Authentication authentication) {
        return ResponseEntity.ok(messageService.getConversation(authentication.getName(), userEmail));
    }
}
