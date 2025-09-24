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


    @Value("${app.scheduling.enabled:true}")
    private boolean schedulingEnabled;

    @Value("${app.scheduling.test-interval-ms:60000}")
    private long testIntervalMs;


    @Value("${app.scheduling.daily-cron:0 0 0 * * *}")
    private String dailyCron;

    public SchedulerService(StudentRepository studentRepo,
                            TeacherRepository teacherRepo,
                            ProducerService producerService) {
        this.studentRepo = studentRepo;
        this.teacherRepo = teacherRepo;
        this.producerService = producerService;
    }


    @Scheduled(fixedDelayString = "${app.scheduling.test-interval-ms:30000}")
    public void testSchedulerTask() {
        if (!schedulingEnabled) return;

        long studentCount = studentRepo.count();
        long teacherCount = teacherRepo.count();
        String msg = String.format("[SCHEDULER][TEST] time=%s students=%d teachers=%d",
                Instant.now().toString(), studentCount, teacherCount);
        System.out.println(msg);


        try {
            producerService.sendMessage("system-topic", msg);
        } catch (Exception ex) {
            System.err.println("[SCHEDULER] failed to send Kafka message: " + ex.getMessage());
        }
    }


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

        try {
            producerService.sendMessage("system-topic", message);
        } catch (Exception ex) {
            System.err.println("[SCHEDULER] failed to send daily Kafka message: " + ex.getMessage());
        }

    }
}
