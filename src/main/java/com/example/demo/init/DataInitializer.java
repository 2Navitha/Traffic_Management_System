package com.example.demo.init;

import com.example.demo.Repository.IntersectionRepository;
import com.example.demo.entity.Intersection;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final IntersectionRepository intersectionRepository;

    @Override
    public void run(String... args) throws Exception {
        // Clear existing data
        intersectionRepository.deleteAll();

        // Add sample intersections
        Intersection intersection1 = new Intersection();
        intersection1.setName("MAIN ST & 1st Ave");
        intersection1.setRedDuration(10);
        intersection1.setYellowDuration(3);
        intersection1.setGreenDuration(7);
        intersection1.setCurrentState(Intersection.SignalState.RED);
        intersection1.setRemainingTime(10);
        intersection1.setLastStateChange(LocalDateTime.now());

        Intersection intersection2 = new Intersection();
        intersection2.setName("MARKET ST & Central");
        intersection2.setRedDuration(12);
        intersection2.setYellowDuration(3);
        intersection2.setGreenDuration(5);
        intersection2.setCurrentState(Intersection.SignalState.RED);
        intersection2.setRemainingTime(5);
        intersection2.setLastStateChange(LocalDateTime.now());

        Intersection intersection3 = new Intersection();
        intersection3.setName("PARK AVENUE & Central");
        intersection3.setRedDuration(12);
        intersection3.setYellowDuration(3);
        intersection3.setGreenDuration(8);
        intersection3.setCurrentState(Intersection.SignalState.RED);
        intersection3.setRemainingTime(8);
        intersection3.setLastStateChange(LocalDateTime.now());

        intersectionRepository.save(intersection1);
        intersectionRepository.save(intersection2);
        intersectionRepository.save(intersection3);

        System.out.println("Sample data initialized!");
    }
}