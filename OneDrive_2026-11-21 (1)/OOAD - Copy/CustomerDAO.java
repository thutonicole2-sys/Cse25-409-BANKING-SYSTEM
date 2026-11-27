import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public int addCustomer(String firstname, String surname, String address) {
        String sql = "INSERT INTO customers (first_name, surname, address) VALUES (?, ?, ?);";

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, firstname);
            pstmt.setString(2, surname);
            pstmt.setString(3, address);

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
            System.err.println("Error adding customer: " + e.getMessage());
        }
        return -1;
    }

    public Customer getCustomerByName(String firstname, String surname) {
        String sql = "SELECT customer_id, first_name, surname, address FROM customers WHERE first_name = ? AND surname = ? ORDER BY customer_id DESC LIMIT 1;";

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firstname);
            pstmt.setString(2, surname);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("surname"),
                        rs.getString("address")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching customer by name: " + e.getMessage());
        }
        return null;
    }

    public Customer getCustomerObjectById(int customerId) {
        String sql = "SELECT customer_id, first_name, surname, address FROM customers WHERE customer_id = ?;";

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("surname"),
                        rs.getString("address")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching customer: " + e.getMessage());
        }
        return null;
    }

    public String getCustomerById(int customerId) {
        String sql = "SELECT customer_id, first_name, surname, address FROM customers WHERE customer_id = ?;";

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return String.format("ID: %d | %s %s | Address: %s",
                            rs.getInt("customer_id"),
                            rs.getString("first_name"),
                            rs.getString("surname"),
                            rs.getString("address"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching customer: " + e.getMessage());
        }
        return null;
    }

    public List<String> getAllCustomers() {
        List<String> customers = new ArrayList<>();
        String sql = "SELECT customer_id, first_name, surname, address FROM customers ORDER BY customer_id;";

        try (Connection conn = DatabaseSetup.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(String.format("ID: %d | %s %s | Address: %s",
                        rs.getInt("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("surname"),
                        rs.getString("address")));
            }
        } catch (SQLException e) {
            System.err.println("Error listing customers: " + e.getMessage());
        }
        return customers;
    }

    public boolean updateCustomer(int customerId, String firstname, String surname, String address) {
        String sql = """
            UPDATE customers
            SET first_name = ?, surname = ?, address = ?
            WHERE customer_id = ?;
            """;

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firstname);
            pstmt.setString(2, surname);
            pstmt.setString(3, address);
            pstmt.setInt(4, customerId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCustomer(int customerId) {
        String sql = "DELETE FROM customers WHERE customer_id = ?;";

        try (Connection conn = DatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting customer: " + e.getMessage());
            return false;
        }
    }
}