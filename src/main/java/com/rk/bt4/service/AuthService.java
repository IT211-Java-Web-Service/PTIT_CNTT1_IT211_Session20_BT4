package com.rk.bt4.service;

import com.rk.bt4.dto.AuthResponse;
import com.rk.bt4.model.Student;
import com.rk.bt4.model.StudentToken;
import com.rk.bt4.repository.StudentRepository;
import com.rk.bt4.repository.StudentTokenRepository;
import com.rk.bt4.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final StudentRepository studentRepository;
    private final StudentTokenRepository studentTokenRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager, StudentRepository studentRepository, StudentTokenRepository studentTokenRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.studentRepository = studentRepository;
        this.studentTokenRepository = studentTokenRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse login(String email, String password) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        Student student = (Student) auth.getPrincipal();

        String refreshToken = jwtUtil.generateRefreshToken(student);
        StudentToken tokenEntity = new StudentToken(refreshToken, student);
        tokenEntity.setRevoked(false);
        tokenEntity.setExpired(false);
        studentTokenRepository.save(tokenEntity);

        String accessToken = jwtUtil.generateAccessToken(student, refreshToken);
        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refreshAccessToken(String refreshToken) {
        if (!jwtUtil.isTokenValid(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }
        StudentToken st = studentTokenRepository.findByTokenString(refreshToken).orElseThrow(() -> new RuntimeException("Refresh token not found"));
        if (st.isRevoked() || st.isExpired()) throw new RuntimeException("Refresh token is revoked or expired");

        Claims claims = jwtUtil.parseClaims(refreshToken);
        Long studentId = Long.valueOf(claims.getSubject());
        Student student = studentRepository.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));

        String newAccess = jwtUtil.generateAccessToken(student, refreshToken);
        return new AuthResponse(newAccess, refreshToken);
    }

    @Transactional
    public void logout(Student student) {
        List<StudentToken> tokens = studentTokenRepository.findByStudent(student);
        // Use Stream API to revoke all active tokens
        List<StudentToken> revoked = tokens.stream()
                .filter(t -> !t.isRevoked())
                .peek(t -> t.setRevoked(true))
                .collect(Collectors.toList());

        studentTokenRepository.saveAll(revoked);
    }
}

