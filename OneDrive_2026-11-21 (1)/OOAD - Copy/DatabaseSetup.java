import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {

    public static void main(String[] args) {
        initializeDatabase();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:banking.db");
    }

    public static void initializeDatabase() {
        String url = "jdbc:sqlite:banking.db";

        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {

            String createCustomers = """
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    surname TEXT NOT NULL,
                    address TEXT
                );
                """;

            String createAccounts = """
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number TEXT PRIMARY KEY,
                    customer_id INTEGER,
                    account_type TEXT NOT NULL,
                    balance REAL NOT NULL DEFAULT 0.0,
                    branch TEXT NOT NULL,
                    company_name TEXT,
                    company_address TEXT,
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
                );
                """;

            String createTransactions = """
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    account_number TEXT,
                    transaction_type TEXT,
                    amount REAL,
                    transaction_date TEXT DEFAULT (datetime('now', 'localtime')),
                    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
                );
                """;

            stmt.execute(createCustomers);
            stmt.execute(createAccounts);
            stmt.execute(createTransactions);

            stmt.executeUpdate(
                "INSERT INTO customers (first_name, surname, address) " +
                "SELECT 'Thabo', 'Mokoena', '14 Nelson Mandela Dr, Gaborone' " +
                "WHERE NOT EXISTS (SELECT 1 FROM customers WHERE first_name = 'Thabo')"
            );

            stmt.executeUpdate("INSERT OR IGNORE INTO accounts VALUES ('1001', 1, 'Savings', 5000.0, 'Gaborone', NULL, NULL)");
            stmt.executeUpdate("INSERT OR IGNORE INTO accounts VALUES ('1002', 1, 'Cheque', 2500.0, 'Gaborone', NULL, NULL)");
            stmt.executeUpdate("INSERT OR IGNORE INTO accounts VALUES ('1003', 2, 'Savings', 5000.0, 'Gaborone', NULL, NULL)");
            stmt.executeUpdate("INSERT OR IGNORE INTO accounts VALUES ('1004', 2, 'Cheque', 2500.0, 'Gaborone', NULL, NULL)");
            stmt.executeUpdate("INSERT OR IGNORE INTO accounts VALUES ('1005', 3, 'Savings', 5000.0, 'Gaborone', NULL, NULL)");
            stmt.executeUpdate("INSERT OR IGNORE INTO accounts VALUES ('1006', 3, 'Cheque', 2500.0, 'Gaborone', NULL, NULL)");

            System.out.println("Database initialized successfully!");
            System.out.println("Thabo now has Savings + Cheque accounts!");

        } catch (SQLException e) {
            System.out.println("Database setup error: " + e.getMessage());
        }
    }
}