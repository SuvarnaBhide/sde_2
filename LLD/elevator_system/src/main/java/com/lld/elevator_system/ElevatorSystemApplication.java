package com.lld.elevator_system;

import com.lld.elevator_system.controller.ElevatorController;
import com.lld.elevator_system.model.Building;
import com.lld.elevator_system.model.ElevatorCar;
import com.lld.elevator_system.model.InternalButton;
import com.lld.elevator_system.scheduler.ElevatorScheduler;
import com.lld.elevator_system.scheduler.ExternalDispatcher;
import com.lld.elevator_system.strategy.NearestElevatorStrategy;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Arrays;

@SpringBootApplication
public class ElevatorSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElevatorSystemApplication.class, args);

        try {

            // 1. Create elevator cars and their controllers
            ElevatorCar car1 = new ElevatorCar(1);
            ElevatorController controller1 = new ElevatorController(car1);
            ElevatorCar car2 = new ElevatorCar(2);
            ElevatorController controller2 = new ElevatorController(car2);

            // 2. Create internal buttons for each elevator
            InternalButton internalButtons1 = new InternalButton(controller1);
            InternalButton internalButtons2 = new InternalButton(controller2);

            // 3. Create scheduler with nearest strategy
            ElevatorScheduler scheduler = new ElevatorScheduler(Arrays.asList(controller1, controller2), new NearestElevatorStrategy());

            // 4. Create external dispatcher
            ExternalDispatcher externalDispatcher = new ExternalDispatcher(scheduler);

            // 5. Create a 5-floor building
            Building building = new Building(5, externalDispatcher);

            // 6. Start both the elevator controller threads
            new Thread(controller1, "ELE-1").start();
            new Thread(controller2, "ELE-2").start();

            // 7. Let us submit the requests
            /*
                1. External Call : Floor 3 UP
                2. External Call : Floor 5 DOWN
                3. Internal Call : Elevator 1 (press 4)
                4. Internal Call : Elevator 1 (press 5)
                5. External Call : Floor 1 DOWN
                6. External Call : Floor 2 UP
             */

            building.getFloor(3).pressUpButton();
            Thread.sleep(5);

            building.getFloor(5).pressDownButton();
            Thread.sleep(5);

            internalButtons1.pressButton(4);
            Thread.sleep(5);

            internalButtons1.pressButton(5);
            Thread.sleep(5);

            building.getFloor(1).pressDownButton();
            Thread.sleep(5);

            building.getFloor(2).pressUpButton();

        } catch (Exception e) {
            // ignore
        }
    }

}
