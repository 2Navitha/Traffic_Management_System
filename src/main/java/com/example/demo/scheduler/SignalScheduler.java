package com.example.demo.scheduler;


import com.example.demo.service.TrafficSignalService;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SignalScheduler {

    private final TrafficSignalService trafficSignalService;

    @Scheduled(fixedDelay = 1000) // Run every second
    public void updateSignals() {
        try {
            trafficSignalService.updateAllSignals();
        } catch (Exception e) {
            log.error("Error updating signals: {}", e.getMessage());
        }
    }
}