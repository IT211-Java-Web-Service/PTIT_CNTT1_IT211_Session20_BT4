package com.rk.bt4.repository;

import com.rk.bt4.model.Enrollment;
import com.rk.bt4.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudent(Student student);
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
}

