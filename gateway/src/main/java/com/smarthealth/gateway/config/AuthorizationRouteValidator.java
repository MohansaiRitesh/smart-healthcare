package com.smarthealth.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import lombok.Data;
import java.util.List;
import java.util.Set;

@Component
// Binds the YAML properties from Step 1 into this class
@ConfigurationProperties(prefix = "authorization-rules")
@Data
public class AuthorizationRouteValidator {

    // This will hold the list of rules from the YAML
    private List<AuthRule> rules;

    // A utility to match path patterns like /patients/{id}
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * Checks if a user's role is authorized to access a given request path/method.
     * @param request The incoming HTTP request
     * @param userRole The role extracted from the user's JWT
     * @return true if authorized, false otherwise
     */
    public boolean isAuthorized(ServerHttpRequest request, String userRole) {
        String requestPath = request.getURI().getPath();
        HttpMethod requestMethod = request.getMethod();

        for (AuthRule rule : rules) {
            // Check if the request's path matches the rule's path pattern
            if (pathMatcher.match(rule.getPath(), requestPath)) {

                // Check if the request's method matches the rule's method
                if (rule.getMethod().equals(requestMethod.name()) || "ANY".equals(rule.getMethod())) {

                    // This endpoint is protected.
                    // Check if the user's role is in the allowed list.
                    if (userRole == null || !rule.getRoles().contains(userRole)) {
                        return false; // Role is not authorized
                    } else {
                        return true; // Role is authorized
                    }
                }
            }
        }

        // If no rule matched the path, it's a "public" (authenticated) endpoint.
        // Default to permit.
        return true;
    }

    // This nested static class maps to the YAML structure
    @Data
    public static class AuthRule {
        private String path;
        private String method;
        private Set<String> roles;
    }
}