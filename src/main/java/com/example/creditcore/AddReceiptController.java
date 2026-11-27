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

public class AddReceiptController {
    @FXML private TextField idReceiptField;;
    @FXML private DatePicker datePicker;
    @FXML private TextField amountField;
    @FXML private Button cancelButton;

    @FXML
    private void initialize() { datePicker.setValue(LocalDate.now()); }

    public void setIdReceipt(int idReceipt) {
        idReceiptField.setText(String.valueOf(idReceipt));
        idReceiptField.setEditable(false);
    }

    @FXML
    private void onSave() {
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Добавить_поступление(?, ?, ?, ?)}")) {

            cs.setInt(1, Integer.parseInt(idReceiptField.getText()));
            LocalDate date = datePicker.getValue();
            cs.setDate(2, java.sql.Date.valueOf(date));


            cs.setBigDecimal(3, new BigDecimal(amountField.getText()));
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
    private void onCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
