package com.example.creditcore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Заменить на представление
public class ClientGuarantor {
    private final int clintID;
    private final String clintFIO;
    private final int guarantorID;
    private final String guarantorFIO;

    public ClientGuarantor(int clintID, String clintFIO, int guarantorID, String guarantorFIO) {
        this.clintID = clintID;
        this.clintFIO = clintFIO;
        this.guarantorID = guarantorID;
        this.guarantorFIO = guarantorFIO;
    }

    public int getClintID() { return clintID; }
    public String getClintFIO() { return clintFIO; }
    public int getGuarantorID() { return guarantorID; }
    public String getGuarantorFIO() { return guarantorFIO; }

    public static List<ClientGuarantor> findAll() throws SQLException {
        String sql = "SELECT * FROM КлиентПоручитель";

        List<ClientGuarantor> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new ClientGuarantor(
                        rs.getInt("Номер_клиента"),
                        rs.getString("ФИО_Клиента"),
                        rs.getInt("Номер_поручителя"),
                        rs.getString("ФИО_поручителя")
                ));
            }
        }
        return list;
    }
}