package com.example.creditcore;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Employee {
    private final int id;
    private final String FIO;
    private final String position;
    private final String login;
    private final LocalDate jobDate;

    public Employee(int id, String fio, String position, String login, LocalDate jobDate) {
        this.id = id;
        this.FIO = fio;
        this.position = position;
        this.login = login;
        this.jobDate = jobDate;
    }

    public int getId() { return id; }
    public String getFIO() { return FIO; }
    public String getPosition() { return position; }
    public String getLogin() { return login; }
    public LocalDate getJobDate() { return jobDate; }

    public static List<Employee> findAll() throws SQLException {
        String sql = "SELECT * FROM Сотрудник";

        List<Employee> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Employee(
                        rs.getInt("Номер_сотрудника"),
                        rs.getString("ФИО"),
                        rs.getString("Должность"),
                        rs.getString("Логин"),
                        rs.getDate("Дата_трудоустройства").toLocalDate()
                ));
            }
        }
        return list;
    }
}
