package com.example.creditcore;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class OperatorController {
    @FXML private TextField clientSearch;
    @FXML private TextField contSearch;
    @FXML private TextField grafSearch;
    @FXML private TextField recSearch;
    private final ObservableList<Client> clients = FXCollections.observableArrayList();
    private final ObservableList<CreditContract> contracts = FXCollections.observableArrayList();
    private final ObservableList<PaymentGrafic> grafics = FXCollections.observableArrayList();
    private final ObservableList<Receipt> receipts = FXCollections.observableArrayList();
    @FXML private ComboBox<String> clientSearchBy;
    @FXML private ComboBox<String> contSearchBy;
    @FXML private ComboBox<String> grafSearchBy;
    @FXML private ComboBox<String> recSearchBy;
    @FXML private CheckBox paymentCheck;
    @FXML private Label employeeInfo;

    //    ТАБЛИЦЫ
    // Клиент
    @FXML private TableView<Client> clientsTable;
    @FXML private TableColumn<Client, Integer> idColumn;
    @FXML private TableColumn<Client, String> fioColumn;
    @FXML private TableColumn<Client, String> passportColumn;
    @FXML private TableColumn<Client, String> contactColumn;
    @FXML private TableColumn<Client, LocalDate> dateColumn;
    @FXML private TableColumn<Client, String> statusColumn;
    // Кредитный контракт
    @FXML private TableView<CreditContract> contractsTable;
    @FXML private TableColumn<CreditContract, Integer> contIdColumn;
    @FXML private TableColumn<CreditContract, LocalDate> contBeginDateColumn;
    @FXML private TableColumn<CreditContract, String> contFIOIdColumn;
    @FXML private TableColumn<CreditContract, Integer> contRequestIdColumn;
    @FXML private TableColumn<CreditContract, BigDecimal> contAmountColumn;
    @FXML private TableColumn<CreditContract, BigDecimal> contPercentColumn;
    @FXML private TableColumn<CreditContract, String> contRepaymentScheduleColumn;
    @FXML private TableColumn<CreditContract, LocalDate> contEndDateColumnColumn;
    @FXML private TableColumn<CreditContract, String> contStatusColumnColumn;
    // График платежей
    @FXML private TableView<PaymentGrafic> graficTable;
    @FXML private TableColumn<PaymentGrafic, Integer> grafIdPaymentColumn;
    @FXML private TableColumn<PaymentGrafic, Integer> grafIdContractColumn;
    @FXML private TableColumn<PaymentGrafic, LocalDate> grafDatePlanColumn;
    @FXML private TableColumn<PaymentGrafic, BigDecimal> grafAmounPlanColumn;
    @FXML private TableColumn<PaymentGrafic, LocalDate> grafDateFactColumn;
    @FXML private TableColumn<PaymentGrafic, BigDecimal> grafAmounFactColumn;
    // Поступления
    @FXML private TableView<Receipt> receiptsTable;
    @FXML private TableColumn<Receipt, Integer> recIdReceiptsColumn;
    @FXML private TableColumn<Receipt, Integer> recIdPaymentColumn;
    @FXML private TableColumn<Receipt, LocalDate> reqDateColumn;
    @FXML private TableColumn<Receipt, BigDecimal> reqAmountColumn;

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        fioColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getFIO()));
        passportColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getPassport()));
        contactColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getContact()));
        dateColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getRegistrationDate()));
        statusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus()));

        contIdColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        contBeginDateColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getBeginDate()));
        contFIOIdColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFIO()));
        contRequestIdColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getRequestId()));
        contAmountColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAmount()));
        contPercentColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPercent()));
        contRepaymentScheduleColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getRepaymentSchedule()));
        contEndDateColumnColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEndDate()));
        contStatusColumnColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus()));

        grafIdPaymentColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getIdPayment()));
        grafIdContractColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getIdContract()));
        grafDatePlanColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDatePlan()));
        grafAmounPlanColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAmountPlan()));
        grafDateFactColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDateFact()));
        grafAmounFactColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAmountFact()));

        recIdReceiptsColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getIdReceipts()));
        recIdPaymentColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getIdPayment()));
        reqDateColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDate()));
        reqAmountColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAmount()));

        // ПОИСК В ТАБЛИЦАХ
        // КЛИЕНТ
        clientSearchBy.setItems(FXCollections.observableArrayList("ФИО", "Паспорт", "Контактные данные", "Статус"));
        clientSearchBy.setValue("ФИО");

        FilteredList<Client> filteredClients = new FilteredList<>(clients, c -> true);
        clientsTable.setItems(filteredClients);

        clientSearch.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim().toLowerCase();
            String by = clientSearchBy.getValue();

            filteredClients.setPredicate(client -> {
                if (text.isEmpty()) return true;

                return switch (by) {
                    case "ФИО" -> client.getFIO().toLowerCase().contains(text);
                    case "Паспорт" -> client.getPassport().toLowerCase().contains(text);
                    case "Контакт" -> client.getContact().toLowerCase().contains(text);
                    default -> client.getStatus().toLowerCase().contains(text);
                };
            });
        });

        // ДОГОВОР
        contSearchBy.setItems(FXCollections.observableArrayList("№ Заявки", "ФИО клиента", "Сумма", "Схема погашения", "Статус"));
        contSearchBy.setValue("№ Заявки");

        FilteredList<CreditContract> filteredCont = new FilteredList<>(contracts, c -> true);
        contractsTable.setItems(filteredCont);

        contSearch.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim().toLowerCase();
            String by = contSearchBy.getValue();

            filteredCont.setPredicate(contract -> {
                if (text.isEmpty()) return true;

                return switch (by) {
                    case "№ Заявки" -> String.valueOf(contract.getRequestId()).equals(text);
                    case "ФИО клиента" -> contract.getFIO().toLowerCase().contains(text);
                    case "Сумма" -> String.valueOf(contract.getAmount()).contains(text);
                    case "Схема погашения" -> String.valueOf(contract.getRepaymentSchedule()).contains(text);
                    default -> contract.getStatus().toLowerCase().contains(text);
                };
            });
        });

        // ГРАФИК
        grafSearchBy.setItems(FXCollections.observableArrayList("№ Договора"));
        grafSearchBy.setValue("№ Договора");

        FilteredList<PaymentGrafic> filteredGraf = new FilteredList<>(grafics, c -> true);
        graficTable.setItems(filteredGraf);

        grafSearch.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim().toLowerCase();
            String by = grafSearchBy.getValue();

            filteredGraf.setPredicate(grafic -> {
                if (text.isEmpty()) return true;

                return switch (by) {
                    case "№ Договора" -> String.valueOf(grafic.getIdContract()).equals(text);
                    default -> throw new IllegalStateException("Unexpected value: " + by);
                };
            });
        });

        paymentCheck.selectedProperty().addListener((obs, oldValue, newValue) -> {
            filteredGraf.setPredicate(grafic -> {
                if (newValue) return grafic.getDateFact() == null;
                return true;
            });
        });

        // ПОСТУПЛЕНИЯ
        recSearchBy.setItems(FXCollections.observableArrayList("№ Платежа", "Дата"));
        recSearchBy.setValue("№ Платежа");

        FilteredList<Receipt> filteredRec = new FilteredList<>(receipts, c -> true);
        receiptsTable.setItems(filteredRec);

        recSearch.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim().toLowerCase();
            String by = recSearchBy.getValue();

            filteredRec.setPredicate(receipt -> {
                if (text.isEmpty()) return true;

                return switch (by) {
                    case "№ Платежа" -> String.valueOf(receipt.getIdPayment()).equals(text);
                    default -> String.valueOf(receipt.getDate()).contains(text);
                };
            });
        });

        loadClients();
        loadContracts();
        loadGrafic();
        loadReceipts();

        employeeInfo.setText("(" + Session.getEmployeeId() + "): " + Session.getEmployeeFIO());
    }

    private void loadClients() {
        try {
            clients.setAll(Client.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Не удалось загрузить клиентов: " + e.getMessage()).showAndWait();
        }
    }

    private void loadContracts() {
        try {
            contracts.setAll(CreditContract.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Не удалось загрузить договоры: " + e.getMessage()).showAndWait();
        }
    }

    private void loadGrafic() {
        try {
            grafics.setAll(PaymentGrafic.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Не удалось загрузить график: " + e.getMessage()).showAndWait();
        }
    }

    private void loadReceipts() {
        try {
            receipts.setAll(Receipt.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Не удалось загрузить поступления: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void openAddReceipt() {
        PaymentGrafic selected = graficTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Выберите платеж в таблице").showAndWait();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("addReceipt-view.fxml"));
            Parent root = loader.load();

            AddReceiptController controller = loader.getController();
            controller.setIdReceipt(selected.getIdPayment());

            Stage stage = new Stage();
            stage.setTitle("Новое поступление");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> {
                loadReceipts();
                loadGrafic();
                loadContracts();
                loadClients();
            });
            stage.show();
        }
        catch(IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void exit() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) clientsTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();

            Session.clear();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
