package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.*;
import org.example.devopslearning.entities.PointTransaction.PointReason;
import org.example.devopslearning.entities.StudentPoints.AcademicLevel;
import org.example.devopslearning.repositories.*;
import org.example.devopslearning.repositories.UserRepository;
import org.example.devopslearning.repositories.CoursRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ⚙️ BADGE ENGINE — Cœur métier de la Feature 6
 *
 * Responsabilités :
 *  1. Enregistrer un gain de points (idempotent via referenceId)
 *  2. Recalculer le niveau académique automatiquement
 *  3. Évaluer toutes les règles de badges et attribuer ceux qui sont débloqués
 *
 * RÈGLES MÉTIER :
 *  ┌──────────────────────────────────────────────────────────┐
 *  │ Points par action :                                       │
 *  │   Présence séance        → +10 pts                       │
 *  │   Devoir soumis          → +15 pts                       │
 *  │   Devoir noté (bonus)    → +20 pts                       │
 *  │   QCM réussi (≥50%)      → +25 pts                       │
 *  │   Ressource consultée    → +5 pts (1x par ressource)     │
 *  ├──────────────────────────────────────────────────────────┤
 *  │ Niveaux académiques :                                     │
 *  │   DÉCOUVERTE     →  0–99 pts                             │
 *  │   COMPRÉHENSION  → 100–249 pts                           │
 *  │   MAÎTRISE       → ≥250 pts                              │
 *  ├──────────────────────────────────────────────────────────┤
 *  │ Badges automatiques :                                     │
 *  │   PREMIER_PAS      → 1ère ressource consultée             │
 *  │   ASSIDU           → 3 présences consécutives             │
 *  │   REGULIER         → 5 devoirs soumis                     │
 *  │   EXPLORATEUR      → toutes les ressources du cours       │
 *  │   QUIZ_MASTER      → 3 QCM réussis                        │
 *  │   COMPREHENSION_LV → niveau Compréhension atteint         │
 *  │   MAITRISE_LV      → niveau Maîtrise atteint              │
 *  └──────────────────────────────────────────────────────────┘
 */
@Service
@RequiredArgsConstructor
public class BadgeEngineService {

    private final StudentPointsRepository   pointsRepository;
    private final PointTransactionRepository transactionRepository;
    private final StudentBadgeRepository    studentBadgeRepository;
    private final BadgeRepository           badgeRepository;
    private final CourseResourceRepository  resourceRepository;
    private final UserRepository             userRepository;
    private final CoursRepository            coursRepository;

    // =========================================================================
    // POINT D'ENTRÉE PUBLIC — appelé depuis les services métier
    // =========================================================================

