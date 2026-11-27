import java.util.List;

public class DatabaseTest {

    public static void main(String[] args) {
        System.out.println("=== Starting DAO Persistence Test ===");

        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO transactionDAO = new TransactionDAO();

        int customerId = customerDAO.addCustomer("Thabo", "Mokoena", "14 Nelson Mandela Dr, Gaborone");
        System.out.println("Created Customer ID: " + customerId);

        if (customerId != -1) {
            System.out.println("Fetched Customer: " + customerDAO.getCustomerById(customerId));

            boolean updatedCustomer = customerDAO.updateCustomer(
                    customerId, "Thabo", "Mokoena", "28 Kgale View, Gaborone");
            System.out.println("Updated Customer: " + updatedCustomer);
            System.out.println("After Update: " + customerDAO.getCustomerById(customerId));

            String accountNumber = "ACC-" + System.currentTimeMillis();
            boolean createdAccount = accountDAO.createAccount(
                    accountNumber, customerId, "Savings", 1500.00, "Gaborone Main", null, null);
            System.out.println("Created Account (" + accountNumber + "): " + createdAccount);

            if (createdAccount) {
                System.out.println("Fetched Account: " + accountDAO.getAccountByNumber(accountNumber));

                int txnId = transactionDAO.recordTransaction(accountNumber, "DEPOSIT", 500.00);
                System.out.println("Recorded Transaction ID: " + txnId);

                boolean updatedBalance = accountDAO.updateBalance(accountNumber, 2000.00);
                System.out.println("Updated Balance: " + updatedBalance);
                System.out.println("Account After Balance Update: " + accountDAO.getAccountByNumber(accountNumber));

                List<String> accounts = accountDAO.getAccountsByCustomer(customerId);
                System.out.println("Customer Accounts (" + accounts.size() + "):");
                for (String acc : accounts) {
                    System.out.println("  - " + acc);
                }

                List<String> txns = transactionDAO.getTransactionsByAccount(accountNumber);
                System.out.println("Account Transactions (" + txns.size() + "):");
                for (String txn : txns) {
                    System.out.println("  - " + txn);
                }
            }
        }

        System.out.println("=== All Customers in DB ===");
        for (String c : customerDAO.getAllCustomers()) {
            System.out.println("  - " + c);
        }
    }
}