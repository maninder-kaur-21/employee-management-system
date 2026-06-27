package com.maninder.employeemanagement;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

import com.maninder.employeemanagement.constants.AppConstants;
import com.maninder.employeemanagement.dao.EmployeeDAO;
import com.maninder.employeemanagement.model.Employee;
import com.maninder.employeemanagement.util.DBUtils;
import com.maninder.employeemanagement.util.ConsoleTableUtils;
import com.maninder.employeemanagement.util.ConsoleDetailUtils;

public class EmployeeApp {

    private static void showEmployees(Connection con, EmployeeDAO dao) {
        try {
            List<Employee> employeeList = dao.getEmployees(con);
            if (!employeeList.isEmpty()) {
                printHeading("EMPLOYEE LIST");
                ConsoleTableUtils.printEmployeeHeader();

                for (Employee employee : employeeList) {
                    ConsoleTableUtils.printEmployee(employee);
                }

                ConsoleTableUtils.printFooter(employeeList.size());
            } else {
                System.out.println("No employees found.");
            }
        } catch (RuntimeException e) {
            System.out.println("Unable to fetch employees! ");
            System.err.println(e.getMessage());
        }
    }

    private static void showEmployeeById(Connection con, EmployeeDAO dao, Scanner sc) {
        try {
            int employeeId = readPositiveInt(sc, "Enter Employee ID: ");
            Employee emp = dao.getEmployeeById(con, employeeId);
            //to check if object has values or not? i.e. if employee for given id found or not
            if (emp == null) {
                System.out.println("No employee found with ID " + employeeId + ".");
            } else {
                printHeading("EMPLOYEE DETAILS");
                ConsoleDetailUtils.printEmployeeDetails(emp);
            }
        } catch (RuntimeException e) {
            System.out.println("Unable to fetch employees! " + e.getMessage());
        }
    }

