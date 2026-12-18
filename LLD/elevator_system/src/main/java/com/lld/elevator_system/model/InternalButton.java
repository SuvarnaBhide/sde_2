package com.lld.elevator_system.model;

import com.lld.elevator_system.controller.ElevatorController;
import com.lld.elevator_system.scheduler.InternalDispatcher;
import lombok.Data;

@Data
public class InternalButton {

    private final ElevatorController controller;

    public void pressButton(int destinationFloor) {
        InternalDispatcher.getInstance().submitInternalRequest(destinationFloor, controller);
    }
}
