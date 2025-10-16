package com.mindfire.aws.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindfire.aws.model.UserRegistrationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
@Service
@Slf4j
public class SqsMessageReceiver {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    @Value("${sqs.queue.url}")
    private String queueUrl;

    @Scheduled(fixedDelay = 10000) // Check every 10 seconds
    public void receiveMessages() {
        try {
            ReceiveMessageRequest receiveMessageRequest = ReceiveMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .maxNumberOfMessages(10)
                    .waitTimeSeconds(5)
                    .build();

            ReceiveMessageResponse receiveMessageResponse = sqsClient.receiveMessage(receiveMessageRequest);
            List<Message> messages = receiveMessageResponse.messages();

            for (Message message : messages) {
                processMessage(message);
                deleteMessage(message);
            }
        } catch (Exception e) {
            log.error("Error receiving messages from SQS", e);
        }
    }

    private void processMessage(Message message) {
        try {
            String messageBody = message.body();
            log.info("Raw message received: {}", messageBody);

            UserRegistrationEvent event;
            if (messageBody.contains("\"Type\" : \"Notification\"")) {
                // Message from SNS subscription
                JsonNode jsonNode = objectMapper.readTree(messageBody);
                String snsMessage = jsonNode.get("Message").asText();
                event = objectMapper.readValue(snsMessage, UserRegistrationEvent.class);
            } else {
                // Direct SQS message
                event = objectMapper.readValue(messageBody, UserRegistrationEvent.class);
            }

            log.info("Processed message - User ID: {}, Email: {}, Source: {}, Timestamp: {}",
                    event.getUserId(), event.getEmail(), event.getSource(), event.getRegistrationDate());

        } catch (IOException e) {
            log.error("Error processing message: {}", message.body(), e);
        }
    }

    private void deleteMessage(Message message) {
        try {
            DeleteMessageRequest deleteMessageRequest = DeleteMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .receiptHandle(message.receiptHandle())
                    .build();

            sqsClient.deleteMessage(deleteMessageRequest);
            log.info("Message deleted successfully");
        } catch (Exception e) {
            log.error("Error deleting message from SQS", e);
        }
    }

}
