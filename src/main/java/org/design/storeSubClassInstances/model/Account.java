package org.design.storeSubClassInstances.model;


import lombok.Data;


@Data
public class Account {
    private Integer accountNumber;
    private Double balance;

    protected Account() {
    }

    protected Account(Integer i, Double v) {

        if()
        this.accountNumber = i;
        this.balance = v;
    }

    public void displayType() {
        System.out.println("Base Class - Account");
    }
}
