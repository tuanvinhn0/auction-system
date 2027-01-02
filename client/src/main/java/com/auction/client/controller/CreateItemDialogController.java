package com.auction.client.controller;

import com.auction.client.Client;
import com.auction.client.MainApp;
import com.auction.client.MoneyFormatter;
import com.auction.model.Item;
import com.auction.client.ui.DialogStyleUtil;
import com.auction.client.ui.MoneyInputFormatter;
import com.auction.network.dto.CreateItemRequest;
import com.auction.network.dto.CreateItemResponse;
import com.auction.network.dto.ErrorResponse;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CreateItemDialogController {

    private static final int TIMEOUT_SECONDS = 10;

    @FXML private TextField itemNameField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField priceField;
    @FXML private TextArea descriptionArea;
    @FXML private Label errorLabel;

    private Client client;
    private Runnable onSuccessCallback;

    @FXML
    public void initialize() {
        client = MainApp.getGlobalClient();

        if (categoryComboBox != null) {
            categoryComboBox.getItems().addAll("ELECTRONICS", "VEHICLE", "ART");
            categoryComboBox.setValue("ELECTRONICS");
        }
        MoneyInputFormatter.install(priceField);
    }

    public void setOnSuccessCallback(Runnable callback) {
        this.onSuccessCallback = callback;
    }

    @FXML
    private void handleSubmit(ActionEvent event) {
        String name = itemNameField.getText().trim();
        String category = categoryComboBox.getValue();
        String description = descriptionArea.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty()) {
            errorLabel.setText("Please enter an item name!");
            return;
        }
        if (category == null || category.isEmpty()) {
            errorLabel.setText("Please select an item category!");
            return;
        }
        if (priceText.isEmpty()) {
            errorLabel.setText("Please enter a starting price!");
            return;
        }

        try {
            double price = MoneyFormatter.parseUsd(priceText);
            if (price <= 0) {
                errorLabel.setText("Starting price must be greater than 0!");
                return;
            }

            if (client == null || !client.isConnected()) {
                errorLabel.setText("Server connection error!");
                return;
            }

            CreateItemRequest request = new CreateItemRequest(category, name, description, price);
            client.sendRequestWithTimeout(request, response -> {
                Platform.runLater(() -> handleCreateItemResponse(response));
            }, TIMEOUT_SECONDS);
        } catch (NumberFormatException e) {
            errorLabel.setText("Price must be a valid number!");
        }
    }

    private void handleCreateItemResponse(Object response) {
        if (response instanceof CreateItemResponse createItemResponse) {
            Item item = createItemResponse.item();
            MainApp.cacheItem(item);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            DialogStyleUtil.styleAlert(alert);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText("Item created successfully! ID: " + item.getId());
            alert.showAndWait();

            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }
            closeDialog();
        } else if (response instanceof ErrorResponse error) {
            errorLabel.setText(formatServerError(error.message()));
        } else {
            errorLabel.setText("Invalid create-item response!");
        }
    }

    private static String formatServerError(String message) {
        if (message == null || message.isBlank()) {
            return "Error: Unknown error";
        }
        String cleaned = message.trim()
                .replaceFirst("(?i)^(validation\\s+error|error)\\s*:\\s*", "");
        return "Error: " + cleaned;
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) itemNameField.getScene().getWindow();
        stage.close();
    }
}
