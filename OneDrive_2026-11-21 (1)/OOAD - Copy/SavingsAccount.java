public class SavingsAccount extends Account implements InterestCalculate {

    public SavingsAccount(String accountHolder, double balance, String branch, Customer owner) {
        super(accountHolder, balance, branch, owner);
    }

    @Override
    public void withdrawal(double amount) {
        throw new UnsupportedOperationException("Withdrawals are not permitted from a Savings Account.");
    }

    @Override
    public double calculateInterest() {
        double interest = getBalance() * 0.0005; // 0.05% monthly interest based on balance
        deposit(interest);
        return interest;
    }
}