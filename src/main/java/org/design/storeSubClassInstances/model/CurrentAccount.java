package org.design.storeSubClassInstances.model;

import lombok.AllArgsConstructor;
import lombok.Builder;

@Builder
@AllArgsConstructor
public class CurrentAccount extends Account {

    public CurrentAccount(Integer i, Double v) {
        super(i, v);
    }

    @Override
    public void displayType() {
        System.out.println("This is a Sub Class - CurrentAccount.class");
    }
}
