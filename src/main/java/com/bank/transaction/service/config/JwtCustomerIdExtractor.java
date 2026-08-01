package com.bank.transaction.service.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class JwtCustomerIdExtractor {

    // CHANGE THIS if your token uses a different claim than "customerId".
    // Common Keycloak alternatives:
    // - "sub"
    // - "preferred_username"
    // - realm role mappings etc.
    private final String claimName = "email";

    public String getEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new RuntimeException("Missing JWT principal");
        }

        String emailId = jwt.getClaimAsString(claimName);
        if (emailId == null || emailId.isBlank()) {
            // Fallback: use sub
            String sub = jwt.getSubject();
            if (sub == null || sub.isBlank()) {
                throw new RuntimeException("Email claim missing in JWT");
            }
            return sub;
        }
        return emailId;
    }
}
