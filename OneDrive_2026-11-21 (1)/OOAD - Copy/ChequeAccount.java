public class ChequeAccount extends Account {
    private String companyName;
    private String companyAddress;

    public ChequeAccount(String accountNumber, double balance, String branch, Customer owner, String companyName, String companyAddress) {
        super(accountNumber, balance, branch, owner);
        if (companyName == null || companyName.trim().isEmpty()
                || companyAddress == null || companyAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Cheque account requires both company name and company address.");
        }
        this.companyName = companyName.trim();
        this.companyAddress = companyAddress.trim();
    }

    @Override
    public void deposit(double amount) {
        super.deposit(amount);
    }

    @Override
    public void withdrawal(double amount) {
        super.withdrawal(amount);
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }
}