    /**
     * Enregistre des points pour une action précise et déclenche
     * la réévaluation du niveau + des badges.
     * Idempotent : si (student, course, reason, referenceId) existe déjà → ignoré.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void awardPoints(User student, Cours course, PointReason reason, Long referenceId) {
        // 1. Idempotence — évite le double-comptage
        if (referenceId != null &&
                transactionRepository.existsByStudentIdAndCourseIdAndReasonAndReferenceId(
                        student.getId(), course.getId(), reason, referenceId)) {
            return;
        }

        // 2. Règle métier : QCM → points seulement si réussi (géré à l'appel)
        int pts = reason.getDefaultPoints();

        // 3. Enregistrement transaction
        PointTransaction tx = new PointTransaction();
        tx.setStudent(student);
        tx.setCourse(course);
        tx.setPoints(pts);
        tx.setReason(reason);
        tx.setReferenceId(referenceId);
        tx.setEarnedAt(Instant.now());
        transactionRepository.save(tx);

        // 4. Mise à jour du total de points + niveau
        StudentPoints sp = getOrCreateStudentPoints(student, course);
        sp.setTotalPoints(sp.getTotalPoints() + pts);
        AcademicLevel newLevel = AcademicLevel.fromPoints(sp.getTotalPoints());
        boolean levelUp = newLevel != sp.getAcademicLevel();
        sp.setAcademicLevel(newLevel);
        sp.setUpdatedAt(Instant.now());
        pointsRepository.save(sp);

        // 5. Évaluation des règles de badges
        evaluateBadgeRules(student, course, reason, sp, levelUp);
    }

    // =========================================================================
    // MOTEUR DE RÈGLES — évaluation des badges
    // =========================================================================

    private void evaluateBadgeRules(User student, Cours course,
                                    PointReason reason, StudentPoints sp,
                                    boolean levelUp) {
        Long studentId = student.getId();
        Long courseId  = course.getId();

        // ── Règle 1 : PREMIER_PAS — première ressource consultée ──────────────
        if (reason == PointReason.RESOURCE_CONSULTED) {
            long resourceConsultations = transactionRepository
                    .countByStudentAndCourseAndReason(studentId, courseId, PointReason.RESOURCE_CONSULTED);
            if (resourceConsultations == 1) {
                grantBadgeIfNew(student, course, "PREMIER_PAS");
            }

            // ── Règle 2 : EXPLORATEUR — toutes les ressources consultées ──────
            long totalResources = resourceRepository.countByCourse_Id(courseId);
            if (totalResources > 0 && resourceConsultations >= totalResources) {
                grantBadgeIfNew(student, course, "EXPLORATEUR");
            }
        }

        // ── Règle 3 : ASSIDU — 3 présences ────────────────────────────────────
        if (reason == PointReason.ATTENDANCE) {
            long presences = transactionRepository
                    .countByStudentAndCourseAndReason(studentId, courseId, PointReason.ATTENDANCE);
            if (presences >= 3) {
                grantBadgeIfNew(student, course, "ASSIDU");
            }
        }

        // ── Règle 4 : REGULIER — 5 devoirs soumis ─────────────────────────────
        if (reason == PointReason.ASSIGNMENT_SUBMITTED) {
            long submissions = transactionRepository
                    .countByStudentAndCourseAndReason(studentId, courseId, PointReason.ASSIGNMENT_SUBMITTED);
            if (submissions >= 5) {
                grantBadgeIfNew(student, course, "REGULIER");
            }
        }

        // ── Règle 5 : QUIZ_MASTER — 3 QCM réussis ────────────────────────────
        if (reason == PointReason.QCM_SUCCESS) {
            long qcmSuccess = transactionRepository
                    .countByStudentAndCourseAndReason(studentId, courseId, PointReason.QCM_SUCCESS);
            if (qcmSuccess >= 3) {
                grantBadgeIfNew(student, course, "QUIZ_MASTER");
            }
        }

        // ── Règle 6 & 7 : Badges de niveau ────────────────────────────────────
        if (levelUp) {
            if (sp.getAcademicLevel() == AcademicLevel.COMPREHENSION) {
                grantBadgeIfNew(student, course, "COMPREHENSION_LV");
            }
            if (sp.getAcademicLevel() == AcademicLevel.MAITRISE) {
                grantBadgeIfNew(student, course, "MAITRISE_LV");
            }
        }
    }

    // =========================================================================
    // ATTRIBUTION D'UN BADGE (idempotente)
    // =========================================================================

    private void grantBadgeIfNew(User student, Cours course, String badgeCode) {
        Badge badge = badgeRepository.findByCode(badgeCode).orElse(null);
        if (badge == null) return;  // Badge non configuré en BDD

        if (!studentBadgeRepository.existsByStudentIdAndBadgeIdAndCourseId(
                student.getId(), badge.getId(), course.getId())) {
            StudentBadge sb = new StudentBadge();
            sb.setStudent(student);
            sb.setBadge(badge);
            sb.setCourse(course);
            sb.setEarnedAt(Instant.now());
            studentBadgeRepository.save(sb);
        }
    }

    // =========================================================================
    // UTILITAIRES
    // =========================================================================

    private StudentPoints getOrCreateStudentPoints(User student, Cours course) {
        return pointsRepository.findByStudentIdAndCourseId(student.getId(), course.getId())
                .orElseGet(() -> {
                    StudentPoints sp = new StudentPoints();
                    sp.setStudent(student);
                    sp.setCourse(course);
                    sp.setTotalPoints(0);
                    sp.setAcademicLevel(AcademicLevel.DECOUVERTE);
                    sp.setUpdatedAt(Instant.now());
                    return sp;
                });
    }


    // =========================================================================
    // MÉTHODES ALIAS — compatibilité avec AssignmentService existant
    // =========================================================================

    /**
     * Appelé depuis AssignmentService.submitAssignment()
     * Nécessite de charger les entités depuis les IDs
     */
    @Transactional
    public void onQcmCompleted(Long studentId, Long courseId, Long tentativeId, double scorePercent) {
        if (scorePercent < 50.0) return; // Règle métier : points seulement si score ≥ 50%
        User student = loadUser(studentId);
        Cours course  = loadCours(courseId);
        awardPoints(student, course, PointReason.QCM_SUCCESS, tentativeId);
    }

