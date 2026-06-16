package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.dto.MatchComputationResult;
import org.example.devopslearning.entities.CollaborationProfile;
import org.example.devopslearning.entities.CourseProgress;
import org.example.devopslearning.entities.StudentAvailability;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationMode;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.repositories.CourseProgressRepository;
import org.example.devopslearning.repositories.StudentAvailabilityRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MatchingScoreService {

    private final CourseProgressRepository courseProgressRepository;
    private final StudentAvailabilityRepository availabilityRepository;
    private final CollaborationProfileService collaborationProfileService;

    public MatchComputationResult compute(User requester, User candidate, Long courseId) {
        Optional<CourseProgress> requesterProgress = courseProgressRepository.findByUserIdAndCourseId(requester.getId(), courseId);
        Optional<CourseProgress> candidateProgress = courseProgressRepository.findByUserIdAndCourseId(candidate.getId(), courseId);

        double requesterLevel = requesterProgress.map(this::levelOf).orElse(50.0);
        double candidateLevel = candidateProgress.map(this::levelOf).orElse(50.0);
        double levelGap = Math.abs(requesterLevel - candidateLevel);

        double pedagogicalScore = computePedagogicalScore(levelGap, requesterLevel, candidateLevel);
        AvailabilityOverlap overlap = bestAvailabilityOverlap(requester, candidate);
        double availabilityScore = overlap.durationMinutes >= 60 ? 100 : overlap.durationMinutes >= 30 ? 75 : overlap.durationMinutes >= 15 ? 45 : 20;

        CollaborationProfile requesterProfile = collaborationProfileService.getOrCreate(requester);
        CollaborationProfile candidateProfile = collaborationProfileService.getOrCreate(candidate);
        CollaborationPlaceMode placeMode = choosePlaceMode(requesterProfile, candidateProfile, overlap.placeMode);
        double logisticScore = placeMode == CollaborationPlaceMode.REMOTE ? 100 : 80;
        double balanceScore = levelGap > 55 ? 45 : 100;

        CollaborationMode mode = chooseMode(levelGap, requesterLevel, candidateLevel, overlap.durationMinutes, placeMode);
        double matchScore = 0.35 * pedagogicalScore + 0.25 * availabilityScore + 0.20 * logisticScore + 0.20 * balanceScore;
        matchScore = round(matchScore);

        String location = placeMode == CollaborationPlaceMode.REMOTE ? "Session distante" : "Bibliothèque ou salle calme du campus";
        String reason = buildReason(mode, requesterLevel, candidateLevel, overlap, placeMode);

        return new MatchComputationResult(
                matchScore,
                round(pedagogicalScore),
                round(availabilityScore),
                round(logisticScore),
                round(balanceScore),
                mode,
                placeMode,
                overlap.label,
                overlap.day,
                overlap.start,
                overlap.durationMinutes,
                location,
                reason
        );
    }

    private double levelOf(CourseProgress progress) {
        return clamp((progress.getProgressPercentage() * 0.55) + (progress.getQcmAverage() * 0.45));
    }

    private double computePedagogicalScore(double levelGap, double requesterLevel, double candidateLevel) {
        if (levelGap <= 15) {
            return 95;
        }
        if (levelGap <= 35) {
            return 85;
        }
        if ((requesterLevel < 55 && candidateLevel > 70) || (candidateLevel < 55 && requesterLevel > 70)) {
            return 78;
        }
        if (levelGap <= 55) {
            return 60;
        }
        return 35;
    }

    private AvailabilityOverlap bestAvailabilityOverlap(User requester, User candidate) {
        List<StudentAvailability> requesterAvailabilities = availabilityRepository.findByStudentIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(requester.getId());
        List<StudentAvailability> candidateAvailabilities = availabilityRepository.findByStudentIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(candidate.getId());

        AvailabilityOverlap best = AvailabilityOverlap.none();
        for (StudentAvailability a : requesterAvailabilities) {
            for (StudentAvailability b : candidateAvailabilities) {
                if (!a.getDayOfWeek().equals(b.getDayOfWeek())) {
                    continue;
                }
                LocalTime start = a.getStartTime().isAfter(b.getStartTime()) ? a.getStartTime() : b.getStartTime();
                LocalTime end = a.getEndTime().isBefore(b.getEndTime()) ? a.getEndTime() : b.getEndTime();
                if (!end.isAfter(start)) {
                    continue;
                }
                int minutes = (int) Duration.between(start, end).toMinutes();
                if (minutes > best.durationMinutes) {
                    CollaborationPlaceMode placeMode = mergePlaceMode(a.getPlaceMode(), b.getPlaceMode());
                    best = new AvailabilityOverlap(a.getDayOfWeek(), start, minutes, placeMode,
                            frenchDay(a.getDayOfWeek()) + " " + start + " - " + end + " (" + minutes + " min)");
                }
            }
        }
        return best;
    }

    private CollaborationPlaceMode mergePlaceMode(CollaborationPlaceMode a, CollaborationPlaceMode b) {
        if (a == null || b == null) {
            return CollaborationPlaceMode.REMOTE;
        }
        if (a == CollaborationPlaceMode.BOTH) {
            return b;
        }
        if (b == CollaborationPlaceMode.BOTH) {
            return a;
        }
        return a == b ? a : CollaborationPlaceMode.REMOTE;
    }

    private CollaborationPlaceMode choosePlaceMode(CollaborationProfile requesterProfile,
                                                   CollaborationProfile candidateProfile,
                                                   CollaborationPlaceMode overlapPlaceMode) {
        if (overlapPlaceMode == null) {
            return CollaborationPlaceMode.REMOTE;
        }
        if (overlapPlaceMode == CollaborationPlaceMode.REMOTE) {
            return CollaborationPlaceMode.REMOTE;
        }
        if (requesterProfile.getPreferredPlaceMode() == CollaborationPlaceMode.REMOTE
                || candidateProfile.getPreferredPlaceMode() == CollaborationPlaceMode.REMOTE) {
            return CollaborationPlaceMode.REMOTE;
        }
        return overlapPlaceMode == CollaborationPlaceMode.BOTH ? CollaborationPlaceMode.CAMPUS : overlapPlaceMode;
    }

    private CollaborationMode chooseMode(double levelGap,
                                         double requesterLevel,
                                         double candidateLevel,
                                         int overlapMinutes,
                                         CollaborationPlaceMode placeMode) {
        if (placeMode == CollaborationPlaceMode.REMOTE) {
            return CollaborationMode.REMOTE_SESSION;
        }
        if (overlapMinutes > 0 && overlapMinutes < 45) {
            return CollaborationMode.FLASH_SESSION;
        }
        if (levelGap <= 15) {
            return CollaborationMode.PEER_REVISION;
        }
        if ((requesterLevel < 55 && candidateLevel > 70) || (candidateLevel < 55 && requesterLevel > 70)) {
            return CollaborationMode.PEER_TUTORING;
        }
        return CollaborationMode.TARGETED_GROUP;
    }

    private String buildReason(CollaborationMode mode,
                               double requesterLevel,
                               double candidateLevel,
                               AvailabilityOverlap overlap,
                               CollaborationPlaceMode placeMode) {
        String slot = overlap.durationMinutes > 0 ? "créneau commun " + overlap.label : "aucun créneau renseigné, proposition distante par défaut";
        return mode.getLabel()
                + " : niveaux compatibles (" + Math.round(requesterLevel) + "% / " + Math.round(candidateLevel) + "%), "
                + slot + ", format " + (placeMode == CollaborationPlaceMode.REMOTE ? "distant" : "présentiel/campus") + ".";
    }

    private double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private String frenchDay(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "Lundi";
            case TUESDAY -> "Mardi";
            case WEDNESDAY -> "Mercredi";
            case THURSDAY -> "Jeudi";
            case FRIDAY -> "Vendredi";
            case SATURDAY -> "Samedi";
            case SUNDAY -> "Dimanche";
        };
    }

    private record AvailabilityOverlap(DayOfWeek day,
                                       LocalTime start,
                                       int durationMinutes,
                                       CollaborationPlaceMode placeMode,
                                       String label) {
        static AvailabilityOverlap none() {
            return new AvailabilityOverlap(null, LocalTime.of(18, 0), 0, CollaborationPlaceMode.REMOTE, "À planifier en distant");
        }
    }
}
