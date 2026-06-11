package com.distributedbank.view.javafxcontrollers;
import com.distributedbank.bank.controller.BankController;
import com.distributedbank.bank.model.Bank;
import com.distributedbank.bank.service.BankService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.Optional;

public class BankViewController {

    @FXML private TextField bankIdField;
    @FXML private TextField bankNameField;
    @FXML private TextField branchIdField;
    @FXML private TextArea outputArea;
    @FXML private Label statusLabel;

    private final BankController bankController =
            new BankController(new BankService());

    @FXML
    private void handleCreateBank() {
        try {
            String bankId = bankIdField.getText().trim();
            String name = bankNameField.getText().trim();

            if (bankId.isEmpty() || name.isEmpty()) {
                setError("Bank ID and Name are required.");
                return;
            }

            Bank bank = bankController.createBank(bankId, name);

            outputArea.setText(
                    "Bank Created Successfully\n" +
                    "ID: " + bank.getBankId() + "\n" +
                    "Name: " + bank.getName()
            );

            setSuccess("Bank created successfully.");
            bankNameField.clear();

        } catch (Exception e) {
            setError(e.getMessage());
        }
    }

    @FXML
    private void handleCreateBranch() {
        try {
            String bankId = bankIdField.getText().trim();
            String branchId = branchIdField.getText().trim();

            if (bankId.isEmpty() || branchId.isEmpty()) {
                setError("Bank ID and Branch ID are required.");
                return;
            }

            bankController.createBranch(bankId, branchId);

            outputArea.setText(
                    "Branch Created Successfully\n" +
                    "Bank ID: " + bankId + "\n" +
                    "Branch ID: " + branchId
            );

            setSuccess("Branch created successfully.");
            branchIdField.clear();

        } catch (Exception e) {
            setError(e.getMessage());
        }
    }

    @FXML
    private void handleGetBank() {
        try {
            String bankId = bankIdField.getText().trim();
            if (bankId.isEmpty()) {
                setError("Enter Bank Identifier.");
                return;
            }

            Optional<Bank> bankOpt = bankController.getBankByIdentifier(bankId);
            if (bankOpt.isEmpty()) {
                setError("Bank not found.");
                return;
            }

            Bank bank = bankOpt.get();
            outputArea.setText(
                    "Bank Details\n" +
                    "Identifier: " + bank.getBankId() + "\n" +
                    "Name: " + bank.getName()
            );

            setSuccess("Bank loaded.");

        } catch (Exception e) {
            setError(e.getMessage());
        }
    }

    @FXML
    private void handleListBanks() {
        List<Bank> banks = bankController.getAllBanks();
        if (banks.isEmpty()) {
            outputArea.setText("No banks found.");
            return;
        }

        StringBuilder sb = new StringBuilder("All Banks\n\n");
        for (Bank bank : banks) {
            sb.append("• ")
              .append(bank.getBankId())
              .append(" - ")
              .append(bank.getName())
              .append("\n");
        }

        outputArea.setText(sb.toString());
        setSuccess("Loaded all banks.");
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            URL fxml = getClass().getResource(
        "/com/distributedbank/view/fxml/MainMenu.fxml"
);
            Parent root = FXMLLoader.load(fxml);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Distributed Banking System");
        } catch (Exception e) {
            setError("Navigation failed.");
        }
    }

    private void setError(String msg) {
        statusLabel.setText("Error: " + msg);
        statusLabel.setStyle("-fx-text-fill: red;");
    }

    private void setSuccess(String msg) {
        statusLabel.setText(msg);
        statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
    }
}
