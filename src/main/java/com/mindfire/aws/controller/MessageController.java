package com.mindfire.aws.controller;

import com.mindfire.aws.model.UserRegistrationEvent;
import com.mindfire.aws.model.UserRegistrationRequest;
import com.mindfire.aws.service.SnsMessagePublisher;
import com.mindfire.aws.service.SqsMessagePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/messages")
public class MessageController {

    private final SnsMessagePublisher snsMessagePublisher;
    private final SqsMessagePublisher sqsMessagePublisher;

    @PostMapping("/publish/sns")
    public ResponseEntity<Map<String, String>> publishToSns(@RequestBody UserRegistrationRequest request) {
        UserRegistrationEvent event = createEvent(request, "SNS");
        String messageId = snsMessagePublisher.publishToSns(event);

        return ResponseEntity.ok(createResponse("Message published to SNS successfully", messageId));
    }

    @PostMapping("/publish/sqs")
    public ResponseEntity<Map<String, String>> publishToSqs(@RequestBody UserRegistrationRequest request) {
        UserRegistrationEvent event = createEvent(request, "SQS");
        String messageId = sqsMessagePublisher.publishToSqs(event);

        return ResponseEntity.ok(createResponse("Message published to SQS successfully", messageId));
    }

    private UserRegistrationEvent createEvent(UserRegistrationRequest request, String source) {
        return new UserRegistrationEvent(
                request.getUserId(),
                request.getEmail(),
                request.getUsername(),
                LocalDateTime.now(),
                source
        );
    }

    private Map<String, String> createResponse(String message, String messageId) {
        Map<String, String> response = new HashMap<>();
        response.put("message", message);
        response.put("messageId", messageId);
        return response;
    }
}
