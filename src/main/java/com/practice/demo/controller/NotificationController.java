//package com.practice.demo.controller;
//
//import com.practice.demo.dto.NotificationRequest;
//import com.practice.demo.dto.NotificationResponse;
//import com.practice.demo.service.NotificationService;
//import com.practice.demo.utility.ApiResponse;
//import jakarta.validation.Valid;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/user/api/v1/notifications")
//public class NotificationController {
//
//    private final NotificationService notificationService;
//    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
//
//    public NotificationController(NotificationService notificationService) {
//        this.notificationService = notificationService;
//    }
//
//    @PostMapping("/send")
//    public ResponseEntity<ApiResponse<NotificationResponse>> sendNotification(
//            @Valid @RequestBody NotificationRequest request,
//            @AuthenticationPrincipal UserDetails userDetails) {
//
//        logger.info("Notification request received for user: {}", userDetails.getUsername());
//
//        try {
//            String messageId = notificationService.sendNotification(
//                    request.getTitle(),
//                    request.getBody(),
//                    request.getToken()
//            );
//
//            boolean success = !messageId.startsWith("Error");
//
//            NotificationResponse response = new NotificationResponse(
//                    messageId,
//                    success ? "SUCCESS" : "FAILED"
//            );
//
//            if (success) {
//                return ResponseEntity.ok(new ApiResponse<>("Notification sent successfully", true, response));
//            } else {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body(new ApiResponse<>("Failed to send notification", false, response));
//            }
//
//        } catch (Exception e) {
//            logger.error("Failed to send notification: {}", e.getMessage(), e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(new ApiResponse<>("Failed to send notification: " + e.getMessage(), false, null));
//        }
//    }
//
//
//
//}
