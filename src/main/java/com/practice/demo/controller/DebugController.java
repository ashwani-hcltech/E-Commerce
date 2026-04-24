package com.practice.demo.controller;

import com.practice.demo.repository.UserRegistrationRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/debug")
public class DebugController {

    private static final Logger logger = LoggerFactory.getLogger(DebugController.class);
    private final UserRegistrationRepo userRegistrationRepo;

    public DebugController(UserRegistrationRepo userRegistrationRepo) {
        this.userRegistrationRepo = userRegistrationRepo;
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

    @GetMapping("/db-count")
    public ResponseEntity<?> dbCount() {
        try {
            long count = userRegistrationRepo.count();
            return ResponseEntity.ok("user_registration_entity count=" + count);
        } catch (Exception e) {
            logger.error("DB connectivity test failed", e);
            return ResponseEntity.status(500).body("DB connectivity test failed: " + e.getMessage());
        }
    }

    @GetMapping("/whoami")
    public ResponseEntity<?> whoami(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.ok("anonymous");
        }
        return ResponseEntity.ok(userDetails.getUsername());
    }
}

