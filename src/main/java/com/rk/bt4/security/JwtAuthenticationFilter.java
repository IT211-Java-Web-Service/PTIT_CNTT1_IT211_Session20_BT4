package com.rk.bt4.security;

import com.rk.bt4.model.Student;
import com.rk.bt4.model.StudentToken;
import com.rk.bt4.repository.StudentRepository;
import com.rk.bt4.repository.StudentTokenRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final StudentRepository studentRepository;
    private final StudentTokenRepository studentTokenRepository;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, StudentRepository studentRepository, StudentTokenRepository studentTokenRepository) {
        this.jwtUtil = jwtUtil;
        this.studentRepository = studentRepository;
        this.studentTokenRepository = studentTokenRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);
        if (!jwtUtil.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtUtil.parseClaims(token);
            String subject = claims.getSubject();
            String refreshToken = claims.get("refreshToken", String.class);

            if (refreshToken != null) {
                Optional<StudentToken> st = studentTokenRepository.findByTokenString(refreshToken);
                if (st.isPresent() && st.get().isRevoked()) {

                    filterChain.doFilter(request, response);
                    return;
                }
            }

            Long studentId = Long.valueOf(subject);
            Student student = studentRepository.findById(studentId).orElse(null);
            if (student != null) {
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(student, null, student.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (Exception ex) {

        }

        filterChain.doFilter(request, response);
    }
}

