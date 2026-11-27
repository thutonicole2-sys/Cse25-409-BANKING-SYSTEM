import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public boolean createAccount(String accountNumber, int customerId, String accountType,
                                 double balance, String branch, String companyName, String companyAddress) {
        String sql = """
            INSERT INTO accounts (account_number, customer_id, account_type, balance, branch, company_name, company_address)
            VALUES (?, ?, ?, ?, ?, ?, ?);
            """;

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            pstmt.setInt(2, customerId);
            pstmt.setString(3, accountType);
            pstmt.setDouble(4, balance);
            pstmt.setString(5, branch);
            pstmt.setString(6, companyName);
            pstmt.setString(7, companyAddress);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating account: " + e.getMessage());
            return false;
        }
    }

    public String getAccountByNumber(String accountNumber) {
        String sql = """
            SELECT account_number, customer_id, account_type, balance, branch, company_name, company_address
            FROM accounts
            WHERE account_number = ?;
            """;

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return String.format("Account %s | Cust ID: %d | Type: %s | Balance: %.2f | Branch: %s",
                            rs.getString("account_number"),
                            rs.getInt("customer_id"),
                            rs.getString("account_type"),
                            rs.getDouble("balance"),
                            rs.getString("branch"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching account: " + e.getMessage());
        }
        return null;
    }

    public List<String> getAccountsByCustomer(int customerId) {
        List<String> accounts = new ArrayList<>();
        String sql = """
            SELECT account_number, customer_id, account_type, balance, branch
            FROM accounts
            WHERE customer_id = ?
            ORDER BY account_number;
            """;

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(String.format("Account %s | Type: %s | Balance: %.2f | Branch: %s",
                            rs.getString("account_number"),
                            rs.getString("account_type"),
                            rs.getDouble("balance"),
                            rs.getString("branch")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listing customer accounts: " + e.getMessage());
        }
        return accounts;
    }

    public boolean updateBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?;";

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating balance: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteAccount(String accountNumber) {
        String sql = "DELETE FROM accounts WHERE account_number = ?;";

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting account: " + e.getMessage());
            return false;
        }
    }
}