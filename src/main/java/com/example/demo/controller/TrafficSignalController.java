package com.example.demo.controller;

import com.example.demo.entity.Intersection;
import com.example.demo.service.TrafficSignalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/intersections")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://127.0.0.1:5500", "http://localhost:5500"})
public class TrafficSignalController {

    private final TrafficSignalService trafficSignalService;

    @GetMapping
    public ResponseEntity<List<Intersection>> getAllIntersections() {
        return ResponseEntity.ok(trafficSignalService.getAllIntersections());
    }

    @PostMapping
    public ResponseEntity<Intersection> createIntersection(@RequestBody Intersection intersection) {
        return ResponseEntity.ok(trafficSignalService.createIntersection(intersection));
    }

    @PutMapping("/{id}/force-red")
    public ResponseEntity<Intersection> forceRed(@PathVariable Long id) {
        return ResponseEntity.ok(trafficSignalService.forceRed(id));
    }

    @PutMapping("/{id}/force-green")
    public ResponseEntity<Intersection> forceGreen(@PathVariable Long id) {
        return ResponseEntity.ok(trafficSignalService.forceGreen(id));
    }

    @PutMapping("/{id}/reset")
    public ResponseEntity<Intersection> resetSignal(@PathVariable Long id) {
        return ResponseEntity.ok(trafficSignalService.resetSignal(id));
    }

    @PutMapping("/pause")
    public ResponseEntity<Void> togglePause() {
        trafficSignalService.togglePauseAll();
        return ResponseEntity.ok().build();
    }

    @PutMapping("/reset-all")
    public ResponseEntity<Void> resetAll() {
        trafficSignalService.resetAll();
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update")
    public ResponseEntity<Void> updateSignals() {
        trafficSignalService.updateAllSignals();
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIntersection(@PathVariable Long id) {
        trafficSignalService.deleteIntersection(id);
        return ResponseEntity.ok().build();
    }
}