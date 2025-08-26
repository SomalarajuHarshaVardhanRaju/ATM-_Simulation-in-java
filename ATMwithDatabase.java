package Atm;
import java.sql.*;
import java.util.Scanner;
public class ATMwithDatabase {
    private static Connection conn;
    private static int accountNo;
    private static String userName;
    private static double balance;

    public static void main(String[] args) {
        try {
            // Connect to MySQL
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/atmdb", "root", "Akhil@0509"
            );
            Scanner sc = new Scanner(System.in);

            System.out.println("===== Welcome to ATM =====");
            System.out.print("Enter Account Number: ");
            accountNo = sc.nextInt();
            sc.nextLine(); // clear buffer

            System.out.print("Enter PIN: ");
            String pin = sc.nextLine();

            if (!authenticate(accountNo, pin)) {
                System.out.println("Invalid Account Number or PIN!");
                return;
            }

            int choice;
            do {
                System.out.println("\n===== ATM Menu =====");
                System.out.println("1. Check Balance");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Exit");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1 -> checkBalance();
                    case 2 -> deposit(sc);
                    case 3 -> withdraw(sc);
                    case 4 -> System.out.println("Thank you, " + userName + "! Visit again.");
                    default -> System.out.println("Invalid choice, try again!");
                }
            } while (choice != 4);

            sc.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Authentication Method
    private static boolean authenticate(int accNo, String pin) throws SQLException {
        String query = "SELECT name, balance FROM accounts WHERE account_no=? AND pin=?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setInt(1, accNo);
        ps.setString(2, pin);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            userName = rs.getString("name");
            balance = rs.getDouble("balance");
            System.out.println("Welcome, " + userName + "!");
            return true;
        }
        return false;
    }
    // Check Balance
    private static void checkBalance() {
        System.out.println("Your current balance is: ₹" + balance);
    }

    // Deposit
    private static void deposit(Scanner sc) throws SQLException {
        System.out.print("Enter deposit amount: ₹");
        double amount = sc.nextDouble();
        if (amount > 0) {
            balance += amount;
            updateBalance();
            System.out.println("₹" + amount + " deposited successfully!");
        } else {
            System.out.println("Invalid amount!");
        }
    }

    // Withdraw
    private static void withdraw(Scanner sc) throws SQLException {
        System.out.print("Enter withdrawal amount: ₹");
        double amount = sc.nextDouble();
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            updateBalance();
            System.out.println("₹" + amount + " withdrawn successfully!");
        } else {
            System.out.println("Insufficient balance or invalid amount!");
        }
    }
    // Update Balance in DB
    private static void updateBalance() throws SQLException {
        String query = "UPDATE accounts SET balance=? WHERE account_no=?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setDouble(1, balance);
        ps.setInt(2, accountNo);
        ps.executeUpdate();
    }
}