    private static void addEmployee(Connection con, EmployeeDAO dao, Scanner sc) {
        try {
            printHeading("ADD EMPLOYEE");

            // --------------------------------
            // DEPARTMENT ID
            // --------------------------------

            //Department id selection
            boolean hasDepartments = false;
            Map<Integer, String> departments = new LinkedHashMap<>();
            try (PreparedStatement pst = con.prepareStatement("Select department_id, department_name from departments ORDER BY department_id"); ResultSet rs = pst.executeQuery();) {
                while (rs.next()) {
                    hasDepartments = true;
                    departments.put(rs.getInt("department_id"), rs.getString("department_name"));
                }
            }

            if (hasDepartments) {
                System.out.println("Available departments");
                ConsoleTableUtils.printTableHeader();
                for (var deptEntry : departments.entrySet()) {
                    ConsoleTableUtils.printTableRow(deptEntry.getKey(), deptEntry.getValue());
                }
                ConsoleTableUtils.printTableFooter("Total Departments: ", departments.size());
                // Department id input
                int departmentId = readDepartmentId(sc, departments);

                // --------------------------------
                // NAME
                // --------------------------------
                String employeeName = readName(sc, "Enter Employee Name: ");

                // --------------------------------
                // EMAIL
                // --------------------------------
                String email = readEmail(sc, "Enter Email: ");

                // --------------------------------
                // SALARY
                // --------------------------------
                BigDecimal salary = readSalary(sc, "Enter Salary: ");

                // --------------------------------
                // MANAGER ID
                // --------------------------------
                Map<Integer, String> managers = new LinkedHashMap<>();
                try (PreparedStatement pst = con.prepareStatement("Select employee_id, employee_name from employees"); ResultSet rsm = pst.executeQuery();) {
                    while (rsm.next()) {
                        managers.put(rsm.getInt("employee_id"), rsm.getString("employee_name"));
                    }
                }

                System.out.println("---- Available managers ----");
                ConsoleTableUtils.printTableHeader();
                for (var mangEntry : managers.entrySet()) {
                    ConsoleTableUtils.printTableRow(mangEntry.getKey(), mangEntry.getValue());
                }
                ConsoleTableUtils.printTableFooter("Total Managers: ", managers.size());

                Integer managerId = readManagerId(sc, managers);

                Employee emp = new Employee();
                emp.setEmployeeName(employeeName);
                emp.setEmail(email);
                emp.setSalary(salary);
                emp.setDepartmentId(departmentId);
                emp.setManagerId(managerId);

                int newAddedEmployeeId = dao.addEmployee(con, emp);
                if (newAddedEmployeeId > 0) {
                    System.out.println("\nEmployee added successfully.\n");
                    //By again querying db to fetch data of newly added record
                    Employee e = dao.getEmployeeById(con, newAddedEmployeeId);
                    ConsoleDetailUtils.printEmployeeDetails(e);
//                    System.out.println(e);

                    //If all data added to list already present, we can do following and avoid querying db again
                    //But this following 2nd approach my not work ideal here, as manager name and department name is retrieved using JOIN query in dao.getEmployeeById()
                    //emp.setEmployeeId(newAddedEmployeeId); //This update can be done directly from dao.addEmployee() as well if not here
                    //System.out.println(emp);
                } else {
                    System.out.println("Something went wrong! Unable to add employee.");
                }
            } else {
                System.out.println("No departments available yet to add employee details in.");
            }
        } catch (SQLException e) {
            System.out.println("SQL Error in Add new employee :" + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error in Add new employee :" + e.getMessage());
        }
    }

    private static void updateEmployee(Connection con, EmployeeDAO dao, Scanner sc) {
        printHeading("UPDATE EMPLOYEE");
        int employeeIdToBeUpdated = readPositiveInt(sc, "Enter Employee ID: ");

        try {
            Employee employee = dao.getEmployeeNameAndEmailById(con, employeeIdToBeUpdated);
            System.out.println("\nEmployee current details: ");
            ConsoleDetailUtils.printBasicEmployeeDetails(employee.getEmployeeId(), employee.getEmployeeName(), employee.getEmail());
        } catch (RuntimeException e) {
            System.out.println("Employee not found.");
            System.err.println(e.getMessage());
            return;
        }

        // --------------------------------
        // NAME
        // --------------------------------
        String employeeName = readName(sc, "\nEnter New Name: ");

        // --------------------------------
        // EMAIL
        // --------------------------------
        String email = readEmail(sc, "Enter New Email: ");

        Employee emp = new Employee(employeeIdToBeUpdated, employeeName, email);

        try {
            int updatedRecordCount = dao.updateEmployeeById(con, emp);
            if (updatedRecordCount == 0) {
                System.out.println("Employee not found.");
            } else {
                printHeading("UPDATE SUCCESSFUL");
                System.out.println("Employee details updated successfully.\n");
                System.out.println("Updated Details\n");
                System.out.printf(" %-20s  %-2s %-30s%n", "Name", ":", employeeName);
                System.out.printf(" %-20s  %-2s %-20s%n", "Email", ":", email);
            }
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void deleteEmployee(Connection con, EmployeeDAO dao, Scanner sc) {
        printHeading("DELETE EMPLOYEE");
        int employeeIdToBeDeleted = readPositiveInt(sc, "Enter Employee ID: ");

        try {
            Employee employee = dao.getEmployeeNameAndEmailById(con, employeeIdToBeDeleted);
            if (employee != null) {
                System.out.println("\nEmployee current details: ");
                ConsoleDetailUtils.printBasicEmployeeDetails(employee.getEmployeeId(), employee.getEmployeeName(), employee.getEmail());
            } else {
                System.out.println("Employee not found.");
                return;
            }

            System.out.println("\nAre you sure?");
            System.out.println("1. Yes");
            System.out.println("2. No");
            while (true) {
                int value = readPositiveInt(sc, "Choice : ");
                switch (value) {
                    case 1: {
                        int deletedRecordCount = dao.deleteEmployee(con, employeeIdToBeDeleted);
                        if (deletedRecordCount == 0) {
                            System.out.println("Employee not found.");
                        } else {
                            System.out.println("Employee deleted successfully.");
                        }
                        return;
                    }
                    case 2: {
                        System.out.println("Delete operation cancelled.");
                        return;
                    }
                    default: {
                        System.out.println("Invalid choice. Please enter a number between 1 or 2.");
                    }
                }
            }

        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private static int readPositiveInt(Scanner sc, String s) {
        return readPositiveInt(sc, s, "Value must be a valid integer. Enter again: ");
    }

    private static int readPositiveInt(Scanner sc, String s, String exceptionMessage) {
        System.out.println(s);
        int num = -1;
        while (true) {
            String n = sc.nextLine().trim();
            try {
                num = Integer.parseInt(n);

                if (num > 0) {
                    return num;
                }

                System.out.println("Value must be greater than 0. Enter a valid value: ");
            } catch (NumberFormatException e) {
                //To validate if there's very large number input or invalid input
                System.out.println(exceptionMessage);
            }
        }
    }

    private static String readName(Scanner sc, String title) {
        while (true) {

            System.out.print(title);
            String name = sc.nextLine().trim();

            if (name.matches("^[A-Za-z]+(?:\\s+[A-Za-z]+)*$") && name.length() >= 2) {
                return name;
            }

            System.out.println("Invalid name. Use only letters and spaces (minimum 2 characters).");
        }
    }

    private static String readEmail(Scanner sc, String title) {
        System.out.println(title);
        String email = "";

        while (true) {
            email = sc.nextLine();
            if (email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) break;
            System.out.println("Invalid email. Enter valid email address: ");
        }

        return email;
    }

    private static BigDecimal readSalary(Scanner sc, String title) {
        BigDecimal salary;

        while (true) {
            try {
                System.out.println(title);

                String sInput = sc.nextLine().trim();
                salary = new BigDecimal(sInput);

                //To validate salary value to allow upto max possible limit only
                if (salary.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Salary must be greater than 0.");
                    continue;
                }

                if (salary.compareTo(AppConstants.MAX_SALARY) > 0) {
                    System.out.println("Salary cannot exceed " + AppConstants.MAX_SALARY);
                    continue;
                }

                if (salary.scale() > AppConstants.SALARY_SCALE) {
                    System.out.println("Salary can have at most " + AppConstants.SALARY_SCALE + " decimal places.");
                    continue;
                }

                if (salary.precision() > AppConstants.SALARY_PRECISION) {
                    System.out.println("Salary exceeds allowed precision.");
                    continue;
                }

                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid salary.\n" + "Please enter a numeric value (e.g. 50000 or 50000.50).");
            }
        }
        return salary;
    }

    private static Integer readManagerId(Scanner sc, Map<Integer, String> managers) {
        System.out.println("\nChoose Manager ID from Available manager list or assign no manager by typing '' empty string. ");
        while (true) {
            String mId = sc.nextLine();
            if (mId.trim().isEmpty()) {
                return null;
            } else {
                try {
                    Integer id = Integer.parseInt(mId);
                    if (managers.containsKey(id)) {
                        return id;
                    }
                    System.out.println("Invalid Manager ID.\nChoose from above mentioned list or assign no manager by typing '' empty string.");
                } catch (NumberFormatException e) {
                    System.out.println("Invalid Manager ID.\nChoose from above mentioned list or assign no manager by typing '' empty string.");
                }
            }
        }
    }

    private static Integer readDepartmentId(Scanner sc, Map<Integer, String> departments) {
        System.out.println();
        while (true) {
            // Department id input
            try {
                int dID = readPositiveInt(sc, "Choose Department ID:");
                if (departments.containsKey(dID)) {
                    return dID;
                }
                System.out.println("Invalid Department ID. Choose from above mentioned list.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid Department ID. Choose from above mentioned list.");
            }
        }
    }

    private static void displayMenu() {
        System.out.println("========== Employee Management System ==========\n");
        System.out.println("1: View all employees");
        System.out.println("2: Search employee by ID");
        System.out.println("3: Add New Employee");
        System.out.println("4: Update employee name and email");
        System.out.println("5: Delete An Employee");
        System.out.println("6: Exit");
        System.out.println();
    }

    private static void waitForEnter(Scanner sc) {
        System.out.println("\n------------------------------------------------------------------");
        System.out.print("Enter to return to the Main Menu...");
        sc.nextLine();
    }

    private static void clearScreen() {
        for (int i = 0; i < 30; i++) {
            System.out.println();
        }
    }

    private static void printHeading(String title) {

        System.out.println("=========================================");
        System.out.println("        " + title);
        System.out.println("=========================================");
    }

    public static void main() {
        EmployeeDAO dao = new EmployeeDAO();

        try (Connection con = DBUtils.getConnection(); Scanner sc = new Scanner(System.in);) {

            boolean startEmployeeAction = true;

            while (startEmployeeAction) {
                //To take inputs from user
                displayMenu();
                int actionId = readPositiveInt(sc, "Enter your choice:", "Action Id should be number only, can't accept text values.\nRe-enter value for action you want to perform: ");
                System.out.println();
                switch (actionId) {
                    case 1: {
                        showEmployees(con, dao);
                        break;
                    }
                    case 2: {
                        showEmployeeById(con, dao, sc);
                        break;
                    }
                    case 3: {
                        addEmployee(con, dao, sc);
                        break;
                    }
                    case 4: {
                        updateEmployee(con, dao, sc);
                        break;
                    }
                    case 5: {
                        deleteEmployee(con, dao, sc);
                        break;
                    }
                    case 6: {
                        startEmployeeAction = false;
                        continue;
                    }
                    default:
                        System.out.println("Please enter valid action id!");
                }
                //To wait for user's confirmation to proceed to new operation
                waitForEnter(sc);
                //To clear screen
                clearScreen();
            }

        } catch (Exception e) {
            System.out.println("Error in connection" + e.getMessage());
        }

    }
}
