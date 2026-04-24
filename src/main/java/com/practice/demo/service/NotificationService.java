//package com.practice.demo.service;
//
//import com.google.firebase.messaging.FirebaseMessaging;
//import com.google.firebase.messaging.Message;
//import com.google.firebase.messaging.Notification;
//import org.springframework.stereotype.Service;
//
//@Service
//public class NotificationService {
//
//    public String sendNotification(String title, String body, String token) {
//        try {
//            Message message = Message.builder()
//                    .setToken(token)
//                    .setNotification(Notification.builder()
//                            .setTitle(title)
//                            .setBody(body)
//                            .build())
//                    .build();
//
//            String response = FirebaseMessaging.getInstance().send(message);
//            return response; // message ID
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "Error sending notification";
//        }
//    }
//}
//
