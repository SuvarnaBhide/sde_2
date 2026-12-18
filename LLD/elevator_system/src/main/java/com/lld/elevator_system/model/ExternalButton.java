package com.lld.elevator_system.model;

import com.lld.elevator_system.scheduler.ExternalDispatcher;
import com.lld.elevator_system.enums.ElevatorDirection;
import lombok.Data;

@Data
public class ExternalButton {
    private final ExternalDispatcher dispatcher;

    public void pressButton(int floor, ElevatorDirection direction) {
        dispatcher.submitExternalRequest(floor, direction);
    }
}
