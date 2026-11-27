import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public int recordTransaction(String accountNumber, String transactionType, double amount) {
        String sql = """
            INSERT INTO transactions (account_number, transaction_type, amount, transaction_date)
            VALUES (?, ?, ?, datetime('now', 'localtime'));
            """;

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, accountNumber);
            pstmt.setString(2, transactionType);
            pstmt.setDouble(3, amount);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                return -1;
            }

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error recording transaction: " + e.getMessage());
        }
        return -1;
    }

    public List<String> getTransactionsByAccount(String accountNumber) {
        List<String> history = new ArrayList<>();
        String sql = """
            SELECT transaction_id, account_number, transaction_type, amount, transaction_date
            FROM transactions
            WHERE account_number = ?
            ORDER BY transaction_id DESC;
            """;

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    history.add(String.format("Txn #%d | %s | Amount: %.2f | Date: %s",
                            rs.getInt("transaction_id"),
                            rs.getString("transaction_type"),
                            rs.getDouble("amount"),
                            rs.getString("transaction_date")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error reading transactions: " + e.getMessage());
        }
        return history;
    }

    public boolean deleteTransaction(int transactionId) {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?;";

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, transactionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting transaction: " + e.getMessage());
            return false;
        }
    }
}