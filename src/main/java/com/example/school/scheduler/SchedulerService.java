package com.example.school.scheduler;

import com.example.school.kafka.ProducerService;
import com.example.school.repository.StudentRepository;
import com.example.school.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class SchedulerService {

    private final StudentRepository studentRepo;
    private final TeacherRepository teacherRepo;
    private final ProducerService producerService;

    // whether scheduling is enabled
    @Value("${app.scheduling.enabled:true}")
    private boolean schedulingEnabled;

    // test interval (ms) for fast verification
    @Value("${app.scheduling.test-interval-ms:60000}")
    private long testIntervalMs;

    // cron expression for daily job
    @Value("${app.scheduling.daily-cron:0 0 0 * * *}")
    private String dailyCron;

    public SchedulerService(StudentRepository studentRepo,
                            TeacherRepository teacherRepo,
                            ProducerService producerService) {
        this.studentRepo = studentRepo;
        this.teacherRepo = teacherRepo;
        this.producerService = producerService;
    }

    /**
     * Quick test job — runs at a fixed delay (testIntervalMs) after previous completion.
     * Useful for immediate verification while developing.
     */
    @Scheduled(fixedDelayString = "${app.scheduling.test-interval-ms:30000}")
    public void testSchedulerTask() {
        if (!schedulingEnabled) return;

        long studentCount = studentRepo.count();
        long teacherCount = teacherRepo.count();
        String msg = String.format("[SCHEDULER][TEST] time=%s students=%d teachers=%d",
                Instant.now().toString(), studentCount, teacherCount);
        System.out.println(msg);

        // optional: publish to Kafka for processing/monitoring
        try {
            producerService.sendMessage("system-topic", msg);
        } catch (Exception ex) {
            System.err.println("[SCHEDULER] failed to send Kafka message: " + ex.getMessage());
        }
    }

    /**
     * Daily summary job — runs once a day at cron time (default midnight).
     * Uses cron expression from application.properties.
     */
    @Scheduled(cron = "${app.scheduling.daily-cron:0 0 0 * * *}")
    public void dailySummaryTask() {
        if (!schedulingEnabled) return;

        long studentCount = studentRepo.count();
        long teacherCount = teacherRepo.count();
        Map<String, Object> payload = new HashMap<>();
        payload.put("time", Instant.now().toString());
        payload.put("studentCount", studentCount);
        payload.put("teacherCount", teacherCount);

        String message = String.format("[SCHEDULER][DAILY] time=%s students=%d teachers=%d",
                payload.get("time"), studentCount, teacherCount);

        System.out.println(message);

        // optional: send to Kafka for downstream processing
        try {
            producerService.sendMessage("system-topic", message);
        } catch (Exception ex) {
            System.err.println("[SCHEDULER] failed to send daily Kafka message: " + ex.getMessage());
        }

        // you can later expand: save to DB, email report, create audit records, etc.
    }
}
