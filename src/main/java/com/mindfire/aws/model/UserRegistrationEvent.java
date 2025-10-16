package com.mindfire.aws.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserRegistrationEvent {
    private String userId;
    private String email;
    private String username;
    private LocalDateTime registrationDate;
    private String source;

}
