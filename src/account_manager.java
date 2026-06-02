import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class account_manager {
    private static Connection connection;
    private static Scanner scanner;

    public account_manager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // ------------------------- TRANSFER MONEY --------------------------------

    public void transferMoney(long account_Number) throws SQLException {

        System.out.println("Enter the receiver account number: ");
        long receiverAccountNumber = scanner.nextLong();

        System.out.println("Enter the amount: ");
        double amount = scanner.nextDouble();

        System.out.println("Enter your PIN: ");
        String pin = scanner.next();

        try {
            connection.setAutoCommit(false);

            // STEP 1 — Verify sender account + PIN
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?"
            );
            stmt.setLong(1, account_Number);
            stmt.setString(2, pin);

            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                System.out.println("Invalid PIN or account!");
                return;
            }

            double balance = rs.getDouble("balance");

            if (balance < amount) {
                System.out.println("Insufficient balance!");
                return;
            }

            // STEP 2 — Check receiver exists
            if (!accountexixst(receiverAccountNumber)) {
                System.out.println("Receiver account does not exist!");
                return;
            }

            // STEP 3 — Debit sender
            PreparedStatement debitStmt = connection.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_number = ?"
            );
            debitStmt.setDouble(1, amount);
            debitStmt.setLong(2, account_Number);

            int debitRows = debitStmt.executeUpdate();

            // STEP 4 — Credit receiver
            PreparedStatement creditStmt = connection.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE account_number = ?"
            );
            creditStmt.setDouble(1, amount);
            creditStmt.setLong(2, receiverAccountNumber);

            int creditRows = creditStmt.executeUpdate();

            // Final check
            if (debitRows > 0 && creditRows > 0) {
                connection.commit();
                System.out.println("₹" + amount + " transferred successfully to " + receiverAccountNumber);
            } else {
                connection.rollback();
                System.out.println("Transaction failed!");
            }

        } catch (SQLException e) {
            connection.rollback();
            System.out.println("Error: " + e.getMessage());
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // ------------------------- CHECK ACCOUNT EXIST ----------------------------

    public boolean accountexixst(long accountNumber) {
        String Query = "SELECT * FROM accounts WHERE account_number = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(Query);
            preparedStatement.setLong(1, accountNumber);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                String Name = resultSet.getString("full_name");
                System.out.println("Receiver Name: " + Name);
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }

        return false;
    }

    // ------------------------- CREDIT MONEY ----------------------------------

    public void credit_money(long account_number) {
        try {
            connection.setAutoCommit(false);

            System.out.println("Enter amount: ");
            double amount = scanner.nextDouble();

            System.out.println("Enter PIN: ");
            String pin = scanner.next();

            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT * FROM accounts WHERE account_number = ? AND security_pin = ?"
            );
            stmt.setLong(1, account_number);
            stmt.setString(2, pin);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                PreparedStatement updateStmt = connection.prepareStatement(
                        "UPDATE accounts SET balance = balance + ? WHERE account_number = ?"
                );
                updateStmt.setDouble(1, amount);
                updateStmt.setLong(2, account_number);

                if (updateStmt.executeUpdate() > 0) {
                    connection.commit();
                    System.out.println("₹" + amount + " credited successfully!");
                } else {
                    connection.rollback();
                    System.out.println("Credit failed.");
                }

            } else {
                System.out.println("Invalid PIN!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    // ------------------------- DEBIT MONEY -----------------------------------

    public void debitMoney(long accountNumber) {
        try {
            System.out.println("Enter amount: ");
            double amount = scanner.nextDouble();

            System.out.println("Enter PIN: ");
            String pin = scanner.next();

            connection.setAutoCommit(false);

            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?"
            );
            stmt.setLong(1, accountNumber);
            stmt.setString(2, pin);

            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                System.out.println("Invalid PIN!");
                return;
            }

            double balance = rs.getDouble("balance");

            if (balance < amount) {
                System.out.println("Insufficient balance!");
                return;
            }

            PreparedStatement updateStmt = connection.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_number = ?"
            );
            updateStmt.setDouble(1, amount);
            updateStmt.setLong(2, accountNumber);

            if (updateStmt.executeUpdate() > 0) {
                connection.commit();
                System.out.println("Amount debited successfully!");
            } else {
                connection.rollback();
                System.out.println("Debit failed!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    // ------------------------- CHECK BALANCE ---------------------------------

    public void checkBalance(long accountNumber) {
        System.out.println("Enter PIN: ");
        String pin = scanner.next();

        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?"
            );
            stmt.setLong(1, accountNumber);
            stmt.setString(2, pin);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Your balance is: ₹" + rs.getDouble("balance"));
            } else {
                System.out.println("Invalid PIN!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