    @Transactional
    public void onResourceConsulted(Long studentId, Long courseId, Long resourceId) {
        User student = loadUser(studentId);
        Cours course  = loadCours(courseId);
        awardPoints(student, course, PointReason.RESOURCE_CONSULTED, resourceId);
    }

    @Transactional
    public void onAssignmentSubmitted(Long studentId, Long courseId, Long assignmentId) {
        User student = loadUser(studentId);
        Cours course  = loadCours(courseId);
        awardPoints(student, course, PointReason.ASSIGNMENT_SUBMITTED, assignmentId);
    }

    /**
     * Appelé depuis AssignmentService.gradeSubmission()
     * Points bonus uniquement si note >= 14/20
     */
    @Transactional
    public void onAssignmentGraded(Long studentId, Long courseId, Long submissionId, double grade) {
        if (grade < 14.0) return; // Règle métier : bonus seulement pour bonne note
        User student = loadUser(studentId);
        Cours course  = loadCours(courseId);
        awardPoints(student, course, PointReason.ASSIGNMENT_GRADED, submissionId);
    }

    // =========================================================================
    // CHARGEMENT ENTITÉS (évite de dupliquer les repos partout)
    // =========================================================================

    private User loadUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + userId));
    }

    private Cours loadCours(Long courseId) {
        return coursRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Cours introuvable : " + courseId));
    }

    // =========================================================================
    // LECTURE — DTO pour les vues
    // =========================================================================

    public StudentBadgesSummaryDTO getSummaryForStudent(Long studentId, Long courseId) {
        StudentPoints sp = pointsRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElse(null);

        int total = sp != null ? sp.getTotalPoints() : 0;
        AcademicLevel level = sp != null ? sp.getAcademicLevel() : AcademicLevel.DECOUVERTE;

        List<StudentBadge> badges = studentBadgeRepository.findByStudentIdAndCourseId(studentId, courseId);
        List<PointTransaction> txs = transactionRepository
                .findByStudentIdAndCourseIdOrderByEarnedAtDesc(studentId, courseId);

        // Calcul progression vers le niveau suivant
        int progressToNext;
        String nextLevelInfo;
        if (total < AcademicLevel.COMPREHENSION.getMinPoints()) {
            progressToNext = total;   // sur 100
            nextLevelInfo  = "Prochain niveau : Compréhension — encore "
                    + (AcademicLevel.COMPREHENSION.getMinPoints() - total) + " pts";
        } else if (total < AcademicLevel.MAITRISE.getMinPoints()) {
            progressToNext = (int)((total - 100) * 100.0 / 150); // sur 100
            nextLevelInfo  = "Prochain niveau : Maîtrise — encore "
                    + (AcademicLevel.MAITRISE.getMinPoints() - total) + " pts";
        } else {
            progressToNext = 100;
            nextLevelInfo  = "🏆 Niveau maximum atteint !";
        }

        return new StudentBadgesSummaryDTO(total, level, badges, txs, progressToNext, nextLevelInfo);
    }

    public TeacherBadgeOverviewDTO getOverviewForTeacher(Long courseId) {
        List<StudentPoints> ranking  = pointsRepository.findByCourseIdOrderByPointsDesc(courseId);
        Double avgPoints             = pointsRepository.avgPointsForCourse(courseId);
        List<Object[]> levelCounts   = pointsRepository.countByLevelForCourse(courseId);
        List<StudentBadge> allBadges = studentBadgeRepository.findByCourseIdOrderByEarnedAtDesc(courseId);

        // Map studentId → badges
        Map<Long, List<StudentBadge>> badgesByStudent = allBadges.stream()
                .collect(Collectors.groupingBy(sb -> sb.getStudent().getId()));

        // Étudiants en difficulté = niveau DECOUVERTE
        List<StudentPoints> struggling = ranking.stream()
                .filter(sp -> sp.getAcademicLevel() == AcademicLevel.DECOUVERTE)
                .collect(Collectors.toList());

        // Répartition niveaux
        Map<String, Long> levelMap = new LinkedHashMap<>();
        for (AcademicLevel lv : AcademicLevel.values()) levelMap.put(lv.name(), 0L);
        for (Object[] row : levelCounts) {
            levelMap.put(((AcademicLevel) row[0]).name(), (Long) row[1]);
        }

        // Calcul évolution pour chaque étudiant
        Map<Long, EvolutionDTO> evolutionMap = new LinkedHashMap<>();
        for (StudentPoints sp : ranking) {
            evolutionMap.put(sp.getStudent().getId(),
                    detectEvolution(sp.getStudent().getId(), courseId));
        }

        return new TeacherBadgeOverviewDTO(ranking, avgPoints != null ? avgPoints : 0.0,
                levelMap, struggling, badgesByStudent, evolutionMap);
    }

    // =========================================================================
    // DTO INTERNES
    // =========================================================================

    public record StudentBadgesSummaryDTO(
            int totalPoints,
            AcademicLevel level,
            List<StudentBadge> badges,
            List<PointTransaction> transactions,
            int progressToNext,
            String nextLevelInfo
    ) {}

    public record TeacherBadgeOverviewDTO(
            List<StudentPoints> ranking,
            double avgPoints,
            Map<String, Long> levelCounts,
            List<StudentPoints> strugglingStudents,
            Map<Long, List<StudentBadge>> badgesByStudent,
            Map<Long, EvolutionDTO> evolutionByStudent
    ) {}

    // =========================================================================
    // INNOVATION — Détection intelligente d'évolution de progression
    // =========================================================================

    /**
     * Compare les points gagnés sur les 14 derniers jours vs les 14 jours précédents.
     * Produit un signal (ACCELERATION, STABLE, RALENTISSEMENT) et une suggestion enseignant.
     */
    public EvolutionDTO detectEvolution(Long studentId, Long courseId) {
        List<PointTransaction> allTx = transactionRepository
                .findByStudentIdAndCourseIdOrderByEarnedAtDesc(studentId, courseId);

        java.time.Instant now    = java.time.Instant.now();
        java.time.Instant d14    = now.minus(14, java.time.temporal.ChronoUnit.DAYS);
        java.time.Instant d28    = now.minus(28, java.time.temporal.ChronoUnit.DAYS);

        int recentPoints = allTx.stream()
                .filter(t -> t.getEarnedAt().isAfter(d14))
                .mapToInt(PointTransaction::getPoints).sum();

        int olderPoints = allTx.stream()
                .filter(t -> t.getEarnedAt().isAfter(d28) && t.getEarnedAt().isBefore(d14))
                .mapToInt(PointTransaction::getPoints).sum();

        // Calcul du ratio d'évolution
        double ratio = olderPoints == 0
                ? (recentPoints > 0 ? 2.0 : 1.0)
                : (double) recentPoints / olderPoints;

        EvolutionSignal signal;
        String suggestion;

        if (ratio >= 1.5) {
            signal     = EvolutionSignal.ACCELERATION;
            suggestion = "📈 Étudiant en forte progression — proposer un contenu avancé ou un défi supplémentaire.";
        } else if (ratio >= 0.75) {
            signal     = EvolutionSignal.STABLE;
            suggestion = "✅ Rythme stable — continuer le suivi habituel.";
        } else if (olderPoints == 0 && recentPoints == 0) {
            signal     = EvolutionSignal.INACTIF;
            suggestion = "⚠️ Aucune activité détectée — contacter l'étudiant pour vérifier sa situation.";
        } else {
            signal     = EvolutionSignal.RALENTISSEMENT;
            suggestion = "🔻 Baisse d'engagement détectée — prévoir un entretien ou un accompagnement personnalisé.";
        }

        return new EvolutionDTO(recentPoints, olderPoints, ratio, signal, suggestion);
    }

    public enum EvolutionSignal { ACCELERATION, STABLE, RALENTISSEMENT, INACTIF }

    public record EvolutionDTO(
            int recentPoints,
            int olderPoints,
            double ratio,
            EvolutionSignal signal,
            String suggestion
    ) {}


