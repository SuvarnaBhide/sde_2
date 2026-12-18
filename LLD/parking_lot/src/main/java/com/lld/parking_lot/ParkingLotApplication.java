package com.lld.parking_lot;

import com.lld.parking_lot.entity.ParkingSpot;
import com.lld.parking_lot.entity.Ticket;
import com.lld.parking_lot.entity.Vehicle;
import com.lld.parking_lot.enums.VehicleType;
import com.lld.parking_lot.parkinglot.*;
import com.lld.parking_lot.payment.CashPayment;
import com.lld.parking_lot.payment.UPIPayment;
import com.lld.parking_lot.pricing.CostComputation;
import com.lld.parking_lot.pricing.FixedPricingStrategy;
import com.lld.parking_lot.spot.managers.FourWheelerParkingSpotManager;
import com.lld.parking_lot.spot.managers.ParkingSpotManager;
import com.lld.parking_lot.spot.managers.TwoWheelerParkingSpotManager;
import com.lld.parking_lot.strategy.ParkingSpotLookupStrategy;
import com.lld.parking_lot.strategy.RandomLookupStrategy;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class ParkingLotApplication {

	public static void main(String[] args) {
		SpringApplication.run(ParkingLotApplication.class, args);

		ParkingSpotLookupStrategy strategy = new RandomLookupStrategy();
        Map<VehicleType, ParkingSpotManager> levelOneManagers = new HashMap<>();
		levelOneManagers.put(VehicleType.TWO_WHEELER,
				new TwoWheelerParkingSpotManager(List.of(new ParkingSpot("L1-S1"),
						new ParkingSpot("L1-S2")), strategy));
		levelOneManagers.put(VehicleType.FOUR_WHEELER,
				new FourWheelerParkingSpotManager(List.of(new ParkingSpot("L1-S3")), strategy));

		ParkingLevel level1 = new ParkingLevel(1, levelOneManagers);

		Map<VehicleType, ParkingSpotManager> levelTwoManagers = new HashMap<>();
		levelTwoManagers.put(VehicleType.TWO_WHEELER,
				new TwoWheelerParkingSpotManager(List.of(new ParkingSpot("L2-S1")), strategy));

		levelTwoManagers.put(VehicleType.FOUR_WHEELER,
				new FourWheelerParkingSpotManager(List.of(new ParkingSpot("L2-S2"),
						new ParkingSpot("L2-S3")), strategy));


		ParkingLevel level2 = new ParkingLevel(
				2, levelTwoManagers
		);

		ParkingBuilding parkingBuilding = new ParkingBuilding(List.of(level1, level2));

		ParkingLot parkingLot = new ParkingLot(
				parkingBuilding,
				new EntranceGate(),
				new ExitGate(new CostComputation(new FixedPricingStrategy()))
		);

		Vehicle bike = new Vehicle("BIKE-101", VehicleType.TWO_WHEELER);
		Vehicle car = new Vehicle("CAR-201", VehicleType.FOUR_WHEELER);

		Ticket t1 = parkingLot.vehicleArrives(bike);
		Ticket t2 = parkingLot.vehicleArrives(car);

		parkingLot.vehicleExits(t1, new CashPayment());
		parkingLot.vehicleExits(t2, new UPIPayment());
	}

}
