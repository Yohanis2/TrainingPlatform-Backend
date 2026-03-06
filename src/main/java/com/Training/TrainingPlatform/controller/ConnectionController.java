package com.Training.TrainingPlatform.controller;

import com.Training.TrainingPlatform.dto.ConnectionRequestCreateDto;
import com.Training.TrainingPlatform.dto.ConnectionRespondRequest;
import com.Training.TrainingPlatform.dto.ConnectionResponse;
import com.Training.TrainingPlatform.service.ConnectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/connections")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;

    @PostMapping("/request")
    public ResponseEntity<ConnectionResponse> sendRequest(@Valid @RequestBody ConnectionRequestCreateDto request,
                                                          Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(connectionService.sendRequest(authentication.getName(), request));
    }

    @PostMapping("/{requestId}/respond")
    public ResponseEntity<ConnectionResponse> respond(@PathVariable Long requestId,
                                                      @Valid @RequestBody ConnectionRespondRequest request,
                                                      Authentication authentication) {
        return ResponseEntity.ok(connectionService.respondToRequest(requestId, request.getAccept(), authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<ConnectionResponse>> myConnections(Authentication authentication) {
        return ResponseEntity.ok(connectionService.myConnections(authentication.getName()));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ConnectionResponse>> myPending(Authentication authentication) {
        return ResponseEntity.ok(connectionService.myPendingRequests(authentication.getName()));
    }
}
