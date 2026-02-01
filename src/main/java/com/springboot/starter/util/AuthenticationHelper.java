package com.springboot.starter.util;

import com.springboot.starter.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Helper for extracting user information from authentication context.
 * Centralizes user extraction logic to avoid duplication across controllers.
 */
@Component
public class AuthenticationHelper {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationHelper.class);

    private final UserRepository userRepository;

    public AuthenticationHelper(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Extracts user ID from authentication context.
     *
     * @param authentication the Spring authentication object
     * @return the user ID, or null if not authenticated
     */
    public Long getUserIdFromAuthentication(Authentication authentication) {
        if (authentication == null) {
            logger.warn("No authentication provided");
            return null;
        }

        String username = AuthenticationUtil.getUsername(authentication);
        if (username == null) {
            logger.warn("No username in authentication");
            return null;
        }

        return userRepository.findByUsername(username)
            .map(user -> {
                logger.debug("Retrieved user ID: {} for username: {}", user.getId(), username);
                return user.getId();
            })
            .orElseGet(() -> {
                logger.error("User not found for username: {}", username);
                return null;
            });
    }

    /**
     * Extracts username from authentication context.
     *
     * @param authentication the Spring authentication object
     * @return the username, or null if not authenticated
     */
    public String getUsernameFromAuthentication(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        return AuthenticationUtil.getUsername(authentication);
    }
}
