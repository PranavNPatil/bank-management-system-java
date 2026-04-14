import services.BankService;
import models.User;
import models.Account;
import models.Transaction;

import java.util.List;
import java.util.Scanner;

public class BankingApplication {
    private static BankService bankService = new BankService();
    private static Scanner scanner = new Scanner(System.in);
    private static User currentUser = null;
    private static Account currentAccount = null;

    public static void main(String[] args) {
        System.out.println("=== Welcome to Banking Application ===");

        while (true) {
            if (currentUser == null) {
                showMainMenu();
            } else {
                showBankingMenu();
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Sign Up");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");

        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                signUp();
                break;
            case 3:
                System.out.println("Thank you for using our banking application. Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    private static void showBankingMenu() {
        System.out.println("\n=== Banking Menu ===");
        System.out.println("1. Deposit Money");
        System.out.println("2. Withdraw Money");
        System.out.println("3. Transfer Money");
        System.out.println("4. View Transaction History");
        System.out.println("5. View Account Balance");
        System.out.println("6. Logout");
        System.out.print("Choose an option: ");

        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        switch (choice) {
            case 1:
                depositMoney();
                break;
            case 2:
                withdrawMoney();
                break;
            case 3:
                transferMoney();
                break;
            case 4:
                viewTransactionHistory();
                break;
            case 5:
                viewAccountBalance();
                break;
            case 6:
                logout();
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    private static void login() {
        System.out.println("\n=== Login ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        currentUser = bankService.loginUser(username, password);
        if (currentUser != null) {
            currentAccount = bankService.getAccount(currentUser.getUserId());
            System.out.println("Login successful! Welcome, " + currentUser.getFullName());
        } else {
            System.out.println("Login failed. Invalid username or password.");
        }
    }

    private static void signUp() {
        System.out.println("\n=== Sign Up ===");
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User newUser = new User(username, password, email, fullName);
        if (bankService.registerUser(newUser)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed. Username or email might already exist.");
        }
    }

    private static void depositMoney() {
        System.out.println("\n=== Deposit Money ===");
        System.out.print("Enter amount to deposit: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // Consume newline

        if (bankService.depositMoney(currentAccount.getAccountId(), amount)) {
            System.out.println("Deposit successful! New balance: " +
                    bankService.getAccountBalance(currentAccount.getAccountId()));
        } else {
            System.out.println("Deposit failed. Please try again.");
        }
    }

    private static void withdrawMoney() {
        System.out.println("\n=== Withdraw Money ===");
        System.out.print("Enter amount to withdraw: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // Consume newline

        if (bankService.withdrawMoney(currentAccount.getAccountId(), amount)) {
            System.out.println("Withdrawal successful! New balance: " +
                    bankService.getAccountBalance(currentAccount.getAccountId()));
        } else {
            System.out.println("Withdrawal failed. Please check your balance and try again.");
        }
    }

    private static void transferMoney() {
        System.out.println("\n=== Transfer Money ===");
        System.out.print("Enter recipient's account number: ");
        String toAccountNumber = scanner.nextLine();
        System.out.print("Enter amount to transfer: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // Consume newline

        if (bankService.transferMoney(currentAccount.getAccountId(), toAccountNumber, amount)) {
            System.out.println("Transfer successful! New balance: " +
                    bankService.getAccountBalance(currentAccount.getAccountId()));
        } else {
            System.out.println("Transfer failed. Please check the account number and your balance.");
        }
    }

    private static void viewTransactionHistory() {
        System.out.println("\n=== Transaction History ===");
        List<Transaction> transactions = bankService.getTransactionHistory(currentAccount.getAccountId());

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            System.out.printf("%-20s %-15s %-10s \n",
                    "Date", "Type", "Amount");
            System.out.println("------------------------------------------------------------");

            for (Transaction transaction : transactions) {
                System.out.printf("%-20s %-15s $%-9.2f \n",
                        transaction.getTransactionDate().toString(),
                        transaction.getType().toString(),
                        transaction.getAmount());
            }
        }
    }

    private static void viewAccountBalance() {
        double balance = bankService.getAccountBalance(currentAccount.getAccountId());
        System.out.println("\n=== Account Balance ===");
        System.out.println("Account Number: " + currentAccount.getAccountNumber());
        System.out.printf("Current Balance: $%.2f%n", balance);
    }

    private static void logout() {
        currentUser = null;
        currentAccount = null;
        System.out.println("Logged out successfully.");
    }
}