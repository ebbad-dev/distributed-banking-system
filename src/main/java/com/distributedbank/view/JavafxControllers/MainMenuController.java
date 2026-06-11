package com.distributedbank.view.javafxcontrollers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.Parent;

import java.io.IOException;

/**
 * Main Menu Controller for Distributed Banking System
 * Handles navigation from main menu to different modules
 *
 * @author Ahmad Hassan
 * @version 1.0
 */
public class MainMenuController {

    // Constants for window dimensions
    private static final double WINDOW_WIDTH = 800.0;
    private static final double WINDOW_HEIGHT = 600.0;

    // FXML file paths
    private static final String BANK_MANAGEMENT_FXML = "/com/distributedbank/view/fxml/BankView.fxml";
    private static final String ACCOUNT_MANAGEMENT_FXML = "/com/distributedbank/view/fxml/AccountView.fxml";
    private static final String TRANSACTIONS_FXML = "/com/distributedbank/view/fxml/TransactionView.fxml";
    private static final String AUDIT_LOGS_FXML = "/com/distributedbank/view/fxml/AuditView.fxml";

    /**
     * Handle Bank Management button click
     * Opens Bank Management screen
     *
     * @param event ActionEvent from button click
     */
    @FXML
    private void handleBankManagement(ActionEvent event) {
        System.out.println("[NAVIGATION] Bank Management clicked");
        navigateToScreen(event, BANK_MANAGEMENT_FXML, "Bank Management - Distributed Banking System");
    }

    /**
     * Handle Account Management button click
     * Opens Account Management screen
     *
     * @param event ActionEvent from button click
     */
    @FXML
    private void handleAccountManagement(ActionEvent event) {
        System.out.println("[NAVIGATION] Account Management clicked");
        navigateToScreen(event, ACCOUNT_MANAGEMENT_FXML, "Account Management - Distributed Banking System");
    }

    /**
     * Handle Transactions button click
     * Opens Transaction screen
     *
     * @param event ActionEvent from button click
     */
    @FXML
    private void handleTransactions(ActionEvent event) {
        System.out.println("[NAVIGATION] Transactions clicked");
        navigateToScreen(event, TRANSACTIONS_FXML, "Transactions - Distributed Banking System");
    }

    /**
     * Handle Audit Logs button click
     * Opens Audit Logs screen
     *
     * @param event ActionEvent from button click
     */
    @FXML
    private void handleAuditLogs(ActionEvent event) {
        System.out.println("[NAVIGATION] Audit Logs clicked");
        navigateToScreen(event, AUDIT_LOGS_FXML, "Audit Logs - Distributed Banking System");
    }

    /**
     * Generic navigation method to load FXML and switch screens
     * Eliminates code duplication
     *
     * @param event ActionEvent from button click
     * @param fxmlPath Path to FXML file
     * @param title Window title
     */
    private void navigateToScreen(ActionEvent event, String fxmlPath, String title) {
    try {
        // Load FXML
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(fxmlPath)
        );
        Parent root = loader.load();

        // Create scene
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

        // Get current stage from the button/menu click
        Stage stage = (Stage) ((Node) event.getSource())
                .getScene()
                .getWindow();

        // Apply scene and title
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();

        System.out.println("[NAVIGATION] Loaded: " + title);

    } catch (IOException e) {
        e.printStackTrace();
        showError(
                "Navigation Error",
                "Could not load screen:\n" + title +
                "\nFXML Path:\n" + fxmlPath +
                "\n\n" + e.getMessage()
        );
    }
}

    /**
     * Show error dialog
     *
     * @param title Dialog title
     * @param message Error message
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.setResizable(true);
        alert.getDialogPane().setPrefWidth(400);
        alert.showAndWait();
    }

    /**
     * Show information dialog
     *
     * @param title Dialog title
     * @param message Information message
     */
    private void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.setResizable(true);
        alert.getDialogPane().setPrefWidth(400);
        alert.showAndWait();
    }

    /**
     * Show confirmation dialog
     *
     * @param title Dialog title
     * @param message Confirmation message
     * @return true if user confirmed, false otherwise
     */
    private boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.setResizable(true);
        alert.getDialogPane().setPrefWidth(400);
        return alert.showAndWait().filter(response -> response == javafx.scene.control.ButtonType.OK).isPresent();
    }

    /**
     * Initialize method
     * Called automatically after FXML is loaded
     * Can be used for initial setup if needed
     */
    @FXML
    private void initialize() {
        System.out.println("[CONTROLLER] Main Menu Controller initialized");
        System.out.println("[CONTROLLER] System ready for navigation");
    }
}