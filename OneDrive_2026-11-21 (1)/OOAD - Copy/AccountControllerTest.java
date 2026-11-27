import java.lang.reflect.Method;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AccountControllerTest {

    public static void main(String[] args) throws Exception {
        Platform.startup(() -> {});

        System.out.println("=== STARTING AccountController (with BankController) TEST ===");

        FXMLLoader loader = new FXMLLoader(AccountControllerTest.class.getResource("AccountView.fxml"));
        Parent root = loader.load();
        AccountController controller = loader.getController();

        @SuppressWarnings("unchecked")
        ComboBox<Account> accountCombo = (ComboBox<Account>) root.lookup("#accountCombo");
        TextField amountField = (TextField) root.lookup("#amountField");
        Label welcomeLabel = (Label) root.lookup("#welcomeLabel");
        Label typeLabel = (Label) root.lookup("#typeLabel");
        Label balanceLabel = (Label) root.lookup("#balanceLabel");
        Label statusLabel = (Label) root.lookup("#statusLabel");

        System.out.println("Welcome Label: " + welcomeLabel.getText());
        System.out.println("Accounts in ComboBox: " + accountCombo.getItems().size());

        // 1. Test missing account selection
        accountCombo.getSelectionModel().clearSelection();
        amountField.setText("100.00");
        invoke(controller, "handleDeposit");
        System.out.println("[No Account Selected] Status: " + statusLabel.getText());

        // 2. Test invalid amount input on SA1001
        accountCombo.getSelectionModel().select(0);
        amountField.setText("not-a-number");
        invoke(controller, "handleDeposit");
        System.out.println("[Invalid Amount] Status: " + statusLabel.getText());

        // 3. Test deposit on SA1001 via BankController
        accountCombo.getSelectionModel().select(0);
        Account savings = accountCombo.getValue();
        double beforeDeposit = savings.getBalance();
        amountField.setText("250.00");
        invoke(controller, "handleDeposit");
        System.out.printf("[Deposit 250.00 on %s] %.2f -> %.2f | %s | %s | Status: %s%n",
                savings.getAccountNumber(), beforeDeposit, savings.getBalance(),
                typeLabel.getText(), balanceLabel.getText(), statusLabel.getText());

        // 4. Test withdrawal on SA1001 (checks BankController rule / exception handling)
        amountField.setText("100.00");
        invoke(controller, "handleWithdraw");
        System.out.printf("[Withdraw 100.00 on %s] Balance: %.2f | %s | Status: %s%n",
                savings.getAccountNumber(), savings.getBalance(),
                balanceLabel.getText(), statusLabel.getText());

        // 5. Test interest calculation on IN1001 (index 1)
        accountCombo.getSelectionModel().select(1);
        Account investment = accountCombo.getValue();
        double beforeInterest = investment.getBalance();
        invoke(controller, "handleInterest");
        System.out.printf("[Interest on %s] %.2f -> %.2f | %s | %s | Status: %s%n",
                investment.getAccountNumber(), beforeInterest, investment.getBalance(),
                typeLabel.getText(), balanceLabel.getText(), statusLabel.getText());

        // 6. Test withdrawal on CH1001 (index 2)
        accountCombo.getSelectionModel().select(2);
        Account cheque = accountCombo.getValue();
        double beforeChequeWithdraw = cheque.getBalance();
        amountField.setText("150.00");
        invoke(controller, "handleWithdraw");
        System.out.printf("[Withdraw 150.00 on %s] %.2f -> %.2f | %s | %s | Status: %s%n",
                cheque.getAccountNumber(), beforeChequeWithdraw, cheque.getBalance(),
                typeLabel.getText(), balanceLabel.getText(), statusLabel.getText());

        System.out.println("=== AccountController TEST COMPLETE ===");
        Platform.exit();
    }

    private static void invoke(AccountController controller, String methodName) throws Exception {
        Method method = AccountController.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        method.invoke(controller);
    }
}