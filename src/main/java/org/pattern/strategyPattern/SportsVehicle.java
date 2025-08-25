package org.pattern.strategyPattern;

import org.pattern.strategyPattern.strategy.DriveStrategy;
import org.pattern.strategyPattern.strategy.SportsDriveStrategy;

public class SportsVehicle extends Vehicle{
    SportsVehicle() {
        super(new SportsDriveStrategy());
    }
}
