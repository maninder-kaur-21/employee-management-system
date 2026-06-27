package com.maninder.employeemanagement.util;

import com.maninder.employeemanagement.model.Employee;

public class ConsoleTableUtils {
    //--------------------------------------//
    //EMPLOYEE TABLE
    //--------------------------------------//
    public static void printEmployeeHeader() {
        System.out.println("------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-5s %-20s %-30s %-12s %-20s %-20s%n", "ID", "Name", "Email", "Salary", "Department", "Manager");
        System.out.println("------------------------------------------------------------------------------------------------------------");
    }

    public static void printEmployee(Employee employee) {
        // Print one employee row
        System.out.printf("%-5d %-20s %-30s %-12.2f %-20s %-20s%n", employee.getEmployeeId(), employee.getEmployeeName(), employee.getEmail(), employee.getSalary(), employee.getDepartmentName(), employee.getManagerName());
    }

    public static void printFooter(int totalEmployees) {
        System.out.println("------------------------------------------------------------------------------------------------------------");
        System.out.println("Total Employees: " + totalEmployees);
    }

    //--------------------------------------//
    //DEPARTMENT TABLE or MANAGER TABLE
    //--------------------------------------//
    public static void printTableHeader() {
        System.out.println("--------------------------------------");
        System.out.printf("%-5s %-20s%n", "ID", "Name");
        System.out.println("--------------------------------------");
    }

    public static void printTableRow(int id, String name) {
        // Print one row
        System.out.printf("%-5d %-20s%n", id, name);
    }

    public static void printTableFooter(String s, int totalRows) {
        System.out.println("--------------------------------------");
        System.out.println(s + totalRows);
    }
}
