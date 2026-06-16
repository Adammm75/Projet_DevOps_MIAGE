package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.StudentAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface StudentAvailabilityRepository extends JpaRepository<StudentAvailability, Long> {
    List<StudentAvailability> findByStudentIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(Long studentId);
    List<StudentAvailability> findByStudentIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(Long studentId, DayOfWeek dayOfWeek);
    long countByStudentIdAndActiveTrue(Long studentId);
}
