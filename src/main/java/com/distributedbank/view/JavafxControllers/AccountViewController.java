package com.distributedbank.view.javafxcontrollers;
import com.distributedbank.account.controller.AccountController;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.*;
import com.distributedbank.common.Money;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class AccountViewController implements Initializable {

    // ===== DEPENDENCIES =====
    private AccountController accountController;
    private Account currentAccount; // Store currently loaded account

    // ===== SEARCH =====
    @FXML
    private TextField searchAccountIdField;

    // ===== CREATE ACCOUNT =====
    @FXML
    private TextField customerNameField;

    @FXML
    private TextField customerEmailField;

    @FXML
    private TextField customerPhoneField;

    @FXML
    private ComboBox<String> accountTypeComboBox;

    // ===== OPERATIONS =====
    @FXML
    private TextField amountField;

    // ===== ACCOUNT DETAILS =====
    @FXML
    private Label accountIdLabel;

    @FXML
    private Label accountTypeLabel;

    @FXML
    private Label customerNameLabel;

    @FXML
    private Label customerEmailLabel;

    @FXML
    private Label customerPhoneLabel;

    @FXML
    private Label balanceLabel;

    @FXML
    private Label accountStatusLabel;

    // ===== STATUS =====
    @FXML
    private Label statusLabel;

    // ===== INITIALIZE =====
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Initialize controller
        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO(customerDAO);
        accountController = new AccountController(accountDAO, customerDAO);

        // Populate account types - these should match your system
        accountTypeComboBox.getItems().addAll("SAVINGS", "CURRENT");
        accountTypeComboBox.getSelectionModel().selectFirst();

        setStatus("Ready");
    }

    // ===== ACTION HANDLERS =====

    @FXML
    private void handleSearchAccount() {
        String accountId = searchAccountIdField.getText();

        if (accountId == null || accountId.isBlank()) {
            setStatus("Please enter an Account ID to search.");
            return;
        }

        try {
            // Use actual AccountController
            Account account = accountController.getAccount(accountId);
            currentAccount = account;
            displayAccountDetails(account);
            setStatus("Account loaded successfully.");
        } catch (IllegalArgumentException e) {
            setStatus("Error: " + e.getMessage());
            clearAccountDetails();
        } catch (Exception e) {
            setStatus("Unexpected error: " + e.getMessage());
            clearAccountDetails();
        }
    }

    @FXML
    private void handleCreateAccount() {
        if (customerNameField.getText().isBlank()
                || customerEmailField.getText().isBlank()
                || customerPhoneField.getText().isBlank()) {
            setStatus("All fields are required to create an account.");
            return;
        }

        try {
            // Create customer
            Customer customer = new Customer(
                customerNameField.getText(),
                customerEmailField.getText(),
                "default_password_hash" // In real system, this would be properly hashed
            );
            customer.setPhoneNumber(customerPhoneField.getText());

            // Create account using AccountController
            String accountType = accountTypeComboBox.getValue();
            Account account = accountController.createAccount(
                customer.getId(),
                accountType,
                null, // branchId
                BigDecimal.ZERO // initial deposit
            );

            currentAccount = account;
            displayAccountDetails(account);
            clearCreateForm();
            setStatus("Account created successfully: " + account.getId());
        } catch (IllegalArgumentException e) {
            setStatus("Error: " + e.getMessage());
        } catch (Exception e) {
            setStatus("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeposit() {
        if (currentAccount == null) {
            setStatus("Please load an account first.");
            return;
        }

        if (amountField.getText().isBlank()) {
            setStatus("Please enter an amount.");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountField.getText());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                setStatus("Amount must be greater than zero.");
                return;
            }

            // Use AccountController to deposit
            accountController.deposit(
                currentAccount.getId(),
                amount,
                "USD"
            );

            // Reload account to show updated balance
            currentAccount = accountController.getAccount(currentAccount.getId());
            displayAccountDetails(currentAccount);
            amountField.clear();
            setStatus("Deposit successful.");
        } catch (NumberFormatException e) {
            setStatus("Invalid amount format.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            setStatus("Error: " + e.getMessage());
        } catch (Exception e) {
            setStatus("Unexpected error: " + e.getMessage());
        }
    }

    @FXML
    private void handleWithdraw() {
        if (currentAccount == null) {
            setStatus("Please load an account first.");
            return;
        }

        if (amountField.getText().isBlank()) {
            setStatus("Please enter an amount.");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountField.getText());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                setStatus("Amount must be greater than zero.");
                return;
            }

            // Use AccountController to withdraw
            accountController.withdraw(
                currentAccount.getId(),
                amount,
                "USD"
            );

            // Reload account to show updated balance
            currentAccount = accountController.getAccount(currentAccount.getId());
            displayAccountDetails(currentAccount);
            amountField.clear();
            setStatus("Withdrawal successful.");
        } catch (NumberFormatException e) {
            setStatus("Invalid amount format.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            setStatus("Error: " + e.getMessage());
        } catch (Exception e) {
            setStatus("Unexpected error: " + e.getMessage());
        }
    }

    @FXML
    private void handleFreezeAccount() {
        if (currentAccount == null) {
            setStatus("Please load an account first.");
            return;
        }

        try {
            accountController.freezeAccount(currentAccount.getId());
            currentAccount = accountController.getAccount(currentAccount.getId());
            displayAccountDetails(currentAccount);
            setStatus("Account has been frozen.");
        } catch (IllegalStateException e) {
            setStatus("Error: " + e.getMessage());
        } catch (Exception e) {
            setStatus("Unexpected error: " + e.getMessage());
        }
    }

    @FXML
    private void handleCloseAccount() {
        if (currentAccount == null) {
            setStatus("Please load an account first.");
            return;
        }

        try {
            accountController.closeAccount(currentAccount.getId());
            currentAccount = accountController.getAccount(currentAccount.getId());
            displayAccountDetails(currentAccount);
            setStatus("Account has been closed.");
        } catch (IllegalStateException e) {
            setStatus("Error: " + e.getMessage());
        } catch (Exception e) {
            setStatus("Unexpected error: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        if (currentAccount == null) {
            setStatus("No account loaded.");
            return;
        }

        try {
            currentAccount = accountController.getAccount(currentAccount.getId());
            displayAccountDetails(currentAccount);
            setStatus("Account details refreshed.");
        } catch (Exception e) {
            setStatus("Error refreshing: " + e.getMessage());
        }
    }

    // ===== HELPER METHODS =====

    private void displayAccountDetails(Account account) {
        accountIdLabel.setText(account.getId());
        
        // Display account type
        if (account instanceof SavingsAccount) {
            accountTypeLabel.setText("SAVINGS");
        } else if (account instanceof CurrentAccount) {
            accountTypeLabel.setText("CURRENT");
        } else {
            accountTypeLabel.setText("UNKNOWN");
        }

        // Display customer details
        Customer customer = account.getCustomer();
        if (customer != null) {
            customerNameLabel.setText(customer.getFullName());
            customerEmailLabel.setText(customer.getEmail() != null ? customer.getEmail() : "N/A");
            customerPhoneLabel.setText(customer.getPhoneNumber() != null ? customer.getPhoneNumber() : "N/A");
        } else {
            customerNameLabel.setText("N/A");
            customerEmailLabel.setText("N/A");
            customerPhoneLabel.setText("N/A");
        }

        // Display balance
        Money balance = account.getBalance();
        balanceLabel.setText(String.format("%s %.2f", 
            balance.getCurrency(), 
            balance.getAmountAsDouble()));

        // Display account state
        accountStatusLabel.setText(account.getState().name());
    }

    private void clearAccountDetails() {
        currentAccount = null;
        accountIdLabel.setText("--");
        accountTypeLabel.setText("--");
        customerNameLabel.setText("--");
        customerEmailLabel.setText("--");
        customerPhoneLabel.setText("--");
        balanceLabel.setText("--");
        accountStatusLabel.setText("--");
    }

    private void clearCreateForm() {
        customerNameField.clear();
        customerEmailField.clear();
        customerPhoneField.clear();
    }

    private void setStatus(String message) {
        statusLabel.setText(message + "  (" + getCurrentTime() + ")");
    }

    private String getCurrentTime() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

@FXML
private void handleBackToMenu() {
    try {
        Parent root = FXMLLoader.load(
            getClass().getResource("/com/distributedbank/view/fxml/MainMenu.fxml")
        );
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Distributed Banking System");
    } catch (Exception e) {
        setStatus("Navigation failed: " + e.getMessage());
        e.printStackTrace();
    }
}
}
