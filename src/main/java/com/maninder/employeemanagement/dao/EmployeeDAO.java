package com.maninder.employeemanagement.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.maninder.employeemanagement.model.Employee;

public class EmployeeDAO {

    //TO GET LIST OF ALL EMPLOYEES
    public List<Employee> getEmployees(Connection con) {

        List<Employee> employeeList = new ArrayList<>();
        String query = "SELECT e.employee_id, e.employee_name, e.email, e.salary, m.employee_name as manager, m.employee_id as manager_id, d.department_name, e.department_id FROM employees e LEFT JOIN employees m ON e.manager_id = m.employee_id LEFT JOIN departments d ON e.department_id = d.department_id";

        try (PreparedStatement pst = con.prepareStatement(query); ResultSet rs = pst.executeQuery();) {
            while (rs.next()) {
                Employee emp = new Employee();
                emp.setEmployeeId(rs.getInt("employee_id"));
                emp.setEmployeeName(rs.getString("employee_name"));
                emp.setEmail(rs.getString("email"));
                emp.setSalary(rs.getBigDecimal("salary"));

                Integer deptId = rs.getObject("department_id", Integer.class);
                emp.setDepartmentId(deptId);
                emp.setDepartmentName(rs.getString("department_name"));

                emp.setManagerId(rs.getObject("manager_id", Integer.class));
                emp.setManagerName(rs.getString("manager"));
                employeeList.add(emp);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching employee records.", e);
        }

        return employeeList;
    }

    //TO GET EMPLOYEE DETAIL BY ID
    public Employee getEmployeeById(Connection con, int employeeId) {
        String query = "SELECT e.employee_name, e.email, e.salary, m.employee_id as manager_id, m.employee_name as manager, d.department_id, d.department_name FROM employees e LEFT JOIN employees m ON e.manager_id = m.employee_id LEFT JOIN departments d ON e.department_id = d.department_id WHERE e.employee_id = ?";


        try (PreparedStatement pst = con.prepareStatement(query);) {
            pst.setInt(1, employeeId);

            try (ResultSet rs = pst.executeQuery();) {
                if (rs.next()) {
                    Employee emp = new Employee();
                    emp.setEmployeeId(employeeId);
                    emp.setEmployeeName(rs.getString("employee_name"));
                    emp.setEmail(rs.getString("email"));
                    emp.setSalary(rs.getBigDecimal("salary"));
                    emp.setDepartmentId(rs.getObject("department_id", Integer.class));
                    emp.setDepartmentName(rs.getString("department_name"));
                    emp.setManagerId(rs.getObject("manager_id", Integer.class));
                    emp.setManagerName(rs.getString("manager"));

                    return emp;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching employee records!", e);
        }

        return null;
    }

    //TO GET EMPLOYEE NAME BY ID
    public Employee getEmployeeNameAndEmailById(Connection con, int employeeId) {
        String query = "SELECT employee_name, email FROM employees WHERE employee_id = ?";


        try (PreparedStatement pst = con.prepareStatement(query);) {
            pst.setInt(1, employeeId);

            try (ResultSet rs = pst.executeQuery();) {
                if (rs.next()) {
                    Employee emp = new Employee();
                    emp.setEmployeeId(employeeId);
                    emp.setEmployeeName(rs.getString("employee_name"));
                    emp.setEmail(rs.getString("email"));
                    return emp;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching employee records!", e);
        }

        return null;
    }

    //TO ADD NEW EMPLOYEE
    public int addEmployee(Connection con, Employee emp) {
        String q = """
                      INSERT INTO employees(employee_name, email, salary, department_id, manager_id) 
                      VALUES(?,?,?,?,?)
                """;
        try (PreparedStatement pst = con.prepareStatement(q, Statement.RETURN_GENERATED_KEYS);) {

            pst.setString(1, emp.getEmployeeName());
            pst.setString(2, emp.getEmail());
            pst.setBigDecimal(3, emp.getSalary());
            pst.setInt(4, emp.getDepartmentId());

            Integer managerId = emp.getManagerId();
            if (managerId == null) {
                pst.setNull(5, Types.INTEGER);
            } else {
                pst.setInt(5, managerId);
            }

            int noOfRecordsEffected = pst.executeUpdate();
            if (noOfRecordsEffected > 0) {
                try (ResultSet rs = pst.getGeneratedKeys();) {
                    if (rs.next()) {
                        // For rs.getInt(1): here 1 passed to getInt() because newly added record's id is mostly primary column in db and that's always 1st column
                        //inserted EmployeeId
                        emp.setEmployeeId(rs.getInt(1));
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error inserting employee data. " + e.getMessage());
        }

        return 0;
    }

    public int updateEmployeeById(Connection con, Employee emp) {
        String q = """
                UPDATE employees SET employee_name = ?, email = ? WHERE employee_id = ? 
                """;

        try (PreparedStatement pst = con.prepareStatement(q);) {

            pst.setString(1, emp.getEmployeeName());
            pst.setString(2, emp.getEmail());
            pst.setInt(3, emp.getEmployeeId());

            return pst.executeUpdate(); //will return updated Record Count
        } catch (SQLException e) {
            throw new RuntimeException("Error updating employee data.", e);
        }

    }

    public int deleteEmployee(Connection con, int employeeId) {
        String selectQuery = "SELECT manager_id FROM employees WHERE employee_id = ?";
        String updateQuery = "UPDATE employees SET manager_id = ? WHERE manager_id = ? ";
        String deleteQuery = "DELETE FROM employees WHERE employee_id = ? ";

        try {
            con.setAutoCommit(false);
            Integer deletedEmployeeManagerId = null;

            try (PreparedStatement selectStmt = con.prepareStatement(selectQuery);) {
                //If deleted employee is manager, then reset child/subordinate employee's manager id with deleted employee's manager id
                selectStmt.setInt(1, employeeId);

                //To fetch manager id of record to be deleted
                try (ResultSet rs = selectStmt.executeQuery();) {
                    if (rs.next()) {
                        deletedEmployeeManagerId = rs.getObject("manager_id", Integer.class);
                    } else {
                        con.rollback();
                        return 0;
                    }
                }
            }

            try (PreparedStatement updateStmt = con.prepareStatement(updateQuery);) {
                if (deletedEmployeeManagerId == null) {
                    updateStmt.setNull(1, Types.INTEGER);
                } else {
                    updateStmt.setInt(1, deletedEmployeeManagerId);
                }
                updateStmt.setInt(2, employeeId);
                updateStmt.executeUpdate();
            } // updateStmt will close automatically here

            int deletedRecordCount = 0;
            try (PreparedStatement deleteStmt = con.prepareStatement(deleteQuery);) {
                deleteStmt.setInt(1, employeeId);
                deletedRecordCount = deleteStmt.executeUpdate();
            } // deleteStmt closes automatically here

            con.commit();
            return deletedRecordCount;

        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException rollbackException) {
                e.addSuppressed(rollbackException);
            }
            throw new RuntimeException("Error deleting employee data.", e);
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
