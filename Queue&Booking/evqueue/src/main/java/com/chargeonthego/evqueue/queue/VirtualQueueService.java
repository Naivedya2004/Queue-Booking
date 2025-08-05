package com.chargeonthego.evqueue.queue;

import com.chargeonthego.evqueue.domain.QueueEntry;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VirtualQueueService {

    // In-memory per-station queues for demonstration
    private final Map<String, List<QueueEntry>> stationQueues = new ConcurrentHashMap<>();

    public synchronized int joinVirtualQueue(QueueEntry entry) {
        entry.setPriorityScore(calculatePriority(entry));
        entry.setPredictedChargingDuration(predictChargingTime(entry));
        List<QueueEntry> queue = stationQueues.computeIfAbsent(entry.getStationId(), k -> new ArrayList<>());
        queue.add(entry);
        recalculateQueue(entry.getStationId());
        return queue.indexOf(entry) + 1; // 1-based position
    }

    // Priority function as described earlier
    public double calculatePriority(QueueEntry entry) {
        double priority = 0;
        // Membership
        if ("premium".equalsIgnoreCase(entry.getMembershipLevel())) priority += 30;
        else if ("basic".equalsIgnoreCase(entry.getMembershipLevel())) priority += 15;
        // Urgency
        if ("critical".equalsIgnoreCase(entry.getUrgencyLevel())) priority += 40;
        else if ("scheduled".equalsIgnoreCase(entry.getUrgencyLevel())) priority += 10;
        // Battery
        if (entry.getBatteryPercentage() < 15) priority += 30;
        else if (entry.getBatteryPercentage() < 30) priority += 10;
        // Reliability
        priority += entry.getReliabilityScore() * 2;
        // ETA vs Requested
        double delayTolerance = Math.abs(Duration.between(entry.getEtaToStation(), entry.getRequestedStartTime()).toMinutes());
        priority -= delayTolerance;
        return Math.round(priority * 100.0) / 100.0; // 2 decimal places
    }

    // Simple charging duration estimate (fill logic as needed)
    public double predictChargingTime(QueueEntry entry) {
        double batteryNeeded = Math.max(0, entry.getDesiredChargePercentage() - entry.getBatteryPercentage());
        double batteryCapacity = 50; // Assume 50 kWh, replace with query by vehicleId
        double chargerPower = 22; // kW, demo
        double kWhNeeded = batteryNeeded / 100 * batteryCapacity;
        return Math.round((kWhNeeded / chargerPower) * 60 * 100.0) / 100.0; // in minutes, 2 decimals
    }

    // Ages queue and sorts by priority, then earliest ETA
    public void recalculateQueue(String stationId) {
        List<QueueEntry> queue = stationQueues.getOrDefault(stationId, new ArrayList<>());
        LocalDateTime now = LocalDateTime.now();
        for (QueueEntry entry : queue) {
            long waitTime = Duration.between(entry.getRequestedStartTime(), now).toMinutes();
            entry.setPriorityScore(entry.getPriorityScore() + Math.min(waitTime * 0.1, 10));
        }
        queue.sort(Comparator.comparingDouble(QueueEntry::getPriorityScore).reversed()
                .thenComparing(QueueEntry::getEtaToStation));
    }

    public List<QueueEntry> getQueueForStation(String stationId) {
        return new ArrayList<>(stationQueues.getOrDefault(stationId, new ArrayList<>()));
    }

    // Promotion and expired booking handling can be added as described in your advanced logic
}

