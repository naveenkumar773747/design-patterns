package org.pattern.strategyPattern;

import org.pattern.strategyPattern.strategy.NormalDriveStrategy;

public class MotorCycle extends Vehicle{
    MotorCycle() {
        super(new NormalDriveStrategy());
    }
}
