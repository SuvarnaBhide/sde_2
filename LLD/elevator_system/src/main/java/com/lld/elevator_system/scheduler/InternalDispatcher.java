package com.lld.elevator_system.scheduler;

import com.lld.elevator_system.controller.ElevatorController;

public class InternalDispatcher {
    public static InternalDispatcher INSTANCE = new InternalDispatcher();

    private InternalDispatcher() {}

    public static InternalDispatcher getInstance() {
        return INSTANCE;
    }

    public void submitInternalRequest(int destinationFloor, ElevatorController controller) {
        controller.submitRequest(destinationFloor);
    }
}
