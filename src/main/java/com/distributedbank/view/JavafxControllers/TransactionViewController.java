package com.distributedbank.view.javafxcontrollers;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.Account;
import com.distributedbank.common.Money;
import com.distributedbank.transaction.controller.TransactionController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.net.URL;

public class TransactionViewController {

    @FXML private TextField sourceAccountField;
    @FXML private TextField destAccountField;
    @FXML private TextField amountField;
    @FXML private TextField destBankField;
    @FXML private Label statusLabel;

    private final AccountDAO accountDAO = new AccountDAO(new CustomerDAO());
    private final TransactionController transactionController = new TransactionController(accountDAO);

    @FXML
    private void handleTransfer() {
        statusLabel.setText("Processing...");
        statusLabel.setStyle("-fx-text-fill: black;");

        try {
            String sourceId = sourceAccountField.getText().trim();
            String destId = destAccountField.getText().trim();
            String amountStr = amountField.getText().trim();
            String destBankId = destBankField.getText().trim();

            if (sourceId.isEmpty() || destId.isEmpty() || amountStr.isEmpty()) {
                statusLabel.setText("Error: Source, Destination, and Amount are required.");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            Account sourceAccount = accountDAO.findById(sourceId);
            Account destAccount = accountDAO.findById(destId);

            if (sourceAccount == null) {
                statusLabel.setText("Error: Source Account not found: " + sourceId);
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }
            if (destAccount == null) {
                statusLabel.setText("Error: Destination Account not found: " + destId);
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            BigDecimal amountValue;
            try {
                amountValue = new BigDecimal(amountStr);
                if (amountValue.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("Amount must be positive.");
                }
            } catch (NumberFormatException e) {
                statusLabel.setText("Error: Invalid amount format.");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            Money amount = new Money(amountValue, "USD");

            transactionController.transfer(sourceAccount, destAccount, amount, destBankId);

            statusLabel.setText("Success! Transaction Initiated.");
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

            sourceAccountField.clear();
            destAccountField.clear();
            amountField.clear();
            destBankField.clear();

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }
    @FXML
    private void handleBack(ActionEvent event) {
        try {
            URL fxmlLocation = getClass().getResource(
        "/com/distributedbank/view/fxml/MainMenu.fxml"
);
            if (fxmlLocation == null) fxmlLocation = getClass().getResource("/fxml/MainMenu.fxml");

            if (fxmlLocation == null) {
                statusLabel.setText("Error: Could not find MainMenu.fxml");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }
            Parent root = FXMLLoader.load(fxmlLocation);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Distributed Banking System");

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Navigation Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }
}
