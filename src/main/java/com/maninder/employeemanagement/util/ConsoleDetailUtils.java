package com.maninder.employeemanagement.util;

import com.maninder.employeemanagement.model.Employee;

public class ConsoleDetailUtils {
    public static void printEmployeeDetails(Employee employee) {
        System.out.printf("%-15s %-2s %-5d%n", "Employee ID", ":", employee.getEmployeeId());
        System.out.printf("%-15s %-2s %-30s%n", "Name", ":", employee.getEmployeeName());
        System.out.printf("%-15s %-2s %-20s%n", "Email", ":", employee.getEmail());
        System.out.printf("%-15s %-2s %-12s%n", "Salary", ":", employee.getSalary());
        System.out.printf("%-15s %-2s %-20s%n", "Department", ":", employee.getDepartmentName());
        System.out.printf("%-15s %-2s %-20s%n", "Manager", ":", employee.getManagerName());
    }

    public static void printBasicEmployeeDetails(int id, String name, String email) {
        System.out.printf("%-15s %-2s %-5d%n", "ID", ":", id);
        System.out.printf("%-15s %-2s %-30s%n", "Name", ":", name);
        System.out.printf("%-15s %-2s %-30s%n", "Email", ":", email);
    }
}
