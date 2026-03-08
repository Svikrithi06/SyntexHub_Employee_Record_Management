import java.util.*;
import java.util.stream.Collectors;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

// Employee Class
class Employee {
    private int id;
    private String name;
    private String department;
    private double salary;
    private String email;

    public Employee(int id, String name, String department, double salary, String email) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
        this.email = email;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return id == employee.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %-15s | Dept: %-10s | Salary: $%-10.2f | Email: %-20s",
                id, name, department, salary, email);
    }
}

// Main Management System
public class EmployeeManagementSystem {
    // Primary storage - HashMap for O(1) access by ID
    private Map<Integer, Employee> employeeMap;
    
    // For maintaining insertion order and iteration
    private List<Employee> employeeList;
    
    // For unique department tracking
    private Set<String> departments;
    
    // For quick lookup by department
    private Map<String, List<Employee>> departmentWiseEmployees;
    
    // For email uniqueness validation
    private Set<String> emailSet;
    
    // Email validation pattern
    private static final String EMAIL_PATTERN = 
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);

    public EmployeeManagementSystem() {
        this.employeeMap = new HashMap<>();
        this.employeeList = new ArrayList<>();
        this.departments = new HashSet<>();
        this.departmentWiseEmployees = new HashMap<>();
        this.emailSet = new HashSet<>();
    }

    // Validate email format
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    // Add employee
    public boolean addEmployee(Employee employee) {
        // Validate duplicate ID
        if (employeeMap.containsKey(employee.getId())) {
            System.out.println("❌ Employee with ID " + employee.getId() + " already exists!");
            return false;
        }
        
        // Validate email format
        if (!isValidEmail(employee.getEmail())) {
            System.out.println("❌ Invalid email format! Email must be in format: username@domain.extension");
            return false;
        }
        
        // Validate duplicate email
        if (emailSet.contains(employee.getEmail())) {
            System.out.println("❌ Employee with email " + employee.getEmail() + " already exists!");
            return false;
        }

        // Add to all collections
        employeeMap.put(employee.getId(), employee);
        employeeList.add(employee);
        departments.add(employee.getDepartment());
        emailSet.add(employee.getEmail());
        
        // Add to department-wise map
        departmentWiseEmployees
            .computeIfAbsent(employee.getDepartment(), k -> new ArrayList<>())
            .add(employee);
        
        System.out.println("✅ Employee added successfully: " + employee.getName());
        return true;
    }

    // Get employee by ID
    public Employee getEmployee(int id) {
        return employeeMap.get(id);
    }

    // Update employee
    public boolean updateEmployee(int id, String name, String department, Double salary, String email) {
        Employee employee = employeeMap.get(id);
        if (employee == null) {
            System.out.println("❌ Employee not found with ID: " + id);
            return false;
        }

        String oldDepartment = employee.getDepartment();
        String oldEmail = employee.getEmail();

        // Update email if changed
        if (email != null && !email.equals(oldEmail)) {
            // Validate email format
            if (!isValidEmail(email)) {
                System.out.println("❌ Invalid email format! Email must be in format: username@domain.extension");
                return false;
            }
            
            // Check if new email is already in use
            if (emailSet.contains(email)) {
                System.out.println("❌ Email " + email + " is already in use by another employee!");
                return false;
            }
            
            // Remove old email and add new one
            emailSet.remove(oldEmail);
            employee.setEmail(email);
            emailSet.add(email);
        }

        // Update name
        if (name != null && !name.trim().isEmpty()) {
            employee.setName(name);
        }

        // Update salary
        if (salary != null) {
            employee.setSalary(salary);
        }

        // Update department if changed
        if (department != null && !department.equals(oldDepartment)) {
            employee.setDepartment(department);
            departments.add(department);
            
            // Remove from old department list
            List<Employee> oldDeptList = departmentWiseEmployees.get(oldDepartment);
            if (oldDeptList != null) {
                oldDeptList.remove(employee);
                if (oldDeptList.isEmpty()) {
                    departmentWiseEmployees.remove(oldDepartment);
                }
            }
            
            // Add to new department list
            departmentWiseEmployees
                .computeIfAbsent(department, k -> new ArrayList<>())
                .add(employee);
        }

        System.out.println("✅ Employee updated successfully: " + employee.getName());
        return true;
    }

    // Delete employee
    public boolean deleteEmployee(int id) {
        Employee employee = employeeMap.remove(id);
        if (employee == null) {
            System.out.println("❌ Employee not found with ID: " + id);
            return false;
        }

        // Remove from list
        employeeList.remove(employee);
        
        // Remove from email set
        emailSet.remove(employee.getEmail());
        
        // Remove from department-wise map
        List<Employee> deptList = departmentWiseEmployees.get(employee.getDepartment());
        if (deptList != null) {
            deptList.remove(employee);
            if (deptList.isEmpty()) {
                departmentWiseEmployees.remove(employee.getDepartment());
            }
        }

        System.out.println("✅ Employee deleted successfully: " + employee.getName());
        return true;
    }

    // Display all employees
    public void displayAllEmployees() {
        if (employeeList.isEmpty()) {
            System.out.println("📋 No employees found.");
            return;
        }
        System.out.println("\n📋 All Employees (" + employeeList.size() + "):");
        System.out.println("------------------------------------------------------------");
        employeeList.forEach(System.out::println);
    }

    // Display employees by department
    public void displayEmployeesByDepartment(String department) {
        List<Employee> deptEmployees = departmentWiseEmployees.get(department);
        if (deptEmployees == null || deptEmployees.isEmpty()) {
            System.out.println("📋 No employees found in department: " + department);
            return;
        }
        System.out.println("\n📋 Employees in " + department + " (" + deptEmployees.size() + "):");
        System.out.println("------------------------------------------------------------");
        deptEmployees.forEach(System.out::println);
    }

    // Get employee statistics
    public void displayStatistics() {
        if (employeeList.isEmpty()) {
            System.out.println("📊 No data available for statistics.");
            return;
        }

        DoubleSummaryStatistics stats = employeeList.stream()
                .mapToDouble(Employee::getSalary)
                .summaryStatistics();

        System.out.println("\n📊 Employee Statistics:");
        System.out.println("------------------------------------------------------------");
        System.out.printf("Total Employees: %d\n", employeeList.size());
        System.out.printf("Total Departments: %d\n", departments.size());
        System.out.printf("Average Salary: $%.2f\n", stats.getAverage());
        System.out.printf("Highest Salary: $%.2f\n", stats.getMax());
        System.out.printf("Lowest Salary: $%.2f\n", stats.getMin());
        System.out.printf("Total Salary Budget: $%.2f\n", stats.getSum());
    }

    // Search employees by name (partial match)
    public List<Employee> searchEmployeesByName(String searchTerm) {
        return employeeList.stream()
                .filter(e -> e.getName().toLowerCase().contains(searchTerm.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Search employees by email (partial match)
    public List<Employee> searchEmployeesByEmail(String searchTerm) {
        return employeeList.stream()
                .filter(e -> e.getEmail().toLowerCase().contains(searchTerm.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Get all departments
    public Set<String> getAllDepartments() {
        return new HashSet<>(departments);
    }

    // Validate a single email (utility method)
    public static boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    // Main method with menu-driven interface
    public static void main(String[] args) {
        EmployeeManagementSystem ems = new EmployeeManagementSystem();
        Scanner scanner = new Scanner(System.in);
        
        // Add some sample data with valid emails
        System.out.println("📁 Adding sample employees...");
        ems.addEmployee(new Employee(101, "John Doe", "IT", 75000, "john.doe@company.com"));
        ems.addEmployee(new Employee(102, "Jane Smith", "HR", 65000, "jane.smith@company.com"));
        ems.addEmployee(new Employee(103, "Bob Johnson", "IT", 80000, "bob.johnson@company.com"));
        ems.addEmployee(new Employee(104, "Alice Brown", "Finance", 70000, "alice.brown@company.com"));
        ems.addEmployee(new Employee(105, "Charlie Wilson", "IT", 72000, "charlie.wilson@company.com"));
        
        while (true) {
            System.out.println("\n🔷 EMPLOYEE RECORD MANAGEMENT SYSTEM 🔷");
            System.out.println("1. Add Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Search Employee by ID");
            System.out.println("4. Update Employee");
            System.out.println("5. Delete Employee");
            System.out.println("6. View Employees by Department");
            System.out.println("7. Search Employees by Name");
            System.out.println("8. Search Employees by Email");
            System.out.println("9. View Statistics");
            System.out.println("10. View All Departments");
            System.out.println("11. Validate Email Format (Utility)");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input! Please enter a number.");
                continue;
            }
            
            switch (choice) {
                case 1:
                    // Add Employee
                    try {
                        System.out.print("Enter ID: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter Name: ");
                        String name = scanner.nextLine();
                        System.out.print("Enter Department: ");
                        String dept = scanner.nextLine();
                        System.out.print("Enter Salary: ");
                        double salary = Double.parseDouble(scanner.nextLine());
                        System.out.print("Enter Email (username@domain.extension): ");
                        String email = scanner.nextLine();
                        
                        Employee emp = new Employee(id, name, dept, salary, email);
                        ems.addEmployee(emp);
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Invalid number format!");
                    }
                    break;
                    
                case 2:
                    ems.displayAllEmployees();
                    break;
                    
                case 3:
                    System.out.print("Enter Employee ID: ");
                    try {
                        int id = Integer.parseInt(scanner.nextLine());
                        Employee emp = ems.getEmployee(id);
                        if (emp != null) {
                            System.out.println("\n🔍 Employee Found:");
                            System.out.println(emp);
                        } else {
                            System.out.println("❌ Employee not found!");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Invalid ID format!");
                    }
                    break;
                    
                case 4:
                    System.out.print("Enter Employee ID to update: ");
                    try {
                        int id = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter new Name (or press Enter to skip): ");
                        String name = scanner.nextLine();
                        System.out.print("Enter new Department (or press Enter to skip): ");
                        String dept = scanner.nextLine();
                        System.out.print("Enter new Salary (or press Enter to skip): ");
                        String salaryStr = scanner.nextLine();
                        Double salary = salaryStr.isEmpty() ? null : Double.parseDouble(salaryStr);
                        System.out.print("Enter new Email (or press Enter to skip): ");
                        String email = scanner.nextLine();
                        
                        ems.updateEmployee(id, 
                            name.isEmpty() ? null : name, 
                            dept.isEmpty() ? null : dept, 
                            salary, 
                            email.isEmpty() ? null : email);
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Invalid number format!");
                    }
                    break;
                    
                case 5:
                    System.out.print("Enter Employee ID to delete: ");
                    try {
                        int id = Integer.parseInt(scanner.nextLine());
                        ems.deleteEmployee(id);
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Invalid ID format!");
                    }
                    break;
                    
                case 6:
                    System.out.print("Enter Department: ");
                    String dept = scanner.nextLine();
                    ems.displayEmployeesByDepartment(dept);
                    break;
                    
                case 7:
                    System.out.print("Enter name to search: ");
                    String searchTerm = scanner.nextLine();
                    List<Employee> results = ems.searchEmployeesByName(searchTerm);
                    if (results.isEmpty()) {
                        System.out.println("❌ No employees found with name containing: " + searchTerm);
                    } else {
                        System.out.println("\n🔍 Search Results (" + results.size() + "):");
                        System.out.println("------------------------------------------------------------");
                        results.forEach(System.out::println);
                    }
                    break;
                    
                case 8:
                    System.out.print("Enter email to search: ");
                    String emailSearch = scanner.nextLine();
                    List<Employee> emailResults = ems.searchEmployeesByEmail(emailSearch);
                    if (emailResults.isEmpty()) {
                        System.out.println("❌ No employees found with email containing: " + emailSearch);
                    } else {
                        System.out.println("\n🔍 Email Search Results (" + emailResults.size() + "):");
                        System.out.println("------------------------------------------------------------");
                        emailResults.forEach(System.out::println);
                    }
                    break;
                    
                case 9:
                    ems.displayStatistics();
                    break;
                    
                case 10:
                    Set<String> departments = ems.getAllDepartments();
                    if (departments.isEmpty()) {
                        System.out.println("📋 No departments found.");
                    } else {
                        System.out.println("\n📋 All Departments:");
                        System.out.println("------------------------------------------------------------");
                        departments.forEach(dept1 -> System.out.println("• " + dept1));
                    }
                    break;
                    
                case 11:
                    System.out.print("Enter email to validate: ");
                    String testEmail = scanner.nextLine();
                    if (validateEmail(testEmail)) {
                        System.out.println("✅ Email format is valid!");
                    } else {
                        System.out.println("❌ Invalid email format! Email must be in format: username@domain.extension");
                        System.out.println("   Examples: user@example.com, first.last@company.co.uk");
                    }
                    break;
                    
                case 0:
                    System.out.println("👋 Thank you for using Employee Management System!");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("❌ Invalid choice! Please try again.");
            }
        }
    }
}