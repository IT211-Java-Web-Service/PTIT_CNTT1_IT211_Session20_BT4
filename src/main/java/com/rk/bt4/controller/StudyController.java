package com.rk.bt4.controller;

import com.rk.bt4.client.CertificateClient;
import com.rk.bt4.exception.CourseNotCompletedException;
import com.rk.bt4.model.Enrollment;
import com.rk.bt4.model.Student;
import com.rk.bt4.repository.CourseRepository;
import com.rk.bt4.repository.EnrollmentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/elearning/study")
public class StudyController {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final CertificateClient certificateClient;

    public StudyController(EnrollmentRepository enrollmentRepository, CourseRepository courseRepository, CertificateClient certificateClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.certificateClient = certificateClient;
    }

    @GetMapping("/my-progress")
    public ResponseEntity<?> myProgress() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth.getPrincipal() instanceof Student)) return ResponseEntity.status(401).build();
        Student student = (Student) auth.getPrincipal();

        List<Enrollment> enrollments = enrollmentRepository.findByStudent(student);

        // Completed courses (100%) - Stream API
        List<String> completedCourseTitles = enrollments.stream()
                .filter(e -> e.getCourse() != null && e.getLessonsCompleted() >= e.getCourse().getTotalLessons())
                .map(e -> e.getCourse().getTitle())
                .collect(Collectors.toList());

        int totalLessonsCompleted = enrollments.stream()
                .mapToInt(Enrollment::getLessonsCompleted)
                .sum();

        return ResponseEntity.ok(Map.of(
                "totalLessonsCompleted", totalLessonsCompleted,
                "completedCourseTitles", completedCourseTitles
        ));
    }

    @PostMapping("/{courseId}/claim-certificate")
    public ResponseEntity<?> claimCertificate(@PathVariable Long courseId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth.getPrincipal() instanceof Student)) return ResponseEntity.status(401).build();
        Student student = (Student) auth.getPrincipal();

        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), courseId)
                .orElseThrow(() -> new CourseNotCompletedException("Enrollment not found or not completed"));

        if (enrollment.getCourse() == null || enrollment.getLessonsCompleted() < enrollment.getCourse().getTotalLessons()) {
            throw new CourseNotCompletedException("Course not completed");
        }

        Map<String, Object> payload = Map.of(
                "student_name", student.getFullName(),
                "course_title", enrollment.getCourse().getTitle()
        );

        Map<String, Object> resp = certificateClient.claimCertificate(payload);
        return ResponseEntity.ok(Map.of("message", "Certificate claimed", "certificate", resp));
    }
}

