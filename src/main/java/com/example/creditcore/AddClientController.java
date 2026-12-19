package com.example.creditcore;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class AddClientController {
    @FXML private TextField fullNameField;
    @FXML private TextField passportField;
    @FXML private TextField contactField;
    @FXML private DatePicker registrationDatePicker;
    @FXML private TextField statusField;
    @FXML private Button cancelButton;

    @FXML
    private void onSave() {
        if (fullNameField.getText().trim().isEmpty() || passportField.getText().trim().isEmpty() || contactField.getText().trim().isEmpty()) {
            showError("Заполните поля ФИО, паспортные данные и контактные данные");
            return;
        }
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Добавить_клиента(?, ?, ?, ?, ?, ?)}")) {

            cs.setString(1, fullNameField.getText());
            cs.setString(2, passportField.getText());
            cs.setString(3, contactField.getText());
            LocalDate date = registrationDatePicker.getValue();
            cs.setDate(4, Date.valueOf(date));

            cs.setString(5, statusField.getText());

            cs.registerOutParameter(6, Types.VARCHAR);
            cs.execute();

            String error = cs.getString(6);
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
    private void initialize() {
        registrationDatePicker.setValue(LocalDate.now());

        statusField.setEditable(false);
        statusField.setText("Неактивный");
    }

    @FXML
    private void onCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
