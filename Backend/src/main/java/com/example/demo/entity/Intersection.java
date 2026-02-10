package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "intersections")
@Data
public class Intersection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "current_state")
    @Enumerated(EnumType.STRING)
    private SignalState currentState = SignalState.RED;

    @Column(name = "red_duration")
    private Integer redDuration = 10;

    @Column(name = "yellow_duration")
    private Integer yellowDuration = 3;

    @Column(name = "green_duration")
    private Integer greenDuration = 7;

    @Column(name = "remaining_time")
    private Integer remainingTime;

    @Column(name = "last_state_change")
    private LocalDateTime lastStateChange;

    @Column(name = "is_paused")
    private Boolean isPaused = false;

    @Column(name = "is_forced")
    private Boolean isForced = false;

    @Column(name = "forced_state")
    @Enumerated(EnumType.STRING)
    private SignalState forcedState;

    public enum SignalState {
        RED, YELLOW, GREEN
    }
}