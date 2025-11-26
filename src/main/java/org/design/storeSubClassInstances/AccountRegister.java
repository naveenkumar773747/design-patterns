package org.design.storeSubClassInstances;

import org.design.storeSubClassInstances.model.Account;

import java.util.ArrayList;
import java.util.List;

public class AccountRegister {
    private final List<Account> accounts = new ArrayList<>();

    public void add(Account account) {
        if (account.getClass().equals(Account.class)) {
            throw new IllegalArgumentException("Can't add type of Base Class - Account.class");
        }
        accounts.add(account);
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts);
    }
}
