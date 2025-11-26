package org.design.storeSubClassInstances;

import org.design.storeSubClassInstances.model.Account;

import java.lang.reflect.Constructor;

public class ReflectionByPassDemo {
    public static void main(String[] args) throws Exception {
        // Get the constructor of Account that takes matched parameters
        Constructor<Account> constructor = Account.class.getDeclaredConstructor(Integer.class, Double.class);

        // Make it accessible even though it's protected
        constructor.setAccessible(true);

        // Create instance
        Account acc = constructor.newInstance(123766, 57930.00);

        acc.displayType(); // Output: Generic Account
    }
}
