package com.maninder.employeemanagement.model;

import java.math.BigDecimal;

public class Employee {
    private int employeeId;
    private String employeeName;
    private String email;
    private BigDecimal salary;
    private Integer departmentId;
    private String departmentName;
    private Integer managerId;
    private String managerName;

    public Employee() {
    }

    public Employee(int employeeId, String employeeName, String email, BigDecimal salary, Integer departmentId, String departmentName, Integer managerId, String managerName) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.email = email;
        this.salary = salary;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.managerId = managerId;
        this.managerName = managerName;
    }

    public Employee(int employeeId, String employeeName, String email) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.email = email;
    }

    @Override
    public String toString() {
        return "EmployeeID: " + employeeId +
                " ,  Name: " + employeeName +
                " , Email: " + email +
                " , Salary: " + salary +
                " , Manager Id: " + managerId +
                " , Manager: " + managerName +
                " , Department Id: " + departmentId +
                " , Department: " + departmentName;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Integer getManagerId() {
        return managerId;
    }

    public void setManagerId(Integer managerId) {
        this.managerId = managerId;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }
}
