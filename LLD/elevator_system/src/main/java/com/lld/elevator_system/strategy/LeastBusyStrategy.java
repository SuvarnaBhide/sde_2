package com.lld.elevator_system.strategy;

import com.lld.elevator_system.controller.ElevatorController;
import com.lld.elevator_system.enums.ElevatorDirection;

import java.util.List;

public class LeastBusyStrategy implements ElevatorSelectionStrategy {

    public ElevatorController selectElevator(List<ElevatorController> controllers, int floor, ElevatorDirection direction) {
        ElevatorController best = null;
        int minLoad = Integer.MAX_VALUE;

        for (ElevatorController controller : controllers) {
            int load = controller.upMinPQ.size() + controller.downMaxPQ.size();

            if (load < minLoad) {
                minLoad = load;
                best = controller;
            }
        }
        return best;
    }


}
