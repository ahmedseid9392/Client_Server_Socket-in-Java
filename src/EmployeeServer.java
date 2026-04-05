import java.io.*;
import java.net.*;
import java.sql.SQLException;
import java.util.List;

public class EmployeeServer {
    private static final int PORT = 8888;
    private ServerSocket serverSocket;
    private EmployeeDAO employeeDAO;
    private boolean isRunning;
    
    public EmployeeServer() {
        employeeDAO = new EmployeeDAO();
        isRunning = true;
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("╔════════════════════════════════════════╗");
            System.out.println("║     Employee Management Server        ║");
            System.out.println("╠════════════════════════════════════════╣");
            System.out.println("║ Server started on port: " + PORT + "              ║");
            System.out.println("║ Waiting for client connections...     ║");
            System.out.println("╚════════════════════════════════════════╝\n");
            
            while (isRunning) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("→ Client connected from: " + clientSocket.getInetAddress().getHostAddress());
                    
                    ClientHandler handler = new ClientHandler(clientSocket, employeeDAO);
                    new Thread(handler).start();
                    
                } catch (IOException e) {
                    if (isRunning) {
                        System.err.println("Error accepting client: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to start server on port " + PORT + ": " + e.getMessage());
        }
    }
    
    public void stop() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            System.out.println("\n✓ Server stopped successfully");
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }
    
    private static class ClientHandler implements Runnable {
        private Socket clientSocket;
        private EmployeeDAO employeeDAO;
        private BufferedReader in;
        private PrintWriter out;
        private String clientId;
        private int currentState; // 0=menu, 1=waiting for ID, 2=waiting for dept, 3=waiting for salary
        
        public ClientHandler(Socket socket, EmployeeDAO dao) {
            this.clientSocket = socket;
            this.employeeDAO = dao;
            this.clientId = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
            this.currentState = 0; // Start with menu
        }
        
        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                out = new PrintWriter(clientSocket.getOutputStream(), true);
                
                // Send welcome message with menu
                out.println("WELCOME: Connected to Employee Management Server");
                out.println(getMainMenu());
                
                String request;
                while ((request = in.readLine()) != null) {
                    System.out.println("[" + clientId + "] Request: " + request + " (State: " + currentState + ")");
                    String response = processRequest(request);
                    out.println(response);
                    
                    if (request.equals("0")) {
                        System.out.println("[" + clientId + "] Client disconnected");
                        break;
                    }
                }
                
            } catch (IOException e) {
                System.err.println("[" + clientId + "] Error: " + e.getMessage());
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException e) {
                    System.err.println("Error closing client socket: " + e.getMessage());
                }
            }
        }
        
        private String processRequest(String request) {
            try {
                request = request.trim();
                
                // Handle different states
                if (currentState == 1) {
                    // Waiting for ID input
                    currentState = 0;
                    return handleIdInput(request);
                } 
                else if (currentState == 2) {
                    // Waiting for department input
                    currentState = 0;
                    return handleDepartmentInput(request);
                }
                else if (currentState == 3) {
                    // Waiting for salary input
                    currentState = 0;
                    return handleSalaryInput(request);
                }
                else {
                    // In menu state - expecting number from 0-5
                    if (request.matches("\\d+")) {
                        int option = Integer.parseInt(request);
                        return handleMenuOption(option);
                    } else {
                        return "ERROR: Please enter a number from the menu (0-5)\n" + getMainMenu();
                    }
                }
                
            } catch (Exception e) {
                currentState = 0;
                return "ERROR: " + e.getMessage() + "\n" + getMainMenu();
            }
        }
        
        private String handleMenuOption(int option) {
            switch (option) {
                case 1:
                    currentState = 1;
                    return "ASK_ID:┌────────────────────────────────────────┐\n" +
                            "│        Enter Employee ID               │\n" +
                            "└────────────────────────────────────────┘\n" +
                            "ID: ";
                    
                case 2:
                    currentState = 2;
                    return "ASK_DEPT:┌────────────────────────────────────────┐\n" +
                            "│     Enter Department Name              │\n" +
                            "└────────────────────────────────────────┘\n" +
                            "Department: ";
                    
                case 3:
                    currentState = 3;
                    return "ASK_SALARY:┌────────────────────────────────────────┐\n" +
                            "│     Enter Minimum Salary              │\n" +
                            "└────────────────────────────────────────┘\n" +
                            "Salary: ";
                    
                case 4:
                    return getAllEmployees();
                    
                case 5:
                    return getDepartmentList();
                    
                case 0:
                    return "EXIT:Goodbye!";
                    
                default:
                    return "ERROR: Invalid option. Please enter a number between 0-5.\n" + getMainMenu();
            }
        }
        
        private String getMainMenu() {
            return "\n" +
                   "╔════════════════════════════════════════════════════════╗\n" +
                   "║           EMPLOYEE MANAGEMENT SYSTEM                  ║\n" +
                   "╠════════════════════════════════════════════════════════╣\n" +
                   "║                                                        ║\n" +
                   "║  1. Get Employee by ID                                 ║\n" +
                   "║  2. Get Employees by Department                        ║\n" +
                   "║  3. Get Employees by Salary (greater than)             ║\n" +
                   "║  4. Get All Employees                                  ║\n" +
                   "║  5. Show Available Departments                         ║\n" +
                   "║  0. Exit                                               ║\n" +
                   "║                                                        ║\n" +
                   "╚════════════════════════════════════════════════════════╝\n" +
                   "Enter your choice: ";
        }
        
        private String handleIdInput(String idStr) {
            try {
                int id = Integer.parseInt(idStr.trim());
                return getEmployeeById(id);
            } catch (NumberFormatException e) {
                return "ERROR: Invalid ID. Please enter a number.\n" + getMainMenu();
            }
        }
        
        private String handleDepartmentInput(String department) {
            if (department.trim().isEmpty()) {
                return "ERROR: Department name cannot be empty.\n" + getMainMenu();
            }
            return getEmployeesByDepartment(department.trim());
        }
        
        private String handleSalaryInput(String salaryStr) {
            try {
                double salary = Double.parseDouble(salaryStr.trim());
                if (salary < 0) {
                    return "ERROR: Salary cannot be negative.\n" + getMainMenu();
                }
                return getEmployeesBySalary(salary);
            } catch (NumberFormatException e) {
                return "ERROR: Invalid salary. Please enter a number.\n" + getMainMenu();
            }
        }
        
        private String getEmployeeById(int id) {
            try {
                Employee emp = employeeDAO.getEmployeeById(id);
                if (emp != null) {
                    return "SUCCESS:\n" + 
                           "┌─────────────────────────────────────────────────────────────────────────────┐\n" +
                           formatEmployee(emp) + "\n" +
                           "└─────────────────────────────────────────────────────────────────────────────┘\n" +
                           getMainMenu();
                } else {
                    return "ERROR: Employee not found with ID: " + id + "\n" + getMainMenu();
                }
            } catch (SQLException e) {
                return "ERROR: Database error - " + e.getMessage() + "\n" + getMainMenu();
            }
        }
        
        private String getEmployeesByDepartment(String department) {
            try {
                List<Employee> employees = employeeDAO.getEmployeesByDepartment(department);
                if (employees.isEmpty()) {
                    return "INFO: No employees found in department: " + department + "\n" + getMainMenu();
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("SUCCESS: Found ").append(employees.size()).append(" employee(s) in ").append(department).append(" department\n");
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                for (Employee emp : employees) {
                    sb.append(formatEmployee(emp)).append("\n");
                }
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append(getMainMenu());
                return sb.toString();
            } catch (SQLException e) {
                return "ERROR: Database error - " + e.getMessage() + "\n" + getMainMenu();
            }
        }
        
        private String getAllEmployees() {
            try {
                List<Employee> employees = employeeDAO.getAllEmployees();
                if (employees.isEmpty()) {
                    return "INFO: No employees found in database\n" + getMainMenu();
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("SUCCESS: Total ").append(employees.size()).append(" employee(s) in database\n");
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                for (Employee emp : employees) {
                    sb.append(formatEmployee(emp)).append("\n");
                }
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append(getMainMenu());
                return sb.toString();
            } catch (SQLException e) {
                return "ERROR: Database error - " + e.getMessage() + "\n" + getMainMenu();
            }
        }
        
        private String getEmployeesBySalary(double minSalary) {
            try {
                List<Employee> employees = employeeDAO.getEmployeesBySalary(minSalary);
                if (employees.isEmpty()) {
                    return "INFO: No employees found with salary > " + String.format("%.2f", minSalary) + "\n" + getMainMenu();
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("SUCCESS: Found ").append(employees.size()).append(" employee(s) with salary > ").append(String.format("%.2f", minSalary)).append("\n");
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                for (Employee emp : employees) {
                    sb.append(formatEmployee(emp)).append("\n");
                }
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append(getMainMenu());
                return sb.toString();
            } catch (SQLException e) {
                return "ERROR: Database error - " + e.getMessage() + "\n" + getMainMenu();
            }
        }
        
        private String getDepartmentList() {
            try {
                List<Employee> allEmployees = employeeDAO.getAllEmployees();
                java.util.Set<String> departments = new java.util.HashSet<>();
                for (Employee emp : allEmployees) {
                    departments.add(emp.getDepartment());
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("SUCCESS: Available Departments\n");
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                int i = 1;
                for (String dept : departments) {
                    sb.append(String.format("  %d. %s\n", i++, dept));
                }
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append(getMainMenu());
                return sb.toString();
            } catch (SQLException e) {
                return "ERROR: Database error - " + e.getMessage() + "\n" + getMainMenu();
            }
        }
        
        private String formatEmployee(Employee emp) {
            return String.format("│ ID: %-3d │ Name: %-15s │ Dept: %-10s │ Salary: %-8.2f │ Email: %-20s │",
                emp.getId(), 
                emp.getName(), 
                emp.getDepartment(), 
                emp.getSalary(),
                emp.getEmail()
            );
        }
    }
    
    public static void main(String[] args) {
        System.out.println("\n=== Employee Management System ===\n");
        
        DatabaseConnection.testConnection();
        System.out.println();
        
        EmployeeServer server = new EmployeeServer();
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
        }));
        
        server.start();
    }
}