package com.example.creditcore;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class ChangeContractController {
    @FXML private TextField idContractField;
    @FXML private TextField amountField;
    @FXML private TextField percentField;
    @FXML private ChoiceBox<String> repaymentScheduleBox;
    @FXML private DatePicker endDatePicker;
    @FXML private Button cancelButton;

    @FXML
    private void initialize() {
        repaymentScheduleBox.getItems().addAll("Аннуитетная", "Дифференцированная");
    }

    public void setContract(CreditContract c) {
        idContractField.setText(String.valueOf(c.getId()));
        idContractField.setEditable(false);
        amountField.setText(c.getAmount().toPlainString());
        percentField.setText(c.getPercent().toPlainString());
        repaymentScheduleBox.setValue(c.getRepaymentSchedule());
        endDatePicker.setValue(c.getEndDate());
    }

    @FXML
    private void onSave() {
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Изменить_договор(?, ?, ?, ?, ?, ?)}")) {

            cs.setInt(1, Integer.parseInt(idContractField.getText().trim()));

            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            if (amount.signum() <= 0) {
                showError("Сумма должна быть больше нуля");
                return;
            }
            cs.setBigDecimal(2, amount);

            BigDecimal percent = new BigDecimal(percentField.getText().trim());
            if (percent.signum() <= 0) {
                showError("Проценты должны быть больше нуля");
                return;
            }
            cs.setBigDecimal(3, percent);
            cs.setString(4, repaymentScheduleBox.getValue());

            if (endDatePicker.getValue() == null) {
                showError("Введите дату окончания");
                return;
            }
            cs.setDate(5, java.sql.Date.valueOf(endDatePicker.getValue()));

            cs.registerOutParameter(6, Types.VARCHAR);
            cs.execute();

            String error = cs.getString(6);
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