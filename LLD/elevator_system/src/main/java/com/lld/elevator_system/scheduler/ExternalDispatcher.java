package com.lld.elevator_system.scheduler;

import com.lld.elevator_system.controller.ElevatorController;
import com.lld.elevator_system.enums.ElevatorDirection;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExternalDispatcher {

    ElevatorScheduler scheduler;

    public void submitExternalRequest(int floor, ElevatorDirection direction) {
        ElevatorController controller = scheduler.assignElevator(floor, direction);
        controller.submitRequest(floor);
    }
}
