package com.lld.elevator_system.strategy;

import com.lld.elevator_system.controller.ElevatorController;
import com.lld.elevator_system.enums.ElevatorDirection;

import java.util.List;

public interface ElevatorSelectionStrategy {
    ElevatorController selectElevator(
            List<ElevatorController> controllers,
            int floor,
            ElevatorDirection direction
    );
}
