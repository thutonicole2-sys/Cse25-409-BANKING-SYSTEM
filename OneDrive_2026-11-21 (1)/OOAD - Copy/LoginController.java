import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginController {

    private static final double INVESTMENT_MIN_DEPOSIT = 500.00;

    private static final Pattern CUSTOMER_LINE_PATTERN =
            Pattern.compile("^ID:\\s*(\\d+)\\s*\\|\\s*([^|]+?)\\s*\\|\\s*Address:\\s*(.+)$");

    private static final String DARK_BG = "#090D16";
    private static final String CARD_BG = "#111827";
    private static final String BORDER_SUBTLE = "#273349";
    private static final String TEXT_PRIMARY = "#F8FAFC";
    private static final String TEXT_MUTED = "#94A3B8";

    private static final String INPUT_STYLE =
            "-fx-background-color: #0F172A; -fx-border-color: #334155; -fx-border-radius: 7; "
                    + "-fx-background-radius: 7; -fx-padding: 9 12; -fx-font-size: 13px; "
                    + "-fx-text-fill: #F8FAFC; -fx-prompt-text-fill: #64748B;";

    private static final String PRIMARY_BTN_STYLE =
            "-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                    + "-fx-font-size: 13px; -fx-background-radius: 7; -fx-padding: 10 18; -fx-cursor: hand;";

    private static final String SECONDARY_BTN_STYLE =
            "-fx-background-color: #1E293B; -fx-text-fill: #F8FAFC; -fx-font-weight: bold; "
                    + "-fx-font-size: 13px; -fx-border-color: #334155; -fx-border-radius: 7; "
                    + "-fx-background-radius: 7; -fx-padding: 10 18; -fx-cursor: hand;";

    @FXML private Label titleLabel;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;

    private Button newCustomerButton;

    @FXML
    private void initialize() {
        newCustomerButton = new Button("Create New Customer Account");
        newCustomerButton.setOnAction(e -> handleNewCustomer());

        applyProfessionalTheme();
    }

    private void applyProfessionalTheme() {
        if (titleLabel != null) {
            titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        }
        if (usernameField != null) {
            usernameField.setStyle(INPUT_STYLE);
            usernameField.setPrefWidth(300);
            usernameField.setMaxWidth(Double.MAX_VALUE);
        }
        if (passwordField != null) {
            passwordField.setStyle(INPUT_STYLE);
            passwordField.setPrefWidth(300);
            passwordField.setMaxWidth(Double.MAX_VALUE);
        }
        if (loginButton != null) {
            loginButton.setStyle(PRIMARY_BTN_STYLE);
            loginButton.setMaxWidth(Double.MAX_VALUE);
        }
        if (newCustomerButton != null) {
            newCustomerButton.setStyle(SECONDARY_BTN_STYLE);
            newCustomerButton.setMaxWidth(Double.MAX_VALUE);
        }

        if (loginButton != null && loginButton.getParent() instanceof Pane parentPane) {
            restyleLabels(parentPane);

            if (parentPane instanceof VBox vbox) {
                vbox.setAlignment(Pos.CENTER_LEFT);
                vbox.setSpacing(11);
                vbox.setPadding(new Insets(26, 30, 26, 30));
                vbox.setStyle(
                        "-fx-background-color: " + CARD_BG + "; -fx-border-color: " + BORDER_SUBTLE + "; "
                                + "-fx-border-width: 1; -fx-border-radius: 12; -fx-background-radius: 12;");

                int idx = vbox.getChildren().indexOf(loginButton);
                if (!vbox.getChildren().contains(newCustomerButton)) {
                    vbox.getChildren().add(idx >= 0 ? idx + 1 : vbox.getChildren().size(), newCustomerButton);
                }
            } else {
                parentPane.setStyle("-fx-background-color: " + CARD_BG + "; -fx-padding: 24;");
                if (!parentPane.getChildren().contains(newCustomerButton)) {
                    parentPane.getChildren().add(newCustomerButton);
                }
            }

            if (parentPane.getParent() instanceof Region outerRoot) {
                outerRoot.setStyle("-fx-background-color: " + DARK_BG + "; -fx-padding: 28;");
            }
        }
    }

    private void restyleLabels(Parent container) {
        for (Node node : container.getChildrenUnmodifiable()) {
            if (node instanceof Label lbl && lbl != titleLabel) {
                String txt = lbl.getText() == null ? "" : lbl.getText().trim();
                if (txt.equalsIgnoreCase("BANKING PORTAL")) {
                    lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #60A5FA;");
                } else if (txt.toLowerCase().contains("sign in")) {
                    lbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + TEXT_MUTED + ";");
                } else {
                    lbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #CBD5E1;");
                }
            } else if (node instanceof Parent nested) {
                restyleLabels(nested);
            }
        }
    }

    @FXML
    private void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Enter your username and password.").show();
            return;
        }

        Customer loggedInCustomer = findCustomerInDatabase(user);

        if (loggedInCustomer == null) {
            new Alert(Alert.AlertType.ERROR, "No customer found in database for: " + user).show();
            return;
        }

        openAccountScreen(loggedInCustomer);
    }

    private void handleNewCustomer() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("New Customer Onboarding");
        dialog.setHeaderText("Register a new customer and open one or more accounts");
        dialog.getDialogPane().setStyle("-fx-background-color: " + DARK_BG + "; -fx-font-size: 13px;");

        ButtonType createButtonType = new ButtonType("Create Account(s)", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        Button createBtn = (Button) dialog.getDialogPane().lookupButton(createButtonType);
        if (createBtn != null) {
            createBtn.setStyle(PRIMARY_BTN_STYLE);
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 18, 12, 18));
        grid.setStyle(
                "-fx-background-color: " + CARD_BG + "; -fx-border-color: " + BORDER_SUBTLE + "; "
                        + "-fx-border-radius: 9; -fx-background-radius: 9;");

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First name");
        firstNameField.setStyle(INPUT_STYLE);

        TextField surnameField = new TextField();
        surnameField.setPromptText("Surname");
        surnameField.setStyle(INPUT_STYLE);

        TextField addressField = new TextField();
        addressField.setPromptText("Residential address");
        addressField.setStyle(INPUT_STYLE);

        CheckBox savingsCheck = new CheckBox("Savings (0.05% monthly interest, no withdrawals)");
        savingsCheck.setSelected(true);
        savingsCheck.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        TextField savingsDepositField = new TextField("100.00");
        savingsDepositField.setPromptText("Savings deposit (BWP)");
        savingsDepositField.setStyle(INPUT_STYLE);

        CheckBox investmentCheck = new CheckBox("Investment (5% monthly interest, min BWP 500.00)");
        investmentCheck.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        TextField investmentDepositField = new TextField("500.00");
        investmentDepositField.setPromptText("Investment deposit (min BWP 500.00)");
        investmentDepositField.setStyle(INPUT_STYLE);
        investmentDepositField.setDisable(true);

        CheckBox chequeCheck = new CheckBox("Cheque (Salary/business, requires company info)");
        chequeCheck.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        TextField chequeDepositField = new TextField("250.00");
        chequeDepositField.setPromptText("Cheque deposit (BWP)");
        chequeDepositField.setStyle(INPUT_STYLE);
        chequeDepositField.setDisable(true);

        TextField branchField = new TextField("Main Branch");
        branchField.setPromptText("Branch");
        branchField.setStyle(INPUT_STYLE);

        TextField companyNameField = new TextField();
        companyNameField.setPromptText("Company name (required for Cheque)");
        companyNameField.setStyle(INPUT_STYLE);
        companyNameField.setDisable(true);

        TextField companyAddressField = new TextField();
        companyAddressField.setPromptText("Company address (required for Cheque)");
        companyAddressField.setStyle(INPUT_STYLE);
        companyAddressField.setDisable(true);

        savingsCheck.selectedProperty().addListener((obs, oldVal, checked) -> {
            savingsDepositField.setDisable(!checked);
        });

        investmentCheck.selectedProperty().addListener((obs, oldVal, checked) -> {
            investmentDepositField.setDisable(!checked);
        });

        chequeCheck.selectedProperty().addListener((obs, oldVal, checked) -> {
            chequeDepositField.setDisable(!checked);
            companyNameField.setDisable(!checked);
            companyAddressField.setDisable(!checked);
            if (!checked) {
                companyNameField.clear();
                companyAddressField.clear();
            }
        });

        int row = 0;
        grid.add(styledFormLabel("First Name"), 0, row);
        grid.add(firstNameField, 1, row++);

        grid.add(styledFormLabel("Surname"), 0, row);
        grid.add(surnameField, 1, row++);

        grid.add(styledFormLabel("Address"), 0, row);
        grid.add(addressField, 1, row++);

        grid.add(styledFormLabel("Select Accounts"), 0, row);
        grid.add(savingsCheck, 1, row++);

        grid.add(styledFormLabel("Savings Deposit"), 0, row);
        grid.add(savingsDepositField, 1, row++);

        grid.add(new Label(""), 0, row);
        grid.add(investmentCheck, 1, row++);

        grid.add(styledFormLabel("Investment Deposit"), 0, row);
        grid.add(investmentDepositField, 1, row++);

        grid.add(new Label(""), 0, row);
        grid.add(chequeCheck, 1, row++);

        grid.add(styledFormLabel("Cheque Deposit"), 0, row);
        grid.add(chequeDepositField, 1, row++);

        grid.add(styledFormLabel("Branch"), 0, row);
        grid.add(branchField, 1, row++);

        grid.add(styledFormLabel("Company Name"), 0, row);
        grid.add(companyNameField, 1, row++);

        grid.add(styledFormLabel("Company Address"), 0, row);
        grid.add(companyAddressField, 1, row++);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != createButtonType) {
            return;
        }

        String firstName = firstNameField.getText().trim();
        String surname = surnameField.getText().trim();
        String address = addressField.getText().trim();
        String branch = branchField.getText().trim().isEmpty() ? "Main Branch" : branchField.getText().trim();
        String companyName = companyNameField.getText().trim();
        String companyAddress = companyAddressField.getText().trim();

        if (firstName.isEmpty() || surname.isEmpty() || address.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "First name, surname, and address are required.").show();
            return;
        }

        if (!savingsCheck.isSelected() && !investmentCheck.isSelected() && !chequeCheck.isSelected()) {
            new Alert(Alert.AlertType.WARNING, "Select at least one account type (Savings, Investment, or Cheque).").show();
            return;
        }

        List<AccountDraft> drafts = new ArrayList<>();

        if (savingsCheck.isSelected()) {
            Double dep = parseDeposit(savingsDepositField.getText(), "Savings", 0.0);
            if (dep == null) {
                return;
            }
            drafts.add(new AccountDraft("Savings", dep, null, null));
        }

        if (investmentCheck.isSelected()) {
            Double dep = parseDeposit(investmentDepositField.getText(), "Investment", INVESTMENT_MIN_DEPOSIT);
            if (dep == null) {
                return;
            }
            drafts.add(new AccountDraft("Investment", dep, null, null));
        }

        if (chequeCheck.isSelected()) {
            Double dep = parseDeposit(chequeDepositField.getText(), "Cheque", 0.0);
            if (dep == null) {
                return;
            }
            if (companyName.isEmpty() || companyAddress.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Company name and address are required for a Cheque account.").show();
                return;
            }
            drafts.add(new AccountDraft("Cheque", dep, companyName, companyAddress));
        }

        CustomerDAO customerDAO = new CustomerDAO();
        int newCustomerId = customerDAO.addCustomer(firstName, surname, address);
        if (newCustomerId <= 0) {
            new Alert(Alert.AlertType.ERROR, "Could not save customer to database.").show();
            return;
        }

        AccountDAO accountDAO = new AccountDAO();
        List<String> createdSummaries = new ArrayList<>();

        for (AccountDraft draft : drafts) {
            String prefix = switch (draft.accountType) {
                case "Savings" -> "SAV";
                case "Investment" -> "INV";
                case "Cheque" -> "CHQ";
                default -> "ACC";
            };
            String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            String accountNumber = prefix + "-" + suffix;

            boolean created = accountDAO.createAccount(
                    accountNumber,
                    newCustomerId,
                    draft.accountType,
                    draft.deposit,
                    branch,
                    draft.companyName,
                    draft.companyAddress
            );

            if (!created) {
                new Alert(Alert.AlertType.ERROR,
                        "Customer created (ID: " + newCustomerId + "), but failed while creating " + draft.accountType + " account.").show();
                return;
            }
            createdSummaries.add(draft.accountType + " (" + accountNumber + ")");
        }

        Customer createdCustomer = new Customer(firstName, surname, address);
        attachCustomerId(createdCustomer, newCustomerId);

        Alert info = new Alert(Alert.AlertType.INFORMATION,
                "Created " + firstName + " " + surname + " with account(s): "
                        + String.join(", ", createdSummaries) + ".");
        info.showAndWait();

        openAccountScreen(createdCustomer);
    }

    private Double parseDeposit(String rawText, String label, double minAllowed) {
        try {
            double amount = Double.parseDouble(rawText.trim());
            if (amount < 0) {
                new Alert(Alert.AlertType.WARNING, label + " initial deposit cannot be negative.").show();
                return null;
            }
            if (amount < minAllowed) {
                new Alert(Alert.AlertType.WARNING,
                        String.format("%s account requires a minimum initial deposit of BWP %.2f.", label, minAllowed)).show();
                return null;
            }
            return amount;
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.WARNING, "Enter a valid number for the " + label + " initial deposit.").show();
            return null;
        }
    }

    private record AccountDraft(String accountType, double deposit, String companyName, String companyAddress) {
    }

    private Label styledFormLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #CBD5E1; -fx-font-size: 12.5px;");
        return lbl;
    }

    private void openAccountScreen(Customer loggedInCustomer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AccountView.fxml"));
            Parent root = loader.load();

            AccountController accountController = loader.getController();
            accountController.setCustomer(loggedInCustomer);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root, 580, 720);
            scene.setFill(javafx.scene.paint.Color.web(DARK_BG));
            stage.setTitle("Banking System - Customer Portal");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not open the account screen: " + e.getMessage()).show();
        }
    }

    private Customer findCustomerInDatabase(String username) {
        try {
            CustomerDAO dao = new CustomerDAO();
            List<String> rows = dao.getAllCustomers();

            for (String row : rows) {
                Matcher m = CUSTOMER_LINE_PATTERN.matcher(row.trim());
                if (!m.matches()) {
                    continue;
                }

                int id = Integer.parseInt(m.group(1).trim());
                String fullName = m.group(2).trim();
                String address = m.group(3).trim();

                String[] nameParts = fullName.split("\\s+", 2);
                String first = nameParts[0];
                String last = nameParts.length > 1 ? nameParts[1] : "";

                if (first.equalsIgnoreCase(username)
                        || last.equalsIgnoreCase(username)
                        || fullName.equalsIgnoreCase(username)
                        || String.valueOf(id).equals(username)) {
                    Customer customer = new Customer(first, last, address);
                    attachCustomerId(customer, id);
                    return customer;
                }
            }
        } catch (Throwable ignored) {
        }

        return null;
    }

    private void attachCustomerId(Customer customer, int id) {
        for (String setterName : new String[]{"setCustomerId", "setCustomer_id", "setId"}) {
            try {
                Method setter = customer.getClass().getMethod(setterName, int.class);
                setter.invoke(customer, id);
                return;
            } catch (Exception ignored) {
            }
        }

        for (String fieldName : new String[]{"customerId", "customer_id", "id"}) {
            try {
                java.lang.reflect.Field f = customer.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.setInt(customer, id);
                return;
            } catch (Exception ignored) {
            }
        }
    }
}