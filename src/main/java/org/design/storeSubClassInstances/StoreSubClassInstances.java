package org.design.storeSubClassInstances;

import org.design.storeSubClassInstances.model.Account;
import org.design.storeSubClassInstances.model.CurrentAccount;
import org.design.storeSubClassInstances.model.SavingsAccount;

public class StoreSubClassInstances {
    public static void main(String[] args) {
        AccountRegister accountRegister = new AccountRegister();
        Account account1 = new SavingsAccount(12345, 9876.00);
        Account account2 = new CurrentAccount(12345, 9876.00);
        accountRegister.add(account1);
        accountRegister.add(account2);

        accountRegister.getAllAccounts().forEach(Account::displayType);
    }
}
