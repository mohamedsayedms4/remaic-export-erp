package com.erp.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String username;
    private String email;
    private java.util.List<java.util.Map<String, String>> globalRoles;
    private java.util.List<java.util.Map<String, String>> roles;
}
