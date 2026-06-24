package com.rk.bt4.repository;

import com.rk.bt4.model.StudentToken;
import com.rk.bt4.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    Optional<StudentToken> findByTokenString(String tokenString);
    List<StudentToken> findByStudent(Student student);
}

