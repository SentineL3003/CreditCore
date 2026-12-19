package com.example.creditcore;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CreditContract {
    private final int id;
    private final LocalDate beginDate;
    private final String FIO;
    private final int requestId;
    private final BigDecimal amount;
    private final BigDecimal percent;
    private final String repaymentSchedule;
    private final LocalDate endDate;
    private final String status;

    public CreditContract(int id, LocalDate beginDate, String fio, int requestId, BigDecimal amount,
                          BigDecimal percent, String repaymentSchedule, LocalDate endDate, String status) {
        this.id = id;
        this.beginDate = beginDate;
        this.FIO = fio;
        this.requestId = requestId;
        this.amount = amount;
        this.percent = percent;
        this.repaymentSchedule = repaymentSchedule;
        this.endDate = endDate;
        this.status = status;
    }

    public int getId() { return id; }
    public LocalDate getBeginDate() { return beginDate; }
    public String getFIO() { return FIO; }
    public int getRequestId() { return requestId; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getPercent() { return percent; }
    public String getRepaymentSchedule() { return repaymentSchedule; }
    public LocalDate getEndDate() { return endDate; }
    public String getStatus() { return status; }

    public static List<CreditContract> findAll() throws SQLException {
        String sql = "SELECT * FROM КредитныйДоговор";
        List<CreditContract> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new CreditContract(
                        rs.getInt("Код_договора"),
                        rs.getDate("Дата_заключения").toLocalDate(),
                        rs.getString("ФИО_Клиента"),
                        rs.getInt("Номер_заявки"),
                        rs.getBigDecimal("Сумма_выдачи"),
                        rs.getBigDecimal("Процентная_ставка"),
                        rs.getString("Схема_погашения"),
                        rs.getDate("Дата_окончания").toLocalDate(),
                        rs.getString("Статус")));
            }
        }
        return list;
    }

    public static boolean existsByRequest(int requestId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM КредитныйДоговор WHERE Номер_заявки = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public static boolean hasPayments(int contractId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM График_платежей WHERE Код_договора = ? AND Дата_фактическая IS NOT NULL";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contractId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}