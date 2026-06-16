package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.dto.MatchComputationResult;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.StudyMatchSuggestion;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationSuggestionStatus;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.repositories.CourseEnrollmentRepository;
import org.example.devopslearning.repositories.StudyMatchSuggestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.devopslearning.entities.CoursClass;
import org.example.devopslearning.entities.InscriptionsClass;
import org.example.devopslearning.repositories.CoursClassRepository;
import org.example.devopslearning.repositories.InscriptionsClassRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyMatchingEngineService {

    private static final double MINIMUM_MATCH_SCORE = 55.0;
    private static final int MAX_SUGGESTIONS_PER_GENERATION = 5;

    private final CoursRepository coursRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final StudyMatchSuggestionRepository suggestionRepository;
    private final MatchingScoreService matchingScoreService;
    private final CollaborationProfileService collaborationProfileService;
    private final CollaborationNotificationService collaborationNotificationService;
    private final CourseAccessService courseAccessService;
    private final CoursClassRepository coursClassRepository;
    private final InscriptionsClassRepository inscriptionsClassRepository;

    @Transactional
    public List<StudyMatchSuggestion> generateSuggestions(User requester, Long courseId) {
        Cours course = coursRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Cours introuvable."));

        if (!courseAccessService.canAccessCourse(requester.getId(), courseId)) {
            throw new IllegalArgumentException("Tu dois avoir accès à ce cours pour demander un matching.");
        }

        if (!collaborationProfileService.getOrCreate(requester).isMatchingEnabled()) {
            throw new IllegalArgumentException("Active ton profil de collaboration avant de générer des suggestions.");
        }
        List<Long> classeIds = coursClassRepository.findByCoursId(courseId).stream()
                .map(CoursClass::getClasse)
                .filter(classe -> classe != null)
                .map(classe -> classe.getId())
                .distinct()
                .toList();

        List<User> candidates = classeIds.stream()
                .flatMap(classeId -> inscriptionsClassRepository.findByClasseId(classeId).stream())
                .map(InscriptionsClass::getEtudiant)
                .filter(candidate -> candidate != null)
                .filter(candidate -> !candidate.getId().equals(requester.getId()))
                .distinct()
                .filter(candidate -> collaborationProfileService.getOrCreate(candidate).isMatchingEnabled())
                .toList();

        return candidates.stream()
                .map(candidate -> toSuggestionIfRelevant(requester, candidate, course))
                .filter(suggestion -> suggestion != null)
                .sorted(Comparator.comparingDouble(StudyMatchSuggestion::getMatchScore).reversed())
                .limit(MAX_SUGGESTIONS_PER_GENERATION)
                .map(suggestionRepository::save)
                .peek(suggestion -> collaborationNotificationService.notify(
                        suggestion.getSuggestedStudent(),
                        suggestion.getCourse(),
                        "Nouvelle suggestion de collaboration",
                        requester.getFirstName() + " veut travailler avec toi sur " + course.getTitle()
                                + ". Score : " + Math.round(suggestion.getMatchScore()) + "% — "
                                + suggestion.getMode().getLabel()))
                .toList();
    }

    public List<StudyMatchSuggestion> mySuggestions(User student) {
        return suggestionRepository.findByRequesterIdOrSuggestedStudentIdOrderByCreatedAtDesc(student.getId(),
                student.getId());
    }

    public List<StudyMatchSuggestion> teacherSuggestions(User teacher) {
        return suggestionRepository.findTop20ByCourse_CreatedBy_IdOrderByCreatedAtDesc(teacher.getId());
    }

    public List<StudyMatchSuggestion> courseSuggestions(Long courseId) {
        return suggestionRepository.findByCourseIdOrderByMatchScoreDesc(courseId);
    }

    private StudyMatchSuggestion toSuggestionIfRelevant(User requester, User candidate, Cours course) {
        boolean alreadyExists = suggestionRepository.existsActiveSuggestionBetween(
                course.getId(),
                requester.getId(),
                candidate.getId(),
                List.of(
                        CollaborationSuggestionStatus.PENDING,
                        CollaborationSuggestionStatus.ACCEPTED));

        if (alreadyExists) {
            return null;
        }
        if (suggestionRepository.existsByCourseIdAndRequesterIdAndSuggestedStudentIdAndStatus(
                course.getId(), requester.getId(), candidate.getId(), CollaborationSuggestionStatus.PENDING)) {
            return null;
        }
        if (suggestionRepository.existsByCourseIdAndRequesterIdAndSuggestedStudentIdAndStatus(
                course.getId(), candidate.getId(), requester.getId(), CollaborationSuggestionStatus.PENDING)) {
            return null;
        }

        MatchComputationResult result = matchingScoreService.compute(requester, candidate, course.getId());
        if (!result.isStrongEnough(MINIMUM_MATCH_SCORE)) {
            return null;
        }

        StudyMatchSuggestion suggestion = new StudyMatchSuggestion();
        suggestion.setCourse(course);
        suggestion.setRequester(requester);
        suggestion.setSuggestedStudent(candidate);
        suggestion.setMode(result.mode());
        suggestion.setPlaceMode(result.placeMode());
        suggestion.setStatus(CollaborationSuggestionStatus.PENDING);
        suggestion.setMatchScore(result.matchScore());
        suggestion.setPedagogicalScore(result.pedagogicalScore());
        suggestion.setAvailabilityScore(result.availabilityScore());
        suggestion.setLogisticScore(result.logisticScore());
        suggestion.setBalanceScore(result.balanceScore());
        suggestion.setCommonSlotLabel(result.commonSlotLabel());
        suggestion.setProposedDayOfWeek(result.commonDay());
        suggestion.setProposedStartTime(result.commonStartTime());
        suggestion
                .setProposedDurationMinutes(result.commonDurationMinutes() >= 30 ? result.commonDurationMinutes() : 60);
        suggestion.setProposedLocation(result.proposedLocation());
        suggestion.setReason(result.reason());
        return suggestion;
    }
}
