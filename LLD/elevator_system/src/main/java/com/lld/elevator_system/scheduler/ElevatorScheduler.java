package com.lld.elevator_system.scheduler;

import com.lld.elevator_system.controller.ElevatorController;
import com.lld.elevator_system.enums.ElevatorDirection;
import com.lld.elevator_system.strategy.ElevatorSelectionStrategy;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ElevatorScheduler {
    private final List<ElevatorController> controllers;
    private ElevatorSelectionStrategy strategy;

    public ElevatorController assignElevator(int floor, ElevatorDirection direction) {
        return strategy.selectElevator(controllers, floor, direction);
    }
}
