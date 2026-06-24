package com.rk.bt4.model;

import jakarta.persistence.*;

@Entity
@Table(name = "student_tokens")
public class StudentToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_string", nullable = false, unique = true, length = 512)
    private String tokenString;

    @Column(name = "is_revoked")
    private boolean isRevoked = false;

    @Column(name = "is_expired")
    private boolean isExpired = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    public StudentToken() {}

    public StudentToken(String tokenString, Student student) {
        this.tokenString = tokenString;
        this.student = student;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTokenString() { return tokenString; }
    public void setTokenString(String tokenString) { this.tokenString = tokenString; }

    public boolean isRevoked() { return isRevoked; }
    public void setRevoked(boolean revoked) { isRevoked = revoked; }

    public boolean isExpired() { return isExpired; }
    public void setExpired(boolean expired) { isExpired = expired; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
}

