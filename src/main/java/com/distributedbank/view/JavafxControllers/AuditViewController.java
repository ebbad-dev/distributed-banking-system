package com.distributedbank.view.javafxcontrollers;
import com.distributedbank.audit.controller.AuditController;
import com.distributedbank.audit.model.*; 
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

public class AuditViewController {

    @FXML private ComboBox<String> typeFilter;
    @FXML private TableView<AuditLog> logTable;
    @FXML private TableColumn<AuditLog, String> colId;
    @FXML private TableColumn<AuditLog, String> colTime;
    @FXML private TableColumn<AuditLog, String> colType;
    @FXML private TableColumn<AuditLog, String> colMessage;
    @FXML private Label statusLabel;
    @FXML private Button backBtn;

    private AuditController auditController;
    private ObservableList<AuditLog> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        this.auditController = new AuditController();

        // 1. ID Column (Verified: uses your model's getLogId)
        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLogId()));
        
        // 2. Type Column (Verified: uses instanceof because models lack getLogType)
        colType.setCellValueFactory(cell -> {
            AuditLog log = cell.getValue();
            if (log instanceof TransactionLog) return new SimpleStringProperty("TRANSACTION");
            if (log instanceof SecurityLog) return new SimpleStringProperty("SECURITY");
            if (log instanceof FailureLog) return new SimpleStringProperty("FAILURE");
            return new SimpleStringProperty("GENERAL");
        });
        
        // 3. Message Column (Verified: uses getMessage)
        colMessage.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMessage()));
        
        // 4. Timestamp Column (Verified: uses your model's getTimestamp)
        colTime.setCellValueFactory(cell -> {
            if (cell.getValue().getTimestamp() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return new SimpleStringProperty(sdf.format(cell.getValue().getTimestamp()));
            }
            return new SimpleStringProperty("N/A");
        });

        // Initialize Filter
        typeFilter.getItems().addAll("All", "TRANSACTION", "SECURITY", "FAILURE");
        typeFilter.setValue("All");
        
        typeFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));

        // Load Data
        handleRefresh();
    }

    @FXML
    private void handleRefresh() {
        statusLabel.setText("Refreshing logs...");
        
        new Thread(() -> {
            List<AuditLog> logs = auditController.getAllLogs();
            
            Platform.runLater(() -> {
                masterData.setAll(logs);
                logTable.setItems(masterData);
                applyFilter(typeFilter.getValue());
                statusLabel.setText("Ready. Loaded " + logs.size() + " events.");
            });
        }).start();
    }

    private void applyFilter(String filterType) {
        if (filterType == null || filterType.equalsIgnoreCase("All") || filterType.isEmpty()) {
            logTable.setItems(masterData);
        } else {
            FilteredList<AuditLog> filtered = new FilteredList<>(masterData, log -> {
                String currentType = "";
                if (log instanceof TransactionLog) currentType = "TRANSACTION";
                else if (log instanceof SecurityLog) currentType = "SECURITY";
                else if (log instanceof FailureLog) currentType = "FAILURE";
                
                return currentType.equalsIgnoreCase(filterType);
            });
            logTable.setItems(filtered);
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
        "/com/distributedbank/view/fxml/MainMenu.fxml"
));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error: Could not load Main Menu.");
        }
    }
}
