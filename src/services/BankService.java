package services;

import interfaces.RBi;
import models.User;
import models.Account;
import models.Transaction;
import database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BankService implements RBi {

    @Override
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (username, password, email, full_name) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword()); // In real app, hash this password
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getFullName());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int userId = generatedKeys.getInt(1);
                        // Create account for the user
                        createUserAccount(userId);
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
        return false;
    }

    private void createUserAccount(int userId) {
        // Generate random account number like "ACC123456"
        String accountNumber = generateRandomAccountNumber();

        String sql = "INSERT INTO accounts (user_id, account_number) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, accountNumber);
            pstmt.executeUpdate();

            System.out.println("Account created successfully for user " + userId
                    + " with account number: " + accountNumber);

        } catch (SQLException e) {
            System.out.println("Account creation failed: " + e.getMessage());
        }
    }
    private String generateRandomAccountNumber() {
        Random random = new Random();
        int number = 100000 + random.nextInt(900000); // generates 6-digit number
        return "ACC" + number;
    }

    @Override
    public User loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setFullName(rs.getString("full_name"));
                    user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return user;
                }
            }
        } catch (SQLException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Account getAccount(int userId) {
        String sql = "SELECT * FROM accounts WHERE user_id = ?";
        System.out.println(userId);
        try (Connection conn = DatabaseConnection.getConnection();

             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("Data come");

                if (rs.next()) {

                    Account account = new Account();
                    account.setAccountId(rs.getInt("account_id"));
                    account.setUserId(rs.getInt("user_id"));
                    account.setAccountNumber(rs.getString("account_number"));
                    account.setBalance(rs.getDouble("balance"));
                    account.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return account;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting account: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean updateAccountBalance(int accountId, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newBalance);
            pstmt.setInt(2, accountId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating balance: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean depositMoney(int accountId, double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive");
            return false;
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Update account balance
            String updateSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, accountId);
                pstmt.executeUpdate();
            }

            // Record transaction
            recordTransaction(conn, accountId, Transaction.TransactionType.DEPOSIT, amount, null, "Cash Deposit");

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
            System.out.println("Deposit failed: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean withdrawMoney(int accountId, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            System.out.println("Connection build");

            // Check sufficient balance
            double currentBalance = getAccountBalance(accountId);
            if (currentBalance < amount) {
                System.out.println("Insufficient balance");
                return false;
            }

            // Update account balance
            String updateSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, accountId);
                pstmt.executeUpdate();
            }

            // Record transaction
            recordTransaction(conn, accountId, Transaction.TransactionType.WITHDRAW, amount, null, "Cash Withdrawal");

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
            System.out.println("Withdrawal failed: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean transferMoney(int fromAccountId, String toAccountNumber, double amount) {
        if (amount <= 0) {
            System.out.println("Transfer amount must be positive");
            return false;
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Check if target account exists
            Account toAccount = getAccountByNumber(toAccountNumber);
            if (toAccount == null) {
                System.out.println("Target account not found");
                return false;
            }

            // Check sufficient balance
            double currentBalance = getAccountBalance(fromAccountId);
            if (currentBalance < amount) {
                System.out.println("Insufficient balance for transfer");
                return false;
            }

            // Deduct from sender
            String deductSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deductSql)) {
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, fromAccountId);
                pstmt.executeUpdate();
            }

            // Add to receiver
            String addSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(addSql)) {
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, toAccount.getAccountId());
                pstmt.executeUpdate();
            }

            // Record transactions for both accounts
            recordTransaction(conn, fromAccountId, Transaction.TransactionType.TRANSFER_SENT,
                    amount, toAccount.getAccountId(), "Transfer to " + toAccountNumber);
            System.out.println(toAccount.getAccountId()+":"+fromAccountId);
            recordTransaction(conn, toAccount.getAccountId(), Transaction.TransactionType.TRANSFER_RECEIVED,
                    amount, fromAccountId, "Transfer from " + getAccount(fromAccountId).getAccountNumber());

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
            System.out.println("Transfer failed: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
        return false;
    }

    @Override
    public List<Transaction> getTransactionHistory(int accountId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(rs.getInt("transaction_id"));
                    transaction.setAccountId(rs.getInt("account_id"));
                    transaction.setType(Transaction.TransactionType.valueOf(rs.getString("type")));
                    transaction.setAmount(rs.getDouble("amount"));
                    transaction.setTransactionDate(rs.getTimestamp("transaction_date").toLocalDateTime());

                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting transaction history: " + e.getMessage());
        }
        return transactions;
    }

    @Override
    public Account getAccountByNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account();
                    account.setAccountId(rs.getInt("account_id"));
                    account.setUserId(rs.getInt("user_id"));
                    account.setAccountNumber(rs.getString("account_number"));
                    account.setBalance(rs.getDouble("balance"));
                    account.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return account;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting account by number: " + e.getMessage());
        }
        return null;
    }

    @Override
    public double getAccountBalance(int accountId) {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting account balance: " + e.getMessage());
        }
        return 0.0;
    }

    private void recordTransaction(Connection conn, int accountId, Transaction.TransactionType type,
                                   double amount, Integer relatedAccountId, String description) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, type, amount) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            pstmt.setString(2, type.toString());
            pstmt.setDouble(3, amount);
            pstmt.executeUpdate();
        }
    }
}