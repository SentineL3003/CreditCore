package com.example.creditcore;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Client {
    private final int id;
    private final String FIO;
    private final String passport;
    private final String contact;
    private final LocalDate registrationDate;
    private final String status;

    public Client(int id, String fio, String passport, String contact, LocalDate registrationDate, String status) {
        this.id = id;
        this.FIO = fio;
        this.passport = passport;
        this.contact = contact;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    public int getId() { return id; }
    public String getFIO() { return FIO; }
    public String getPassport() { return passport; }
    public String getContact() { return contact; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public final String getStatus() { return status; }

    // Получение всех клиентов из базы данных
    public static List<Client> findAll() throws SQLException {
        String sql = "SELECT * FROM Клиент";

        List<Client> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Client(
                        rs.getInt("Номер_клиента"),
                        rs.getString("ФИО"),
                        rs.getString("Паспортные_данные"),
                        rs.getString("Контактные_данные"),
                        rs.getDate("Дата_регистрации").toLocalDate(),
                        rs.getString("Статус_клиента")
                ));
            }
        }
        return list;
    }

    public static int countActiveContracts(int clientId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Кредитный_договор JOIN Заявка ON Заявка.Номер_заявки = Кредитный_договор.Номер_заявки " +
                "WHERE Номер_клиента = ? AND Кредитный_договор.Статус = 'Действует'";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }
}