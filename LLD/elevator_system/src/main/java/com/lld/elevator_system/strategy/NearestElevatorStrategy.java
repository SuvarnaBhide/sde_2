package com.lld.elevator_system.strategy;

import com.lld.elevator_system.controller.ElevatorController;
import com.lld.elevator_system.enums.ElevatorDirection;

import java.util.List;

public class NearestElevatorStrategy implements ElevatorSelectionStrategy {

    public ElevatorController selectElevator(List<ElevatorController> controllers, int requestFloor, ElevatorDirection direction) {
        ElevatorController best = null;
        int minDistance = Integer.MAX_VALUE;

        // pick the one which is going in same direction and has min dist from destination
        for (ElevatorController controller : controllers) {
            int nextFloorStoppage = controller.elevatorCar.nextFloorStoppage;

            boolean isSameDirectionCandidate =
                    controller.elevatorCar.movingDirection == direction &&
                            ((direction == ElevatorDirection.UP && nextFloorStoppage <= requestFloor) ||
                                    direction == ElevatorDirection.DOWN && nextFloorStoppage >= requestFloor);

            int dist = Math.abs(nextFloorStoppage - requestFloor);

            if (isSameDirectionCandidate && dist < minDistance) {
                minDistance = dist;
                best = controller;
            }
        }

        // if not able to choose, pick idle one
        if (best == null) {
            for (ElevatorController controller : controllers) {
                if (controller.elevatorCar.movingDirection == ElevatorDirection.IDLE) {
                    best = controller;
                    break;
                }
            }

            // no lift going in same direction nor any lift idle, so pick randomly
            if (best == null) {
                best = controllers.getFirst();
            }
        }
        return best;
    }
}
