package org.pattern.strategyPattern;

import org.pattern.strategyPattern.strategy.NormalDriveStrategy;

public class Main {
    public static void main(String[] args) {
        Vehicle vehicle = new SportsVehicle();
        vehicle.drive();
        vehicle.setDriveStrategy(new NormalDriveStrategy());
        System.out.println("Strategy Updating");
        vehicle.drive();
    }
}