// =========================================================================
// INNOVATION — Streak (série de jours actifs consécutifs)
// =========================================================================

    /**
     * ⚡ Calcule la streak courante d'un étudiant sur un cours.
     * Une "streak" = nombre de semaines consécutives avec au moins 1 action.
     * Reset si une semaine entière passe sans aucune activité.
     */
    public StreakDTO getStreak(Long studentId, Long courseId) {
        List<PointTransaction> txs = transactionRepository
                .findByStudentIdAndCourseIdOrderByEarnedAtDesc(studentId, courseId);

        if (txs.isEmpty()) return new StreakDTO(0, 0, null);

        // Grouper par semaine ISO
        java.time.ZoneId paris = java.time.ZoneId.of("Europe/Paris");
        java.util.TreeMap<java.time.temporal.IsoFields, java.time.LocalDate> weekMap = new java.util.TreeMap<>();

        java.util.Set<String> activeWeeks = new java.util.TreeSet<>(java.util.Collections.reverseOrder());
        for (PointTransaction tx : txs) {
            java.time.LocalDate d = tx.getEarnedAt().atZone(paris).toLocalDate();
            int week = d.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
            int year = d.get(java.time.temporal.WeekFields.ISO.weekBasedYear());
            activeWeeks.add(year + "-" + String.format("%02d", week));
        }

        // Compter streak courante depuis la semaine en cours
        java.time.LocalDate today = java.time.LocalDate.now(paris);
        int currentWeek = today.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
        int currentYear = today.get(java.time.temporal.WeekFields.ISO.weekBasedYear());

        int streak = 0;
        java.time.LocalDate cursor = today;
        while (true) {
            int w = cursor.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
            int y = cursor.get(java.time.temporal.WeekFields.ISO.weekBasedYear());
            String key = y + "-" + String.format("%02d", w);
            if (!activeWeeks.contains(key)) break;
            streak++;
            cursor = cursor.minusWeeks(1);
        }

        // Best streak
        int best = 0, current = 0;
        String prev = null;
        for (String wk : new java.util.TreeSet<>(activeWeeks)) { // tri asc
            if (prev == null) { current = 1; }
            else {
                // Vérifier si semaines consécutives
                String[] parts = wk.split("-");
                String[] pparts = prev.split("-");
                java.time.LocalDate d1 = java.time.LocalDate.now().with(
                                java.time.temporal.WeekFields.ISO.weekBasedYear(), Long.parseLong(pparts[0]))
                        .with(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear(), Long.parseLong(pparts[1]));
                java.time.LocalDate d2 = java.time.LocalDate.now().with(
                                java.time.temporal.WeekFields.ISO.weekBasedYear(), Long.parseLong(parts[0]))
                        .with(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear(), Long.parseLong(parts[1]));
                current = d2.minusWeeks(1).equals(d1) ? current + 1 : 1;
            }
            best = Math.max(best, current);
            prev = wk;
        }

        java.time.Instant lastActivity = txs.get(0).getEarnedAt();
        return new StreakDTO(streak, best, lastActivity);
    }

    public record StreakDTO(int currentStreak, int bestStreak, java.time.Instant lastActivity) {}
}