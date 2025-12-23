package com.foodordering.user.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String userId;
    private String username;
    private String email;
    private String token;
}
