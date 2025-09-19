package com.example.school.service;

import com.example.school.entity.Teacher;
import com.example.school.kafka.ProducerService;
import com.example.school.repository.TeacherRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TeacherService {

    private final TeacherRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final ProducerService producerService;

    public TeacherService(TeacherRepository repo,
                          PasswordEncoder passwordEncoder,
                          ProducerService producerService) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.producerService = producerService;
    }

    // CREATE
    public Teacher saveTeacher(Teacher t) {
        if (t.getPassword() != null && !t.getPassword().isEmpty()) {
            t.setPassword(passwordEncoder.encode(t.getPassword()));
        }
        Teacher saved = repo.save(t);

        try {
            producerService.sendMessage("teacher-topic", "New teacher added: " + saved.getName() + " | id:" + saved.getId());
        } catch (Exception e) {
            System.err.println("Kafka send failed: " + e.getMessage());
        }

        return saved;
    }

    // READ all
    public List<Teacher> getAllTeachers() {
        return repo.findAll();
    }

    // READ one
    public Optional<Teacher> getTeacherById(Long id) {
        return repo.findById(id);
    }

    // UPDATE
    public Teacher updateTeacher(Long id, Teacher update) {
        Teacher t = repo.findById(id).orElseThrow(() -> new RuntimeException("Teacher not found"));
        t.setName(update.getName());
        t.setEmail(update.getEmail());
        if (update.getPassword() != null && !update.getPassword().isEmpty()) {
            t.setPassword(passwordEncoder.encode(update.getPassword()));
        }
        Teacher updated = repo.save(t);

        try {
            producerService.sendMessage("teacher-topic", "Teacher updated: " + updated.getName() + " | id:" + updated.getId());
        } catch (Exception e) {
            System.err.println("Kafka send failed: " + e.getMessage());
        }

        return updated;
    }

    // DELETE
    public void deleteTeacher(Long id) {
        repo.deleteById(id);
        try {
            producerService.sendMessage("teacher-topic", "Teacher deleted with ID: " + id);
        } catch (Exception e) {
            System.err.println("Kafka send failed: " + e.getMessage());
        }
    }
}
