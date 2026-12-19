package com.example.creditcore;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class AddGuarantorController {
    @FXML private TextField fullNameField;
    @FXML private TextField passportField;
    @FXML private TextField contactField;
    @FXML private Button cancelButton;

    @FXML
    private void onSave() {
        if (fullNameField.getText().trim().isEmpty() || passportField.getText().trim().isEmpty() || contactField.getText().trim().isEmpty()) {
            showError("Заполните поля ФИО, паспортные данные и контактные данные");
            return;
        }
        try (Connection conn = Database.getConnection();
            CallableStatement cs = conn.prepareCall("{call dbo.Добавить_поручителя(?, ?, ?, ?)}")) {

            cs.setString(1, fullNameField.getText());
            cs.setString(2, passportField.getText());
            cs.setString(3, contactField.getText());
            cs.registerOutParameter(4, Types.VARCHAR);
            cs.execute();

            String error = cs.getString(4);
            if (error != null) {
                showError(error);
                return;
            }
            onCancel();
        }

        catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onCancel() { ((Stage) cancelButton.getScene().getWindow()).close(); }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
