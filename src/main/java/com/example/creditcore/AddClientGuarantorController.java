package com.example.creditcore;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.*;

public class AddClientGuarantorController {
    @FXML private TextField clientIdField;
    @FXML private TextField guarIdField;
    @FXML private Button cancelButton;

    @FXML
    private void onSave() {
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Добавить_поручителя_клиенту(?, ?, ?)}")) {

            cs.setInt(1, Integer.parseInt(clientIdField.getText().trim()));

            cs.setInt(2, Integer.parseInt(guarIdField.getText().trim()));
            cs.registerOutParameter(3, Types.VARCHAR);
            cs.execute();

            String error = cs.getString(3);
            if (error != null) {
                showError(error);
                return;
            }

            onCancel();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
