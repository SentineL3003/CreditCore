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

public class SpecialistController {
    @FXML private TextField clientSearch;
    @FXML private TextField guarSearch;
    @FXML private TextField cliGuarSearch;
    @FXML private TextField reqSearch;
    @FXML private TextField contSearch;
    @FXML private TextField grafSearch;
    private final ObservableList<Client> clients = FXCollections.observableArrayList();
    private final ObservableList<Guarantor> guarantors = FXCollections.observableArrayList();
    private final ObservableList<ClientGuarantor> clientGuarantors = FXCollections.observableArrayList();
    private final ObservableList<Request> requests = FXCollections.observableArrayList();
    private final ObservableList<CreditContract> contracts = FXCollections.observableArrayList();
    private final ObservableList<PaymentGrafic> grafics = FXCollections.observableArrayList();
    @FXML private ComboBox<String> clientSearchBy;
    @FXML private ComboBox<String> guarSearchBy;
    @FXML private ComboBox<String> cliGuarSearchBy;
    @FXML private ComboBox<String> reqSearchBy;
    @FXML private ComboBox<String> contSearchBy;
    @FXML private ComboBox<String> grafSearchBy;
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
    // Поручитель
    @FXML private TableView<Guarantor> guarantorsTable;
    @FXML private TableColumn<Guarantor, Integer> guarIdColumn;
    @FXML private TableColumn<Guarantor, String> guarFioColumn;
    @FXML private TableColumn<Guarantor, String> guarPassportColumn;
    @FXML private TableColumn<Guarantor, String> guarContactColumn;
    //Клиент/Поручитель
    @FXML private TableView<ClientGuarantor> cliGuarantorsTable;
    @FXML private TableColumn<ClientGuarantor, Integer> cliGuarIdCColumn;
    @FXML private TableColumn<ClientGuarantor, String> cliGuarFIOCColumn;
    @FXML private TableColumn<ClientGuarantor, Integer> cliGuarIdGColumn;
    @FXML private TableColumn<ClientGuarantor, String> cliGuarFIOGColumn;
    // Заявка
    @FXML private TableView<Request> requestsTable;
    @FXML private TableColumn<Request, Integer> reqIdColumn;
    @FXML private TableColumn<Request, LocalDate> reqDateColumn;
    @FXML private TableColumn<Request, Integer> reqClientColumn;
    @FXML private TableColumn<Request, Integer> reqEmployeeColumn;
    @FXML private TableColumn<Request, BigDecimal> reqAmountColumn;
    @FXML private TableColumn<Request, Integer> reqTermColumn;
    @FXML private TableColumn<Request, String> reqPurposeColumn;
    @FXML private TableColumn<Request, String> reqStatusColumn;
    // Кредитный контракт
    @FXML private TableView<CreditContract> contractsTable;
    @FXML private TableColumn<CreditContract, Integer> contIdColumn;
    @FXML private TableColumn<CreditContract, String> contFIOIdColumn;
    @FXML private TableColumn<CreditContract, LocalDate> contBeginDateColumn;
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

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        fioColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getFIO()));
        passportColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getPassport()));
        contactColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getContact()));
        dateColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getRegistrationDate()));
        statusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus()));

        guarIdColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        guarFioColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getFIO()));
        guarPassportColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getPassport()));
        guarContactColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getContact()));

        cliGuarIdCColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getClintID()));
        cliGuarFIOCColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getClintFIO()));
        cliGuarIdGColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getGuarantorID()));
        cliGuarFIOGColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getGuarantorFIO()));

        reqIdColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        reqDateColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDate()));
        reqClientColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getClientId()));
        reqEmployeeColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEmployeeId()));
        reqAmountColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAmount()));
        reqTermColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getTerm()));
        reqPurposeColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getPurpose()));
        reqStatusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus()));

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
                    case "Контактные данные" -> client.getContact().toLowerCase().contains(text);
                    default -> client.getStatus().toLowerCase().contains(text);
                };
            });
        });

        // ПОРУЧИТЕЛЬ
        guarSearchBy.setItems(FXCollections.observableArrayList("ФИО", "Паспорт", "Контактные данные"));
        guarSearchBy.setValue("ФИО");

        FilteredList<Guarantor> filteredGuar = new FilteredList<>(guarantors, c -> true);
        guarantorsTable.setItems(filteredGuar);

        guarSearch.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim().toLowerCase();
            String by = guarSearchBy.getValue();

            filteredGuar.setPredicate(guarantor -> {
                if (text.isEmpty()) return true;

                return switch (by) {
                    case "ФИО" -> guarantor.getFIO().toLowerCase().contains(text);
                    case "Паспорт" -> guarantor.getPassport().toLowerCase().contains(text);
                    default -> guarantor.getContact().toLowerCase().contains(text);
                };
            });
        });

        //КЛИЕНТ/ПОРУЧИТЕЛЬ
        cliGuarSearchBy.setItems(FXCollections.observableArrayList("ФИО Клиента", "ФИО Поручителя"));
        cliGuarSearchBy.setValue("ФИО Клиента");

        FilteredList<ClientGuarantor> filteredCliGuar = new FilteredList<>(clientGuarantors, c -> true);
        cliGuarantorsTable.setItems(filteredCliGuar);

        cliGuarSearch.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim().toLowerCase();
            String by = cliGuarSearchBy.getValue();

            filteredCliGuar.setPredicate(clientGuarantor -> {
                if (text.isEmpty()) return true;

                return switch (by) {
                    case "ФИО Клиента" -> clientGuarantor.getClintFIO().toLowerCase().contains(text);
                    default -> clientGuarantor.getGuarantorFIO().toLowerCase().contains(text);
                };
            });
        });

        // ЗАЯВКА
        reqSearchBy.setItems(FXCollections.observableArrayList("Клиент", "Сотрудник", "Дата подачи","Сумма", "Статус"));
        reqSearchBy.setValue("Клиент");

        FilteredList<Request> filteredReq = new FilteredList<>(requests, c -> true);
        requestsTable.setItems(filteredReq);

        reqSearch.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim().toLowerCase();
            String by = reqSearchBy.getValue();

            filteredReq.setPredicate(request -> {
                if (text.isEmpty()) return true;

                return switch (by) {
                    case "Клиент" -> String.valueOf(request.getClientId()).equals(text);
                    case "Сотрудник" -> String.valueOf(request.getEmployeeId()).equals(text);
                    case "Дата подачи" -> String.valueOf(request.getDate()).contains(text);
                    case "Сумма" -> String.valueOf(request.getAmount()).contains(text);
                    default -> request.getStatus().toLowerCase().contains(text);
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
                    case "№ Заявки" -> String.valueOf(contract.getRequestId()).contains(text);
                    case "ФИО клиента" -> contract.getFIO().toLowerCase().contains(text);
                    case "Сумма" -> String.valueOf(contract.getAmount()).contains(text);
                    case "Схема погашения" -> String.valueOf(contract.getRepaymentSchedule()).contains(text);
                    default -> contract.getStatus().toLowerCase().contains(text);
                };
            });
        });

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

        loadClients();
        loadGuarantors();
        loadClientGuarantors();
        loadRequests();
        loadContracts();
        loadGrafic();

        employeeInfo.setText("(" + Session.getEmployeeId() + "): " + Session.getEmployeeFIO());
    }

    private void loadClients() {
        try {
            clients.setAll(Client.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Не удалось загрузить клиентов: " + e.getMessage()).showAndWait();
        }
    }

    private void loadGuarantors() {
        try {
            guarantors.setAll(Guarantor.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Не удалось загрузить поручителей: " + e.getMessage()).showAndWait();
        }
    }

    private void loadClientGuarantors() {
        try {
            clientGuarantors.setAll(ClientGuarantor.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Не удалось загрузить клиент/поручитель: " + e.getMessage()).showAndWait();
        }
    }

    private void loadRequests() {
        try {
            requests.setAll(Request.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Не удалось загрузить заявки: " + e.getMessage()).showAndWait();
        }
    }

    private void loadContracts() {
        try {
            contracts.setAll(CreditContract.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Не удалось загрузить договоры: " + e.getMessage()).showAndWait();
        }
    }

    private void loadGrafic() {
        try {
            grafics.setAll(PaymentGrafic.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Не удалось загрузить график: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void openAddClient() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("addClient-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Новый клиент");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> loadClients());   // выполнится, когда окно закроется
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openAddGuarantor() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("addGuarantor-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Новый поручитель");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> loadGuarantors());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openAddClientGuarantor() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("addClientGuarantor-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Привязка клиента к поручителю");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> loadClientGuarantors());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openAddRequest() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Выберите клиента в таблице").showAndWait();
            return;
        }

        if ("Должник".equalsIgnoreCase(selected.getStatus())) {
            new Alert(Alert.AlertType.ERROR,
                    "Клиент со статусом «Должник» не может оформить заявку").showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("addRequest-view.fxml"));
            Parent root = loader.load();

            AddRequestController controller = loader.getController();
            controller.setClient(selected.getId(), selected.getFIO());

            Stage stage = new Stage();
            stage.setTitle("Новая заявка");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> {
                loadRequests();
                loadClients();
            });
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openChangeRequestStatus() {
        Request selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Выберите заявку в таблице").showAndWait();
            return;
        }

        if (!"На рассмотрении".equalsIgnoreCase(selected.getStatus())) {
            new Alert(Alert.AlertType.ERROR, "Изменять можно только заявку со статусом «На рассмотрении»").showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("changeRequest-view.fxml"));
            Parent root = loader.load();

            ChangeRequestController controller = loader.getController();
            controller.setRequest(selected);

            Stage stage = new Stage();
            stage.setTitle("Изменение статуса заявки");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> loadRequests());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openAddContract() {
        Request selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Выберите заявку в таблице").showAndWait();
            return;
        }

        try {
            if (CreditContract.existsByRequest(selected.getId())) {
                new Alert(Alert.AlertType.ERROR,
                        "По этой заявке договор уже заключён").showAndWait();
                return;
            }

            int active = Client.countActiveContracts(selected.getClientId());
            if (active >= 3) {
                new Alert(Alert.AlertType.ERROR,
                        "У клиента уже 3 действующих договора, оформить новый нельзя").showAndWait();
                return;
            }
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Не удалось проверить договоры клиента: " + e.getMessage()).showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("addContract-view.fxml"));
            Parent root = loader.load();

            AddContractController controller = loader.getController();
            controller.setContract(selected.getId(), selected.getAmount());

            Stage stage = new Stage();
            stage.setTitle("Новый договор");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> {
                loadContracts();
                loadClients();
                loadGrafic();
            });
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openChangeContract() {
        CreditContract selected = contractsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Выберите договор в таблице").showAndWait();
            return;
        }

        if ("Закрыт".equalsIgnoreCase(selected.getStatus())) {
            new Alert(Alert.AlertType.ERROR, "Изменять можно только действующий договор").showAndWait();
            return;
        }

        try {
            if (CreditContract.hasPayments(selected.getId())) {
                new Alert(Alert.AlertType.ERROR,
                        "По договору уже были платежи, изменение невозможно").showAndWait();
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("changeContract-view.fxml"));
            Parent root = loader.load();

            ChangeContractController controller = loader.getController();
            controller.setContract(selected);

            Stage stage = new Stage();
            stage.setTitle("Изменение договора");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> {
                loadContracts();
                loadGrafic();
            });
            stage.show();

        } catch (SQLException | IOException e) {
            new Alert(Alert.AlertType.ERROR, "Ошибка: " + e.getMessage()).showAndWait();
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
