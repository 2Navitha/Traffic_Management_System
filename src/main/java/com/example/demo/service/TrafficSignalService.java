package com.example.demo.service;


import com.example.demo.Repository.IntersectionRepository;
import com.example.demo.entity.Intersection;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrafficSignalService {

    private final IntersectionRepository intersectionRepository;

    public List<Intersection> getAllIntersections() {
        return intersectionRepository.findAll();
    }

    public Intersection createIntersection(Intersection intersection) {
        intersection.setRemainingTime(intersection.getRedDuration());
        intersection.setLastStateChange(LocalDateTime.now());
        return intersectionRepository.save(intersection);
    }

    @Transactional
    public void updateAllSignals() {
        List<Intersection> intersections = intersectionRepository.findByIsPausedFalse();
        for (Intersection intersection : intersections) {
            if (!intersection.getIsForced()) {
                updateSignalState(intersection);
            }
        }
    }

    private void updateSignalState(Intersection intersection) {
        if (intersection.getIsPaused() || intersection.getIsForced()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // If lastStateChange is null, set it to now
        if (intersection.getLastStateChange() == null) {
            intersection.setLastStateChange(now);
            intersection.setRemainingTime(intersection.getRedDuration());
            intersectionRepository.save(intersection);
            return;
        }

        // Calculate seconds passed since last change
        long secondsPassed = ChronoUnit.SECONDS.between(
                intersection.getLastStateChange(), now);

        // If no time has passed, return
        if (secondsPassed <= 0) {
            return;
        }

        // Update remaining time
        int remainingTime = intersection.getRemainingTime() - (int) secondsPassed;

        if (remainingTime <= 0) {
            // Time to change state
            switch (intersection.getCurrentState()) {
                case RED:
                    intersection.setCurrentState(Intersection.SignalState.GREEN);
                    intersection.setRemainingTime(intersection.getGreenDuration());
                    log.info("Changed {} from RED to GREEN", intersection.getName());
                    break;
                case GREEN:
                    intersection.setCurrentState(Intersection.SignalState.YELLOW);
                    intersection.setRemainingTime(intersection.getYellowDuration());
                    log.info("Changed {} from GREEN to YELLOW", intersection.getName());
                    break;
                case YELLOW:
                    intersection.setCurrentState(Intersection.SignalState.RED);
                    intersection.setRemainingTime(intersection.getRedDuration());
                    log.info("Changed {} from YELLOW to RED", intersection.getName());
                    break;
            }
            intersection.setLastStateChange(now);
        } else {
            // Update remaining time
            intersection.setRemainingTime(remainingTime);
            intersection.setLastStateChange(now);
        }

        intersectionRepository.save(intersection);
    }

    @Transactional
    public Intersection forceRed(Long id) {
        return forceSignal(id, Intersection.SignalState.RED);
    }

    @Transactional
    public Intersection forceGreen(Long id) {
        return forceSignal(id, Intersection.SignalState.GREEN);
    }

    @Transactional
    public Intersection resetSignal(Long id) {
        Optional<Intersection> optionalIntersection = intersectionRepository.findById(id);
        if (optionalIntersection.isEmpty()) {
            throw new RuntimeException("Intersection not found");
        }

        Intersection intersection = optionalIntersection.get();
        intersection.setIsForced(false);
        intersection.setForcedState(null);
        intersection.setCurrentState(Intersection.SignalState.RED);
        intersection.setRemainingTime(intersection.getRedDuration());
        intersection.setLastStateChange(LocalDateTime.now());

        return intersectionRepository.save(intersection);
    }

    @Transactional
    public void togglePauseAll() {
        List<Intersection> intersections = intersectionRepository.findAll();
        boolean anyPaused = intersections.stream().anyMatch(Intersection::getIsPaused);

        for (Intersection intersection : intersections) {
            intersection.setIsPaused(!anyPaused);
            intersectionRepository.save(intersection);
        }

        log.info("System paused: {}", !anyPaused);
    }

    @Transactional
    public void resetAll() {
        List<Intersection> intersections = intersectionRepository.findAll();
        for (Intersection intersection : intersections) {
            intersection.setCurrentState(Intersection.SignalState.RED);
            intersection.setRemainingTime(intersection.getRedDuration());
            intersection.setLastStateChange(LocalDateTime.now());
            intersection.setIsPaused(false);
            intersection.setIsForced(false);
            intersection.setForcedState(null);
            intersectionRepository.save(intersection);
        }
        log.info("All signals reset");
    }

    @Transactional
    public void deleteIntersection(Long id) {
        intersectionRepository.deleteById(id);
        log.info("Deleted intersection with id: {}", id);
    }

    private Intersection forceSignal(Long id, Intersection.SignalState state) {
        Optional<Intersection> optionalIntersection = intersectionRepository.findById(id);
        if (optionalIntersection.isEmpty()) {
            throw new RuntimeException("Intersection not found");
        }

        Intersection intersection = optionalIntersection.get();
        intersection.setIsForced(true);
        intersection.setForcedState(state);
        intersection.setCurrentState(state);

        if (state == Intersection.SignalState.RED) {
            intersection.setRemainingTime(intersection.getRedDuration());
        } else if (state == Intersection.SignalState.GREEN) {
            intersection.setRemainingTime(intersection.getGreenDuration());
        }

        intersection.setLastStateChange(LocalDateTime.now());

        log.info("Forced {} to {}", intersection.getName(), state);
        return intersectionRepository.save(intersection);
    }
}