import java.util.ArrayList;
import java.util.List;

public class Customer {
    private int customerId;
    private String Firstname;
    private String Surname;
    private String address;
    private List<Account> Account;

    public Customer(String Firstname, String Surname, String address) {
        this(-1, Firstname, Surname, address);
    }

    public Customer(int customerId, String Firstname, String Surname, String address) {
        this.customerId = customerId;
        this.Firstname = Firstname;
        this.Surname = Surname;
        this.address = address;
        this.Account = new ArrayList<>();
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void addAccount(Account account) {
        this.Account.add(account);
    }

    public String getFirstname() {
        return Firstname;
    }

    public String getSurname() {
        return Surname;
    }

    public String getaddress() {
        return address;
    }

    public List<Account> getAccount() {
        return Account;
    }
}