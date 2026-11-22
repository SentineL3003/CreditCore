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
    @FXML private Spinner<Integer> creditRatingSpinner;
    @FXML private ChoiceBox<String> statusChoiceBox;
    @FXML private Button cancelButton;

    @FXML
    private void onSave() {
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call dbo.Добавить_клиента(?, ?, ?, ?, ?, ?, ?)}")) {

            cs.setString(1, fullNameField.getText());
            cs.setString(2, passportField.getText());
            cs.setString(3, contactField.getText());

            LocalDate date = registrationDatePicker.getValue();
            cs.setDate(4, Date.valueOf(date));

            Integer rating = creditRatingSpinner.getValue();
            cs.setInt(5, rating);

            cs.setString(6, statusChoiceBox.getValue());

            cs.registerOutParameter(7, Types.VARCHAR);   // @Error, регистрируется ДО execute()
            cs.execute();

            String error = cs.getString(7);               // NULL, если ошибки не было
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
        statusChoiceBox.getItems().addAll("Подал заявку", "Активный", "Должник", "Неактивный");
        statusChoiceBox.setValue("Подал заявку");

        creditRatingSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 50, 1));
    }

    @FXML
    private void onCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
