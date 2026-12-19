package com.example.creditcore;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class ChangeRequestController {
    @FXML private TextField idRequestField;
    @FXML private TextField amountField;
    @FXML private TextField termField;
    @FXML private TextField purposeField;
    @FXML private ChoiceBox<String> statusChoiceBox;
    @FXML private Button cancelButton;

    @FXML
    private void initialize() {
        statusChoiceBox.getItems().addAll("На рассмотрении", "Одобрена", "Отклонена");
    }

    // Заполняет поля выбранной заявкой
    public void setRequest(Request request) {
        idRequestField.setText(String.valueOf(request.getId()));
        amountField.setText(request.getAmount().toPlainString());
        termField.setText(String.valueOf(request.getTerm()));
        purposeField.setText(request.getPurpose());
        statusChoiceBox.setValue(request.getStatus());

        idRequestField.setEditable(false);
    }

    @FXML
    private void onSave() {
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Изменить_заявку(?, ?, ?, ?, ?, ?)}")) {

            cs.setInt(1, Integer.parseInt(idRequestField.getText()));

            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            if (amount.signum() <= 0) {
                showError("Сумма должна быть больше нуля");
                return;
            }
            cs.setBigDecimal(2, amount);

            int term = Integer.parseInt(termField.getText().trim());
            if (term <= 0) {
                showError("Срок должен быть больше нуля");
                return;
            }
            cs.setInt(3, term);

            cs.setString(4, purposeField.getText());
            cs.setString(5, statusChoiceBox.getValue());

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
    private void onCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}