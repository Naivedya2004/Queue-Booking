package com.chargeonthego.evqueue.domain;
import lombok.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueueEntry {
    private String userId;
    private String vehicleId;
    private String stationId;
    private LocalDateTime requestedStartTime;
    private LocalDateTime etaToStation;
    private double batteryPercentage;
    private double desiredChargePercentage;
    private String urgencyLevel; // "normal", "critical", "scheduled"
    private double reliabilityScore;
    private String membershipLevel; // e.g., "free", "premium"
    private double predictedChargingDuration;
    private double priorityScore;
    private String state; // "queued", "promoted", "charging", "expired"
}

