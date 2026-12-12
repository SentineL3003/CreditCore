package com.example.creditcore;

public class Session {
    private static int employeeId;
    private static String employeeFIO;
    private static String position;

    public static void start(int id, String name, String pos) {
        employeeId = id; employeeFIO = name; position = pos;
    }

    public static int getEmployeeId() { return employeeId; }
    public static String getEmployeeFIO() { return employeeFIO; }
    public static String getPosition() { return position; }

    public static void clear() {
        employeeId = 0;
        employeeFIO = null;
        position = null;
    }
}