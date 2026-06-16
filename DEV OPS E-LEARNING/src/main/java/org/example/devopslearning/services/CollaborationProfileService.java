package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.CollaborationProfile;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.repositories.CollaborationProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CollaborationProfileService {

    private final CollaborationProfileRepository collaborationProfileRepository;

    @Transactional
    public CollaborationProfile getOrCreate(User student) {
        return collaborationProfileRepository.findByStudentId(student.getId())
                .orElseGet(() -> {
                    CollaborationProfile profile = new CollaborationProfile();
                    profile.setStudent(student);
                    profile.setMatchingEnabled(true);
                    profile.setPreferredPlaceMode(CollaborationPlaceMode.BOTH);
                    profile.setPreferredGroupSize(2);
                    profile.setMaxTravelMinutes(30);
                    profile.setMaxWeeklyTutoring(3);
                    return collaborationProfileRepository.save(profile);
                });
    }

    @Transactional
    public CollaborationProfile update(User student,
                                       boolean enabled,
                                       CollaborationPlaceMode preferredPlaceMode,
                                       int preferredGroupSize,
                                       int maxTravelMinutes,
                                       int maxWeeklyTutoring,
                                       String learningGoal) {
        CollaborationProfile profile = getOrCreate(student);
        profile.setMatchingEnabled(enabled);
        profile.setPreferredPlaceMode(preferredPlaceMode == null ? CollaborationPlaceMode.BOTH : preferredPlaceMode);
        profile.setPreferredGroupSize(Math.max(2, Math.min(5, preferredGroupSize)));
        profile.setMaxTravelMinutes(Math.max(0, Math.min(180, maxTravelMinutes)));
        profile.setMaxWeeklyTutoring(Math.max(0, Math.min(10, maxWeeklyTutoring)));
        profile.setLearningGoal(learningGoal);
        return collaborationProfileRepository.save(profile);
    }
}
