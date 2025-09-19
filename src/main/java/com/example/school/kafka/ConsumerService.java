package com.example.school.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ConsumerService {

    @KafkaListener(topics = "student-topic", groupId = "school-group")
    public void listenStudent(String message) {
        System.out.println("📥 Received Student message: " + message);
    }

    @KafkaListener(topics = "teacher-topic", groupId = "school-group")
    public void listenTeacher(String message) {
        System.out.println("📥 Received Teacher message: " + message);
    }
}
