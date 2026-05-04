package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.*;
import org.example.devopslearning.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentQcmService {

    private final QcmRepository qcmRepository;
    private final QcmClassRepository qcmClassRepository;
    private final InscriptionsClassRepository inscriptionsClassRepository;
    private final CoursClassRepository coursClassRepository;
    private final QcmTentativeRepository tentativeRepository;
    private final QcmReponsRepository reponsRepository;
    private final QcmQuestionRepository questionRepository;
    private final QcmOptionRepository optionRepository;
    private final BadgeEngineService badgeEngineService;
    private final CoursRepository coursRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository; // ✅ AJOUTÉ

    /**
     * Récupère les QCM disponibles pour un étudiant.
     * Double logique :
     * 1. Via les classes (inscriptions_class → cours_classes → QCM)
     * 2. Fallback via les inscriptions directes aux cours (course_enrollments → QCM)
     * Les deux sources sont fusionnées et dédoublonnées.
     */
    public List<Qcm> getAvailableQcms(Long studentId) {

        // SOURCE 1 : via les classes
        List<InscriptionsClass> inscriptions = inscriptionsClassRepository.findByEtudiantId(studentId);

        List<Long> coursIdsViaClasses = inscriptions.stream()
                .map(i -> i.getClasse().getId())
                .flatMap(cid -> coursClassRepository.findByClasseId(cid).stream())
                .map(cc -> cc.getCours().getId())
                .distinct()
                .collect(Collectors.toList());

        // SOURCE 2 : via les inscriptions directes aux cours
        List<Long> coursIdsViaEnrollments = courseEnrollmentRepository.findByStudentId(studentId).stream()
                .map(e -> e.getCourse().getId())
                .distinct()
                .collect(Collectors.toList());

        // Fusionner sans doublons
        List<Long> tousLesCoursIds = new ArrayList<>(coursIdsViaClasses);
        for (Long id : coursIdsViaEnrollments) {
            if (!tousLesCoursIds.contains(id)) {
                tousLesCoursIds.add(id);
            }
        }

        System.out.println("🔍 DEBUG étudiant " + studentId
                + " → cours via classes: " + coursIdsViaClasses.size()
                + ", cours via enrollments: " + coursIdsViaEnrollments.size()
                + ", total: " + tousLesCoursIds.size());

        if (tousLesCoursIds.isEmpty()) {
            return List.of();
        }

        List<Qcm> qcms = tousLesCoursIds.stream()
                .flatMap(coursId -> qcmRepository.findByCoursIdAndPublie(coursId, true).stream())
                .distinct()
                .collect(Collectors.toList());

        System.out.println("🔍 DEBUG - QCM publiés trouvés : " + qcms.size());

        return qcms;
    }

    public List<Qcm> getQcmsByCourse(Long studentId, Long courseId) {
        return getAvailableQcms(studentId).stream()
                .filter(q -> q.getCours() != null && q.getCours().getId().equals(courseId))
                .collect(Collectors.toList());
    }

    public boolean canAccessQcm(Long studentId, Long qcmId) {
        return getAvailableQcms(studentId).stream()
                .anyMatch(q -> q.getId().equals(qcmId));
    }

    public boolean canStartNewAttempt(Long studentId, Long qcmId) {
        Qcm qcm = qcmRepository.findById(qcmId)
                .orElseThrow(() -> new RuntimeException("QCM introuvable"));
        if (qcm.getTentativesMax() == null) return true;
        long attempts = tentativeRepository.countByEtudiantIdAndQcmId(studentId, qcmId);
        return attempts < qcm.getTentativesMax();
    }

    @Transactional
    public QcmTentative startAttempt(Long qcmId, Long studentId) {
        QcmTentative t = new QcmTentative();
        t.setQcm(qcmRepository.findById(qcmId).orElseThrow(() -> new RuntimeException("QCM introuvable")));
        User etudiant = new User();
        etudiant.setId(studentId);
        t.setEtudiant(etudiant);
        t.setDateDebut(Instant.now());
        t.setStatut("EN_COURS");
        return tentativeRepository.save(t);
    }

    public QcmTentative getAttempt(Long attemptId) {
        return tentativeRepository.findById(attemptId).orElseThrow(() -> new RuntimeException("Tentative introuvable"));
    }

    @Transactional
    public void saveAnswer(Long attemptId, Long questionId, Long optionId) {
        QcmRepons r = reponsRepository.findByTentativeIdAndQuestionId(attemptId, questionId).orElse(new QcmRepons());
        r.setTentative(tentativeRepository.findById(attemptId).orElseThrow(() -> new RuntimeException("Tentative introuvable")));
        r.setQuestion(questionRepository.findById(questionId).orElseThrow(() -> new RuntimeException("Question introuvable")));
        r.setOptionChoisie(optionRepository.findById(optionId).orElseThrow(() -> new RuntimeException("Option introuvable")));
        reponsRepository.save(r);
    }

    @Transactional
    public void finishAttempt(Long attemptId) {
        QcmTentative t = tentativeRepository.findById(attemptId).orElseThrow(() -> new RuntimeException("Tentative introuvable"));
        t.setDateFin(Instant.now());
        t.setStatut("TERMINE");

        List<QcmRepons> reponses = reponsRepository.findByTentativeId(attemptId);
        BigDecimal score = BigDecimal.ZERO;
        BigDecimal scoreMax = BigDecimal.ZERO;

        for (QcmRepons r : reponses) {
            if (r.getQuestion() != null && r.getQuestion().getPoints() != null) {
                scoreMax = scoreMax.add(r.getQuestion().getPoints());
            }
            if (r.getOptionChoisie() != null && Boolean.TRUE.equals(r.getOptionChoisie().getEstCorrecte())) {
                score = score.add(r.getQuestion().getPoints());
            }
        }

        t.setScore(score);
        t.setScoreMax(scoreMax);
        tentativeRepository.save(t);

        try {
            boolean success = scoreMax.compareTo(java.math.BigDecimal.ZERO) > 0
                    && score.divide(scoreMax, 2, java.math.RoundingMode.HALF_UP)
                    .compareTo(new java.math.BigDecimal("0.50")) >= 0;
            if (success && t.getQcm() != null && t.getQcm().getCours() != null) {
                badgeEngineService.awardPoints(t.getEtudiant(), t.getQcm().getCours(), PointTransaction.PointReason.QCM_SUCCESS, t.getId());
            }
        } catch (Exception ignored) {}
    }

    public List<QcmRepons> getResponses(Long attemptId) {
        return reponsRepository.findByTentativeId(attemptId);
    }

    public List<QcmTentative> getAttemptsByQcm(Long studentId, Long qcmId) {
        return tentativeRepository.findByEtudiantIdAndQcmId(studentId, qcmId);
    }

    public List<QcmTentative> getAllAttempts(Long studentId) {
        return tentativeRepository.findByEtudiantId(studentId);
    }
}