import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.collections.FXCollections;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AccountController {

    private static final double INVESTMENT_MIN_DEPOSIT = 500.00;

    private static final Pattern ACCOUNT_LINE_PATTERN =
            Pattern.compile("^Account\\s+(.+?)\\s*\\|\\s*Type:\\s*([^|]+?)\\s*\\|\\s*Balance:\\s*([0-9.-]+)\\s*\\|\\s*Branch:\\s*(.+)$");

    private static final int MAX_RECENT_TRANSACTIONS = 5;

    private static final String DARK_BG = "#090D16";
    private static final String CARD_BG = "#111827";
    private static final String CARD_ELEVATED = "#1E293B";
    private static final String BORDER_SUBTLE = "#273349";
    private static final String TEXT_PRIMARY = "#F8FAFC";
    private static final String TEXT_MUTED = "#94A3B8";

    private static final String DIALOG_INPUT_STYLE =
            "-fx-background-color: #0F172A; -fx-border-color: #334155; -fx-border-radius: 7; "
                    + "-fx-background-radius: 7; -fx-padding: 9 12; -fx-font-size: 13px; -fx-text-fill: #F8FAFC; -fx-prompt-text-fill: #64748B;";

    private static final String DIALOG_PRIMARY_BTN_STYLE =
            "-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                    + "-fx-font-size: 13px; -fx-background-radius: 7; -fx-padding: 9 18; -fx-cursor: hand;";

    private static final String DARK_LIST_STYLE =
            "-fx-background-color: #0F172A; -fx-control-inner-background: #0F172A; "
                    + "-fx-control-inner-background-alt: #131C2E; -fx-text-fill: #E2E8F0; "
                    + "-fx-border-color: #273349; -fx-border-width: 1; -fx-border-radius: 7; "
                    + "-fx-background-radius: 7; -fx-font-size: 12.5px;";

    @FXML
    private Label welcomeLabel;

    @FXML
    private ComboBox<Account> accountCombo;

    @FXML
    private Label typeLabel;

    @FXML
    private Label balanceLabel;

    @FXML
    private TextField amountField;

    @FXML
    private Label statusLabel;

    private Customer customer;
    private BankController bankController;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private Button logoutButton;
    private Button openAccountButton;
    private ListView<String> accountsListView;
    private ListView<String> recentTransactionsListView;
    private List<Account> loadedAccounts = new ArrayList<>();
    private Account activeAccount;
    private boolean syncingSelection = false;

    @FXML
    private void initialize() {
        bankController = new BankController();
        accountDAO = new AccountDAO();
        transactionDAO = new TransactionDAO();

        if (accountCombo != null) {
            accountCombo.setVisible(false);
            accountCombo.setManaged(false);
        }

        accountsListView = new ListView<>();
        accountsListView.setPrefHeight(108);
        accountsListView.setMinHeight(92);
        accountsListView.setStyle(DARK_LIST_STYLE);
        accountsListView.setOnMouseClicked(e -> {
            if (syncingSelection || loadedAccounts.isEmpty()) {
                return;
            }
            int idx = accountsListView.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < loadedAccounts.size()) {
                activeAccount = loadedAccounts.get(idx);
                refresh();
            }
        });

        recentTransactionsListView = new ListView<>();
        recentTransactionsListView.setPrefHeight(122);
        recentTransactionsListView.setMinHeight(100);
        recentTransactionsListView.setStyle(DARK_LIST_STYLE);

        buildHeaderAndStyleDashboard();
    }

    private void buildHeaderAndStyleDashboard() {
        openAccountButton = new Button("+ Open Additional Account");
        openAccountButton.setStyle(
                "-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                        + "-fx-font-size: 12px; -fx-background-radius: 7; -fx-padding: 8 14; -fx-cursor: hand;");
        openAccountButton.setOnAction(e -> handleOpenAdditionalAccount());

        logoutButton = new Button("Log Out");
        logoutButton.setStyle(
                "-fx-background-color: #1E293B; -fx-text-fill: #FDA4AF; -fx-font-weight: bold; "
                        + "-fx-font-size: 12px; -fx-border-color: #4C1D24; -fx-border-radius: 7; "
                        + "-fx-background-radius: 7; -fx-padding: 8 14; -fx-cursor: hand;");
        logoutButton.setOnAction(e -> handleLogout());

        if (typeLabel != null) {
            typeLabel.setVisible(true);
            typeLabel.setManaged(true);
            typeLabel.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #93C5FD;");
        }

        if (balanceLabel != null) {
            balanceLabel.setStyle(
                    "-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC; "
                            + "-fx-background-color: #0F172A; -fx-border-color: #273349; "
                            + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 11 14;");
            balanceLabel.setMaxWidth(Double.MAX_VALUE);
        }

        if (amountField != null) {
            amountField.setPromptText("Enter amount in BWP (e.g. 250.00)");
            amountField.setStyle(
                    "-fx-background-color: #0F172A; -fx-border-color: #334155; -fx-border-radius: 7; "
                            + "-fx-background-radius: 7; -fx-padding: 9 12; -fx-font-size: 13px; "
                            + "-fx-text-fill: #F8FAFC; -fx-prompt-text-fill: #64748B;");
            amountField.setMaxWidth(Double.MAX_VALUE);
        }

        if (statusLabel != null) {
            statusLabel.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #34D399;");
            statusLabel.setWrapText(true);
        }

        Pane mainPane = null;
        if (welcomeLabel != null && welcomeLabel.getParent() instanceof Pane parentPane) {
            mainPane = parentPane;
        } else if (typeLabel != null && typeLabel.getParent() instanceof Pane tPane) {
            mainPane = tPane;
        }

        if (mainPane == null) {
            return;
        }

        List<Node> originalChildren = new ArrayList<>(mainPane.getChildren());
        List<Button> actionButtons = new ArrayList<>();
        collectActionButtons(mainPane, actionButtons);

        HBox actionRow = new HBox(10);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        for (Button btn : actionButtons) {
            styleActionButton(btn);
            actionRow.getChildren().add(btn);
        }

        VBox headerCard = createSectionCard();
        HBox headerBar = new HBox(12);
        headerBar.setAlignment(Pos.CENTER_LEFT);
        if (welcomeLabel != null) {
            welcomeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            headerBar.getChildren().addAll(welcomeLabel, spacer, openAccountButton, logoutButton);
        } else {
            headerBar.getChildren().addAll(openAccountButton, logoutButton);
        }
        headerCard.getChildren().add(headerBar);

        VBox accountsCard = createSectionCard();
        Label accountsTitle = createCardTitle("ACCOUNTS & BALANCES", "Click an account row to switch active view");
        accountsCard.getChildren().addAll(accountsTitle, accountsListView);

        VBox workspaceCard = createSectionCard();
        Label workspaceTitle = createCardTitle("ACTIVE ACCOUNT & TRANSACTIONS", "Deposit, withdraw, or apply interest");
        workspaceCard.getChildren().add(workspaceTitle);

        if (typeLabel != null) {
            workspaceCard.getChildren().add(typeLabel);
        }
        if (balanceLabel != null) {
            workspaceCard.getChildren().add(balanceLabel);
        }
        if (amountField != null) {
            workspaceCard.getChildren().add(amountField);
        }
        if (!actionRow.getChildren().isEmpty()) {
            workspaceCard.getChildren().add(actionRow);
        }
        if (statusLabel != null) {
            workspaceCard.getChildren().add(statusLabel);
        }

        for (Node n : originalChildren) {
            if (n != welcomeLabel && n != typeLabel && n != balanceLabel
                    && n != amountField && n != statusLabel && n != accountCombo
                    && !(n instanceof Button) && !(n instanceof HBox)) {
                if (n instanceof Label lbl) {
                    lbl.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
                }
                workspaceCard.getChildren().add(n);
            }
        }

        VBox transactionsCard = createSectionCard();
        Label txTitle = createCardTitle("RECENT TRANSACTIONS", "Latest 5 recorded entries for selected account");
        transactionsCard.getChildren().addAll(txTitle, recentTransactionsListView);

        mainPane.getChildren().setAll(headerCard, accountsCard, workspaceCard, transactionsCard);

        if (mainPane instanceof VBox vbox) {
            vbox.setSpacing(12);
            vbox.setPadding(new Insets(16, 20, 18, 20));
        } else {
            mainPane.setPadding(new Insets(16, 20, 18, 20));
        }
        mainPane.setStyle("-fx-background-color: " + DARK_BG + ";");

        if (mainPane.getParent() instanceof Region rootRegion) {
            rootRegion.setStyle("-fx-background-color: " + DARK_BG + ";");
        }
    }

    private VBox createSectionCard() {
        VBox card = new VBox(8);
        card.setPadding(new Insets(13, 15, 13, 15));
        card.setStyle(
                "-fx-background-color: " + CARD_BG + "; "
                        + "-fx-border-color: " + BORDER_SUBTLE + "; "
                        + "-fx-border-width: 1; "
                        + "-fx-border-radius: 10; "
                        + "-fx-background-radius: 10;");
        return card;
    }

    private Label createCardTitle(String titleText, String subtitleText) {
        Label title = new Label(titleText + " - " + subtitleText);
        title.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
        return title;
    }

    private void collectActionButtons(Parent container, List<Button> target) {
        for (Node node : container.getChildrenUnmodifiable()) {
            if (node instanceof Button btn && btn != logoutButton && btn != openAccountButton) {
                target.add(btn);
            } else if (node instanceof Parent nested) {
                collectActionButtons(nested, target);
            }
        }
    }

    private void styleActionButton(Button btn) {
        String text = btn.getText() == null ? "" : btn.getText().toLowerCase();
        if (text.contains("deposit")) {
            btn.setStyle(
                    "-fx-background-color: #059669; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                            + "-fx-font-size: 12.5px; -fx-background-radius: 7; -fx-padding: 9 16; -fx-cursor: hand;");
        } else if (text.contains("withdraw")) {
            btn.setStyle(
                    "-fx-background-color: #334155; -fx-text-fill: #F8FAFC; -fx-font-weight: bold; "
                            + "-fx-font-size: 12.5px; -fx-background-radius: 7; -fx-padding: 9 16; -fx-cursor: hand;");
        } else if (text.contains("interest")) {
            btn.setStyle(
                    "-fx-background-color: #1D4ED8; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                            + "-fx-font-size: 12.5px; -fx-background-radius: 7; -fx-padding: 9 16; -fx-cursor: hand;");
        } else {
            btn.setStyle(
                    "-fx-background-color: " + CARD_ELEVATED + "; -fx-text-fill: " + TEXT_PRIMARY + "; "
                            + "-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-background-radius: 7; "
                            + "-fx-padding: 9 16; -fx-cursor: hand;");
        }
    }

    private void handleOpenAdditionalAccount() {
        if (customer == null) {
            setStatus("No logged-in customer found.", false);
            return;
        }

        int customerId = extractCustomerId(customer);
        if (customerId <= 0) {
            setStatus("Customer ID could not be resolved.", false);
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Open Additional Account");
        dialog.setHeaderText("Open a new account for " + customer.getFirstname() + " " + customer.getSurname());
        dialog.getDialogPane().setStyle(
                "-fx-background-color: " + DARK_BG + "; -fx-font-size: 13px;");

        ButtonType openButtonType = new ButtonType("Open Account", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(openButtonType, ButtonType.CANCEL);

        Button openBtn = (Button) dialog.getDialogPane().lookupButton(openButtonType);
        if (openBtn != null) {
            openBtn.setStyle(DIALOG_PRIMARY_BTN_STYLE);
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 18, 12, 18));
        grid.setStyle(
                "-fx-background-color: " + CARD_BG + "; -fx-border-color: " + BORDER_SUBTLE + "; "
                        + "-fx-border-radius: 9; -fx-background-radius: 9;");

        ComboBox<String> accountTypeBox = new ComboBox<>();
        accountTypeBox.getItems().addAll("Savings", "Investment", "Cheque");
        accountTypeBox.setValue("Savings");
        accountTypeBox.setMaxWidth(Double.MAX_VALUE);
        accountTypeBox.setStyle(DIALOG_INPUT_STYLE);

        TextField initialDepositField = new TextField("100.00");
        initialDepositField.setPromptText("Initial deposit (BWP)");
        initialDepositField.setStyle(DIALOG_INPUT_STYLE);

        TextField branchField = new TextField("Main Branch");
        branchField.setPromptText("Branch");
        branchField.setStyle(DIALOG_INPUT_STYLE);

        TextField companyNameField = new TextField();
        companyNameField.setPromptText("Company name (required for Cheque)");
        companyNameField.setStyle(DIALOG_INPUT_STYLE);
        companyNameField.setDisable(true);

        TextField companyAddressField = new TextField();
        companyAddressField.setPromptText("Company address (required for Cheque)");
        companyAddressField.setStyle(DIALOG_INPUT_STYLE);
        companyAddressField.setDisable(true);

        accountTypeBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean chequeSelected = "Cheque".equals(newVal);
            companyNameField.setDisable(!chequeSelected);
            companyAddressField.setDisable(!chequeSelected);
            if (!chequeSelected) {
                companyNameField.clear();
                companyAddressField.clear();
            }
            if ("Investment".equals(newVal)) {
                try {
                    double currentVal = Double.parseDouble(initialDepositField.getText().trim());
                    if (currentVal < INVESTMENT_MIN_DEPOSIT) {
                        initialDepositField.setText("500.00");
                    }
                } catch (NumberFormatException ignored) {
                    initialDepositField.setText("500.00");
                }
            }
        });

        int row = 0;
        grid.add(styledDialogLabel("Account Type"), 0, row);
        grid.add(accountTypeBox, 1, row++);

        grid.add(styledDialogLabel("Initial Deposit (BWP)"), 0, row);
        grid.add(initialDepositField, 1, row++);

        grid.add(styledDialogLabel("Branch"), 0, row);
        grid.add(branchField, 1, row++);

        grid.add(styledDialogLabel("Company Name"), 0, row);
        grid.add(companyNameField, 1, row++);

        grid.add(styledDialogLabel("Company Address"), 0, row);
        grid.add(companyAddressField, 1, row++);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != openButtonType) {
            return;
        }

        String accountType = accountTypeBox.getValue();
        String branch = branchField.getText().trim().isEmpty() ? "Main Branch" : branchField.getText().trim();
        String companyName = companyNameField.getText().trim();
        String companyAddress = companyAddressField.getText().trim();

        double initialDeposit;
        try {
            initialDeposit = Double.parseDouble(initialDepositField.getText().trim());
            if (initialDeposit < 0) {
                setStatus("Initial deposit cannot be negative.", false);
                return;
            }
        } catch (NumberFormatException ex) {
            setStatus("Enter a valid number for initial deposit.", false);
            return;
        }

        if ("Investment".equals(accountType) && initialDeposit < INVESTMENT_MIN_DEPOSIT) {
            setStatus(String.format("Investment account requires a minimum initial deposit of BWP %.2f.", INVESTMENT_MIN_DEPOSIT), false);
            return;
        }

        if ("Cheque".equals(accountType) && (companyName.isEmpty() || companyAddress.isEmpty())) {
            setStatus("Company name and address are required for a Cheque account.", false);
            return;
        }

        String prefix = switch (accountType) {
            case "Savings" -> "SAV";
            case "Investment" -> "INV";
            case "Cheque" -> "CHQ";
            default -> "ACC";
        };
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String accountNumber = prefix + "-" + suffix;

        boolean created = accountDAO.createAccount(
                accountNumber,
                customerId,
                accountType,
                initialDeposit,
                branch,
                "Cheque".equals(accountType) ? companyName : null,
                "Cheque".equals(accountType) ? companyAddress : null
        );

        if (!created) {
            setStatus("Could not open " + accountType + " account in database.", false);
            return;
        }

        if (initialDeposit > 0 && transactionDAO != null) {
            transactionDAO.recordTransaction(accountNumber, "OPENING_DEPOSIT", initialDeposit);
        }

        loadedAccounts = loadAccountsFromDatabase(customer);
        Account newlyOpened = null;
        for (Account acc : loadedAccounts) {
            if (accountNumber.equals(acc.getAccountNumber())) {
                newlyOpened = acc;
                break;
            }
        }
        activeAccount = newlyOpened != null ? newlyOpened : (loadedAccounts.isEmpty() ? null : loadedAccounts.get(0));
        refresh();
        setStatus("Opened " + accountType + " account (" + accountNumber + ") with BWP " + String.format("%.2f", initialDeposit) + ".", true);
    }

    private Label styledDialogLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #CBD5E1; -fx-font-size: 12.5px;");
        return lbl;
    }

    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setTitle("Banking System - Login");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not return to login screen: " + e.getMessage()).show();
        }
    }

    public void setCustomer(Customer loggedInCustomer) {
        this.customer = loggedInCustomer;

        welcomeLabel.setText(
                "Welcome, "
                        + customer.getFirstname()
                        + " "
                        + customer.getSurname());

        loadedAccounts = loadAccountsFromDatabase(customer);
        activeAccount = loadedAccounts.isEmpty() ? null : loadedAccounts.get(0);

        if (loadedAccounts.isEmpty()) {
            accountsListView.setItems(FXCollections.observableArrayList("No accounts found for this customer."));
            recentTransactionsListView.setItems(FXCollections.observableArrayList("No transactions to display."));
        }
        refresh();
    }

    @FXML
    private void handleDeposit() {
        Account account = selectedAccount();
        if (account == null) {
            return;
        }

        double amount = readAmount();
        if (Double.isNaN(amount)) {
            return;
        }

        try {
            bankController.deposit(account, amount);
            boolean saved = persistBalance(account);
            boolean logged = saved && logTransaction(account, "DEPOSIT", amount);
            refresh();
            amountField.clear();
            if (saved && logged) {
                setStatus(String.format("Deposited BWP %.2f (saved & logged to DB)", amount), true);
            } else if (saved) {
                setStatus(String.format("Deposited BWP %.2f (balance saved, log failed)", amount), false);
            } else {
                setStatus(String.format("Deposited BWP %.2f (check account_number in DB)", amount), false);
            }
        } catch (IllegalArgumentException e) {
            setStatus(e.getMessage(), false);
        }
    }

    @FXML
    private void handleWithdraw() {
        Account account = selectedAccount();
        if (account == null) {
            return;
        }

        double amount = readAmount();
        if (Double.isNaN(amount)) {
            return;
        }

        try {
            bankController.withdraw(account, amount);
            boolean saved = persistBalance(account);
            boolean logged = saved && logTransaction(account, "WITHDRAWAL", amount);
            refresh();
            amountField.clear();
            if (saved && logged) {
                setStatus(String.format("Withdrew BWP %.2f (saved & logged to DB)", amount), true);
            } else if (saved) {
                setStatus(String.format("Withdrew BWP %.2f (balance saved, log failed)", amount), false);
            } else {
                setStatus(String.format("Withdrew BWP %.2f (check account_number in DB)", amount), false);
            }
        } catch (Exception e) {
            setStatus(e.getMessage(), false);
        }
    }

    @FXML
    private void handleInterest() {
        Account account = selectedAccount();
        if (account == null) {
            return;
        }

        try {
            double interest = bankController.calculateInterest(account);
            boolean saved = persistBalance(account);
            boolean logged = saved && logTransaction(account, "INTEREST", interest);
            refresh();
            if (saved && logged) {
                setStatus(String.format("Interest paid: BWP %.2f (saved & logged to DB)", interest), true);
            } else if (saved) {
                setStatus(String.format("Interest paid: BWP %.2f (balance saved, log failed)", interest), false);
            } else {
                setStatus(String.format("Interest paid: BWP %.2f (check account_number in DB)", interest), false);
            }
        } catch (IllegalArgumentException e) {
            setStatus(e.getMessage(), false);
        }
    }

    private void setStatus(String message, boolean success) {
        if (statusLabel == null) {
            return;
        }
        statusLabel.setStyle(
                "-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: "
                        + (success ? "#34D399;" : "#FB7185;"));
        statusLabel.setText(message);
    }

    private boolean logTransaction(Account account, String transactionType, double amount) {
        if (account == null || transactionDAO == null) {
            return false;
        }
        String accNum = account.getAccountNumber();
        if (accNum == null || accNum.trim().isEmpty()) {
            return false;
        }
        int txnId = transactionDAO.recordTransaction(accNum.trim(), transactionType, amount);
        return txnId > 0;
    }

    private List<Account> loadAccountsFromDatabase(Customer targetCustomer) {
        List<Account> loaded = new ArrayList<>();
        int customerId = extractCustomerId(targetCustomer);
        if (customerId <= 0) {
            return loaded;
        }

        List<String> lines = accountDAO.getAccountsByCustomer(customerId);
        for (String line : lines) {
            Matcher m = ACCOUNT_LINE_PATTERN.matcher(line.trim());
            if (!m.matches()) {
                continue;
            }

            String accNum = m.group(1).trim();
            if ("null".equalsIgnoreCase(accNum)) {
                accNum = "";
            }
            String accType = m.group(2).trim();
            double balance = Double.parseDouble(m.group(3).trim());
            String branch = m.group(4).trim();

            Account acc = buildAccountInstance(accType, accNum, balance, branch, targetCustomer);
            if (acc != null) {
                loaded.add(acc);
            }
        }
        return loaded;
    }

    private Account buildAccountInstance(String accType, String accNum, double balance, String branch, Customer owner) {
        String normalized = accType == null ? "" : accType.toLowerCase();
        if (normalized.contains("invest")) {
            return new InvestmentAccount(accNum, balance, branch, owner);
        }
        if (normalized.contains("cheque") || normalized.contains("check")) {
            return new ChequeAccount(
                    accNum,
                    balance,
                    branch,
                    owner,
                    owner.getFirstname() + " " + owner.getSurname() + " Ltd",
                    branch);
        }
        return new SavingsAccount(accNum, balance, branch, owner);
    }

    private String formatFriendlyType(Account acc) {
        String raw = bankController.getAccountType(acc);
        if (raw == null) {
            return "Account";
        }
        if (raw.endsWith("Account") && raw.length() > "Account".length()) {
            return raw.substring(0, raw.length() - "Account".length());
        }
        return raw;
    }

    private int extractCustomerId(Customer targetCustomer) {
        for (String getter : new String[]{"getCustomerId", "getCustomer_id", "getId"}) {
            try {
                Method m = targetCustomer.getClass().getMethod(getter);
                Object val = m.invoke(targetCustomer);
                if (val instanceof Number) {
                    return ((Number) val).intValue();
                }
            } catch (Exception ignored) {
            }
        }

        for (String fieldName : new String[]{"customerId", "customer_id", "id"}) {
            try {
                Field f = targetCustomer.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.getInt(targetCustomer);
            } catch (Exception ignored) {
            }
        }
        return -1;
    }

    private boolean persistBalance(Account account) {
        String accNum = account.getAccountNumber();
        if (accNum == null || accNum.trim().isEmpty()) {
            return false;
        }
        double updatedBalance = bankController.getBalance(account);
        return accountDAO.updateBalance(accNum.trim(), updatedBalance);
    }

    private Account selectedAccount() {
        if (activeAccount == null && !loadedAccounts.isEmpty()) {
            activeAccount = loadedAccounts.get(0);
        }
        if (activeAccount == null) {
            setStatus("Select an account first.", false);
        }
        return activeAccount;
    }

    private double readAmount() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) {
                setStatus("Enter an amount greater than zero.", false);
                return Double.NaN;
            }
            return amount;
        } catch (NumberFormatException e) {
            setStatus("Enter a valid amount, for example 250.50", false);
            return Double.NaN;
        }
    }

    private void refreshAccountsList(Account current) {
        if (accountsListView == null) {
            return;
        }
        if (loadedAccounts == null || loadedAccounts.isEmpty()) {
            accountsListView.setItems(FXCollections.observableArrayList("No accounts available."));
            return;
        }

        List<String> rows = new ArrayList<>();
        for (Account acc : loadedAccounts) {
            String accNum = acc.getAccountNumber();
            if (accNum == null || accNum.trim().isEmpty()) {
                accNum = "NO-ACCT-NUM";
            }
            String friendlyType = formatFriendlyType(acc);
            double bal = bankController.getBalance(acc);
            rows.add(String.format("%s  |  %s  |  Balance: BWP %.2f", accNum, friendlyType, bal));
        }

        syncingSelection = true;
        try {
            accountsListView.setItems(FXCollections.observableArrayList(rows));
            if (current != null) {
                int idx = loadedAccounts.indexOf(current);
                if (idx >= 0) {
                    accountsListView.getSelectionModel().select(idx);
                }
            }
        } finally {
            syncingSelection = false;
        }
    }

    private void refreshRecentTransactions(Account current) {
        if (recentTransactionsListView == null) {
            return;
        }
        if (current == null || transactionDAO == null) {
            recentTransactionsListView.setItems(FXCollections.observableArrayList("Select an account to view recent transactions."));
            return;
        }

        String accNum = current.getAccountNumber();
        if (accNum == null || accNum.trim().isEmpty()) {
            recentTransactionsListView.setItems(FXCollections.observableArrayList("No account number linked to transactions."));
            return;
        }

        List<String> history = transactionDAO.getTransactionsByAccount(accNum.trim());
        if (history == null || history.isEmpty()) {
            recentTransactionsListView.setItems(FXCollections.observableArrayList("No recent transactions for " + accNum.trim() + "."));
            return;
        }

        int limit = Math.min(MAX_RECENT_TRANSACTIONS, history.size());
        recentTransactionsListView.setItems(FXCollections.observableArrayList(history.subList(0, limit)));
    }

    private void refresh() {
        if (activeAccount == null) {
            typeLabel.setText("Account Type: -");
            balanceLabel.setText("Available Balance: -");
            refreshAccountsList(null);
            refreshRecentTransactions(null);
            return;
        }

        typeLabel.setText("Account Type: " + formatFriendlyType(activeAccount));
        balanceLabel.setText(
                String.format("Available Balance: BWP %.2f", bankController.getBalance(activeAccount)));
        refreshAccountsList(activeAccount);
        refreshRecentTransactions(activeAccount);
    }
}