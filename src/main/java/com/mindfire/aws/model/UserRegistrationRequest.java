package com.mindfire.aws.model;

import lombok.Data;

@Data
public class UserRegistrationRequest {
    private String userId;
    private String email;
    private String username;
}
