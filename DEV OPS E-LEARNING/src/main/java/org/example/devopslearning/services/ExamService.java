package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.*;
import org.example.devopslearning.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final CoursRepository coursRepository;
    private final ChapterRepository chapterRepository;
    private final NotificationService notificationService;
    private final CoursClassRepository coursClassRepository;
    private final InscriptionsClassRepository inscriptionsClassRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;

    // ========================================
    // CREATE
    // ========================================

    @Transactional
    public Exam createExam(String title, String description, Long courseId,
                           LocalDateTime dateExam, Integer durationMinutes,
                           List<Long> chapterIds, User teacher) {

        Cours course = coursRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Cours introuvable : " + courseId));

        Exam exam = new Exam();
        exam.setTitle(title);
        exam.setDescription(description);
        exam.setCourse(course);
        exam.setDateExam(dateExam);
        exam.setDurationMinutes(durationMinutes);
        exam.setCreatedBy(teacher);

        if (chapterIds != null && !chapterIds.isEmpty()) {
            List<Chapter> chapters = chapterRepository.findAllById(chapterIds);
            exam.setChapters(chapters);
        }

        Exam saved = examRepository.save(exam);

        // Notifier tous les étudiants inscrits au cours
        notifyStudents(saved);

        return saved;
    }

    // ========================================
    // READ
    // ========================================

    public Exam getById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Examen introuvable : " + id));
    }

    public List<Exam> getByTeacher(Long teacherId) {
        return examRepository.findByCreatedByIdOrderByDateExamAsc(teacherId);
    }

    public List<Exam> getByCourse(Long courseId) {
        return examRepository.findByCourseIdOrderByDateExamAsc(courseId);
    }

    public List<Exam> getByCourseAndTeacher(Long courseId, Long teacherId) {
        return examRepository.findByCourseIdAndCreatedByIdOrderByDateExamAsc(courseId, teacherId);
    }

    // ========================================
    // UPDATE
    // ========================================

    @Transactional
    public Exam update(Long examId, String title, String description,
                       LocalDateTime dateExam, Integer durationMinutes,
                       List<Long> chapterIds, User teacher) {

        Exam exam = getById(examId);

        if (!exam.getCreatedBy().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Acces non autorise");
        }

        exam.setTitle(title);
        exam.setDescription(description);
        exam.setDateExam(dateExam);
        exam.setDurationMinutes(durationMinutes);

        if (chapterIds != null) {
            exam.setChapters(chapterIds.isEmpty()
                    ? new ArrayList<>()
                    : chapterRepository.findAllById(chapterIds));
        }

        return examRepository.save(exam);
    }

    // ========================================
    // DELETE
    // ========================================

    @Transactional
    public void delete(Long examId, User teacher) {
        Exam exam = getById(examId);
        if (!exam.getCreatedBy().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Acces non autorise");
        }
        examRepository.delete(exam);
    }

    // ========================================
    // HELPER — collecte des étudiants inscrits
    // ========================================

    private List<Long> collectStudentIds(Long courseId) {
        Set<Long> ids = new LinkedHashSet<>();

        // Via les classes
        coursClassRepository.findByCoursId(courseId).forEach(cc ->
                inscriptionsClassRepository.findStudentIdsByClasseId(cc.getClasse().getId())
                        .forEach(ids::add)
        );

        // Via les inscriptions directes
        courseEnrollmentRepository.findByCourseId(courseId).stream()
                .map(e -> e.getStudent().getId())
                .forEach(ids::add);

        return new ArrayList<>(ids);
    }

    private void notifyStudents(Exam exam) {
        try {
            List<Long> studentIds = collectStudentIds(exam.getCourse().getId());
            if (studentIds.isEmpty()) return;

            String dateFormatted = exam.getDateExam()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm"));

            String chaptersInfo = exam.getChapters().isEmpty() ? "" :
                    " — Chapitres : " + exam.getChapters().stream()
                            .map(Chapter::getTitle)
                            .collect(Collectors.joining(", "));

            notificationService.createBulkNotifications(
                    studentIds,
                    "Examen prévu : " + exam.getTitle(),
                    "Un examen est planifié pour le " + dateFormatted
                            + " dans le cours " + exam.getCourse().getTitle()
                            + chaptersInfo,
                    "EXAM"
            );
        } catch (Exception ignored) {}
    }
}
