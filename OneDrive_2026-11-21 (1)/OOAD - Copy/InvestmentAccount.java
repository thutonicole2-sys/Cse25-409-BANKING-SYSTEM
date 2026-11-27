public class InvestmentAccount extends Account implements InterestCalculate {

    public InvestmentAccount(String accountNumber, double deposit, String branch, Customer owner) {
        super(accountNumber, deposit, branch, owner);
        if (deposit < 500.00) {
            throw new IllegalArgumentException("Investment account requires a minimum initial deposit of BWP500.00.");
        }
    }

    @Override
    public void withdrawal(double amount) {
        super.withdrawal(amount);
    }

    @Override
    public double calculateInterest() {
        double interest = getBalance() * 0.05; // 5% monthly interest based on balance
        deposit(interest);
        return interest;
    }
}