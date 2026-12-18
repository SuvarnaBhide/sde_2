package com.lld.parking_lot.entity;

import com.lld.parking_lot.enums.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class Vehicle {
    String vehicleNumber;
    VehicleType vehicleType;
}
