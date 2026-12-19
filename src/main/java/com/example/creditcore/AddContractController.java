package com.example.creditcore;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class AddContractController {
    @FXML private TextField requestField;
    @FXML private DatePicker beginDatePicker;
    @FXML private TextField amountField;
    @FXML private TextField percentField;
    @FXML private ChoiceBox<String> repaymentScheduleBox;
    @FXML private DatePicker endDatePicker;
    @FXML private Button cancelButton;

    @FXML
    private void initialize() {
        repaymentScheduleBox.getItems().addAll("Аннуитетная", "Дифференцированная");
        beginDatePicker.setValue(LocalDate.now());
    }

    public void setContract(int requestId, BigDecimal amount) {
        requestField.setText(String.valueOf(requestId));
        requestField.setEditable(false);
        amountField.setText(amount.toPlainString());
    }

    @FXML
    private void onSave() {
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Заключить_договор(?, ?, ?, ?, ?, ?, ?)}")) {

            LocalDate beginDate = beginDatePicker.getValue();
            cs.setDate(1, java.sql.Date.valueOf(beginDate));
            cs.setInt(2, Integer.parseInt(requestField.getText().trim()));

            BigDecimal amount = null;
            String amountText = amountField.getText().trim();

            if (!amountText.isEmpty()) {
                amount = new BigDecimal(amountText);
                if (amount.signum() < 0) {
                    showError("Сумма не может быть отрицательной");
                    return;
                }
            }
            if (amount == null) cs.setNull(3, Types.DECIMAL);
            else
                cs.setBigDecimal(3, amount);

            BigDecimal percent = new BigDecimal(percentField.getText().trim());
            if (percent.signum() <= 0) {
                showError("Проценты должны быть больше нуля");
                return;
            }
            cs.setBigDecimal(4, percent);
            cs.setString(5, repaymentScheduleBox.getValue());

            LocalDate endDate = endDatePicker.getValue();
            if (endDate == null) {
                showError("Введите дату окончания");
                return;
            }
            cs.setDate(6, java.sql.Date.valueOf(endDate));

            cs.registerOutParameter(7, Types.VARCHAR);
            cs.execute();

            String error = cs.getString(7);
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
