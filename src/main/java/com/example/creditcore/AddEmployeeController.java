package com.example.creditcore;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

public class AddEmployeeController {
    @FXML private TextField fioField;
    @FXML private ChoiceBox<String> positionChoiceBox;
    @FXML private TextField loginField;
    @FXML private DatePicker jobDatePicker;
    @FXML private Button cancelButton;

    @FXML
    private void initialize() {
        positionChoiceBox.getItems().addAll("Кредитный специалист", "Оператор по платежам");
        jobDatePicker.setValue(LocalDate.now());
    }

    @FXML
    private void onSave() {
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Добавить_сотрудника(?, ?, ?, ?, ?)}")) {

            cs.setString(1, fioField.getText());
            cs.setString(2, positionChoiceBox.getValue());
            cs.setString(3, loginField.getText());

            LocalDate date = jobDatePicker.getValue();
            cs.setDate(4, java.sql.Date.valueOf(date));

            cs.registerOutParameter(5, Types.VARCHAR);
            cs.execute();

            String error = cs.getString(5);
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
