package com.example.creditcore;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

public class AddRequestController {
    @FXML private TextField idClientField;
    @FXML private TextField FioClientField;
    @FXML private TextField employeeField;
    @FXML private DatePicker submitDatePicker;
    @FXML private TextField amountField;
    @FXML private TextField termField;
    @FXML private TextField purposeField;
    @FXML private Button cancelButton;

    // Вызывается из SpecialistController до показа окна: клиент, выбранный в таблице
    public void setClient(int clientId, String clientFio) {
        idClientField.setText(String.valueOf(clientId));
        FioClientField.setText(clientFio);
        idClientField.setEditable(false);
    }

    // Вызывается из SpecialistController до показа окна: сотрудник из сессии
    public void setEmployee(int employeeId) {
        employeeField.setText(String.valueOf(employeeId));
        employeeField.setEditable(false);
    }

    @FXML
    private void initialize() {
        submitDatePicker.setValue(LocalDate.now());
    }

    @FXML
    private void onSave() {
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Добавить_заявку(?, ?, ?, ?, ?, ?, ?)}")) {

            cs.setInt(1, Integer.parseInt(idClientField.getText()));

            LocalDate date = submitDatePicker.getValue();
            cs.setDate(2, java.sql.Date.valueOf(date));
            cs.setInt(3, Integer.parseInt(employeeField.getText()));

            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            if (amount.signum() <= 0) {
                showError("Сумма должны быть больше нуля");
                return;
            }
            cs.setBigDecimal(4, amount);

            int term = Integer.parseInt(termField.getText());
            if (term <= 0) {
                showError("Срок должны быть больше нуля");
                return;
            }
            cs.setInt(5, term);

            cs.setString(6, purposeField.getText());
            cs.registerOutParameter(7, Types.VARCHAR);
            cs.execute();

            String error = cs.getString(7);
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
    private void onCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}