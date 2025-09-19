package com.example.school.service;

import com.example.school.entity.Student;
import com.example.school.kafka.ProducerService;
import com.example.school.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final ProducerService producerService;

    public StudentService(StudentRepository repo,
                          PasswordEncoder passwordEncoder,
                          ProducerService producerService) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.producerService = producerService;
    }

    // CREATE
    public Student saveStudent(Student s) {
        if (s.getPassword() != null && !s.getPassword().isEmpty()) {
            s.setPassword(passwordEncoder.encode(s.getPassword()));
        }
        Student saved = repo.save(s);

        // send Kafka event (non-blocking)
        try {
            producerService.sendMessage("student-topic", "New student added: " + saved.getName() + " | id:" + saved.getId());
        } catch (Exception e) {
            // don't fail the save if Kafka is down; log instead
            System.err.println("Kafka send failed: " + e.getMessage());
        }

        return saved;
    }

    // READ all
    public List<Student> getAllStudents() {
        return repo.findAll();
    }

    // READ one
    public Optional<Student> getStudentById(Long id) {
        return repo.findById(id);
    }

    // UPDATE
    public Student updateStudent(Long id, Student update) {
        Student s = repo.findById(id).orElseThrow(() -> new RuntimeException("Student not found"));
        s.setName(update.getName());
        s.setEmail(update.getEmail());
        if (update.getPassword() != null && !update.getPassword().isEmpty()) {
            s.setPassword(passwordEncoder.encode(update.getPassword()));
        }
        Student updated = repo.save(s);

        try {
            producerService.sendMessage("student-topic", "Student updated: " + updated.getName() + " | id:" + updated.getId());
        } catch (Exception e) {
            System.err.println("Kafka send failed: " + e.getMessage());
        }

        return updated;
    }

    // DELETE
    public void deleteStudent(Long id) {
        repo.deleteById(id);
        try {
            producerService.sendMessage("student-topic", "Student deleted with ID: " + id);
        } catch (Exception e) {
            System.err.println("Kafka send failed: " + e.getMessage());
        }
    }
}
