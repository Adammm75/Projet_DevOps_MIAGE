package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.StudentAvailability;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.repositories.StudentAvailabilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentAvailabilityService {

    private final StudentAvailabilityRepository studentAvailabilityRepository;

    public List<StudentAvailability> findActive(User student) {
        return studentAvailabilityRepository.findByStudentIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(student.getId());
    }

    @Transactional
    public StudentAvailability addAvailability(User student,
                                               DayOfWeek dayOfWeek,
                                               LocalTime startTime,
                                               LocalTime endTime,
                                               CollaborationPlaceMode placeMode) {
        if (dayOfWeek == null) {
            throw new IllegalArgumentException("Le jour est obligatoire.");
        }
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Le créneau horaire est invalide.");
        }
        StudentAvailability availability = new StudentAvailability();
        availability.setStudent(student);
        availability.setDayOfWeek(dayOfWeek);
        availability.setStartTime(startTime);
        availability.setEndTime(endTime);
        availability.setPlaceMode(placeMode == null ? CollaborationPlaceMode.BOTH : placeMode);
        availability.setActive(true);
        return studentAvailabilityRepository.save(availability);
    }

    @Transactional
    public void deleteAvailability(User student, Long availabilityId) {
        StudentAvailability availability = studentAvailabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new IllegalArgumentException("Disponibilité introuvable."));
        if (!availability.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException("Cette disponibilité ne t'appartient pas.");
        }
        studentAvailabilityRepository.delete(availability);
    }
}
