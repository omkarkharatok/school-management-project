package com.example.school.security;

import com.example.school.entity.Student;
import com.example.school.entity.Teacher;
import com.example.school.repository.StudentRepository;
import com.example.school.repository.TeacherRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final StudentRepository studentRepo;
    private final TeacherRepository teacherRepo;

    public CustomUserDetailsService(StudentRepository studentRepo, TeacherRepository teacherRepo) {
        this.studentRepo = studentRepo;
        this.teacherRepo = teacherRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<Student> s = studentRepo.findByEmail(email);
        if (s.isPresent()) {
            Student st = s.get();
            return new User(st.getEmail(), st.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_STUDENT")));
        }

        Optional<Teacher> t = teacherRepo.findByEmail(email);
        if (t.isPresent()) {
            Teacher tt = t.get();
            return new User(tt.getEmail(), tt.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_TEACHER")));
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}
