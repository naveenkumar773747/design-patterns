package org.design.storeSubClassInstances.model;

import lombok.AllArgsConstructor;
import lombok.Builder;

@Builder
@AllArgsConstructor
public class SavingsAccount extends Account {

    public SavingsAccount(Integer i, Double v) {
        super(i, v);
    }

    @Override
    public void displayType() {
        System.out.println("This is a Sub Class - SavingsAccount.class");
    }
}
