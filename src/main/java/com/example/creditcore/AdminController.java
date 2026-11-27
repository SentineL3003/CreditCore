package com.example.creditcore;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class AdminController {

    @FXML private TableView<Employee> employeesTable;
    @FXML private TableColumn<Employee, Integer> idEmployeeColumn;
    @FXML private TableColumn<Employee, String> fioEmployeeColumn;
    @FXML private TableColumn<Employee, String> positionColumn;
    @FXML private TableColumn<Employee, String> loginColumn;
    @FXML private TableColumn<Employee, LocalDate> jobDateColumn;

    @FXML
    private void initialize() {
        idEmployeeColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        fioEmployeeColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFIO()));
        positionColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPosition()));
        loginColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getLogin()));
        jobDateColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getJobDate()));

        loadEmployees();
    }

    private void loadEmployees() {
        try {
            employeesTable.setItems(FXCollections.observableArrayList(Employee.findAll()));;
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Не удалось загрузить клиентов: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void openAddEmployee() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("addEmployee-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Добавление сотрудника");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> loadEmployees());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void deleteEmployee(){
        Employee selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Выберите сотрудника в таблице").showAndWait();
            return;
        }

        // Нельзя уволить самого себя
        if (selected.getId() == Session.getEmployeeId()) {
            new Alert(Alert.AlertType.WARNING, "Нельзя уволить самого себя").showAndWait();
            return;
        }

        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall("{call Уволить_сотрудника(?)}")) {

            cs.setInt(1, selected.getId());
            cs.execute();
            loadEmployees();

        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void exit() { Platform.exit(); }
}
