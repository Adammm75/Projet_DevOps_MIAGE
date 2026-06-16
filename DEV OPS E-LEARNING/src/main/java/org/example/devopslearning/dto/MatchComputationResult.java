package org.example.devopslearning.dto;

import org.example.devopslearning.enums.CollaborationMode;
import org.example.devopslearning.enums.CollaborationPlaceMode;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record MatchComputationResult(
        double matchScore,
        double pedagogicalScore,
        double availabilityScore,
        double logisticScore,
        double balanceScore,
        CollaborationMode mode,
        CollaborationPlaceMode placeMode,
        String commonSlotLabel,
        DayOfWeek commonDay,
        LocalTime commonStartTime,
        int commonDurationMinutes,
        String proposedLocation,
        String reason
) {
    public boolean isStrongEnough(double threshold) {
        return matchScore >= threshold;
    }
}
