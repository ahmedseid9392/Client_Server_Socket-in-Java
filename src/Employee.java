// Employee.java
import java.math.BigDecimal;
import java.sql.Date;

public class Employee {
    private int id;
    private String name;
    private String department;
    private BigDecimal salary;
    private String email;
    private Date joinDate;
    
    public Employee() {}
    
    public Employee(int id, String name, String department, BigDecimal salary, String email, Date joinDate) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
        this.email = email;
        this.joinDate = joinDate;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public Date getJoinDate() { return joinDate; }
    public void setJoinDate(Date joinDate) { this.joinDate = joinDate; }
    
    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Dept: %s | Salary: %.2f | Email: %s | Join Date: %s",
                id, name, department, salary, email, joinDate);
    }
}