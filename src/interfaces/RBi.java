package interfaces;

import models.User;
import models.Account;
import models.Transaction;
import java.util.List;

public interface RBi {
    // User operations
    boolean registerUser(User user);
    User loginUser(String username, String password);

    // Account operations
    Account getAccount(int userId);
    boolean updateAccountBalance(int accountId, double newBalance);

    // Transaction operations
    boolean depositMoney(int accountId, double amount);
    boolean withdrawMoney(int accountId, double amount);
    boolean transferMoney(int fromAccountId, String toAccountNumber, double amount);
    List<Transaction> getTransactionHistory(int accountId);

    // Utility operations
    Account getAccountByNumber(String accountNumber);
    double getAccountBalance(int accountId);
}