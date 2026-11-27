public class BankController {

    public void deposit(Account account, double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }

        account.deposit(amount);
    }

    public void withdraw(Account account, double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }

        if (amount > account.getBalance()) {
            throw new IllegalArgumentException(
                    "Insufficient funds.");
        }

        account.withdrawal(amount);
    }

    public double calculateInterest(Account account) {

        if (!(account instanceof InterestCalculate)) {
            throw new IllegalArgumentException(
                    "This account type does not earn interest.");
        }

        return ((InterestCalculate) account).calculateInterest();
    }

    public double getBalance(Account account) {
        return account.getBalance();
    }

    public String getAccountType(Account account) {
        return account.getClass().getSimpleName();
    }
}