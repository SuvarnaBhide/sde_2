package com.lld.parking_lot.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
// not an intelligent object, just a POJO
public class ParkingSpot {
    String spotId;
    boolean isFree;

    public ParkingSpot(String spotId) {
        this.spotId = spotId;
        this.isFree = true;
    }

    public void occupySpot(){
        isFree = false;
    }

    public void releaseSpot(){
        isFree = true;
    }

    public boolean isSpotFree() {
        return isFree;
    }
}
