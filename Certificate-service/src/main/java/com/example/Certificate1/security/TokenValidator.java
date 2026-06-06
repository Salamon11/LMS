package com.example.Certificate1.security;


import com.example.Certificate1.client.AuthClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Set;

@Component
public class TokenValidator {

    @Autowired
    private AuthClient authClient;

    /**
     * Validates the token and returns claims if valid.
     * Throws 401 if token is missing or invalid.
     */
    public Map<String, String> validate(String tokenHeader) {
        if (tokenHeader == null || !tokenHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
        }

        try {
            ResponseEntity<Map<String, String>> response = authClient.validateToken(tokenHeader);

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, String> body = response.getBody();
                System.out.println("✅ Token validated. Response: " + body);
                return body;
            } else {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Token validation failed with status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Error during token validation: " + e.getMessage(), e);
        }
    }

    /**
     * Validates token and checks if role is allowed.
     * Throws 403 if role is not permitted.
     */
    public void validateWithRoles(String tokenHeader, Set<String> allowedRoles) {
        Map<String, String> claims = validate(tokenHeader);

        if (claims == null || !claims.containsKey("role")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Role not found in token claims");
        }

        String role = claims.get("role");
        System.out.println("🔍 Role from token: " + role);
        System.out.println("✅ Allowed roles: " + allowedRoles);

        boolean isAllowed = allowedRoles.contains(role) || allowedRoles.contains("ROLE_" + role);
        if (!isAllowed) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied for role: " + role);
        }
    }
}
