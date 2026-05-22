package university.models.users;

import university.enums.Language;
import university.enums.UserRole;

public abstract class Employee extends User {
    private static final long serialVersionUID = 1L;
    
    protected double salary;
    protected String department;

    public Employee(String id, String firstName, String lastName, String password, Language language, 
                    double salary, String department, UserRole role) {
        super(id, firstName, lastName, password, language, role);
        this.salary = salary;
        this.department = department;
    }

    public abstract void performDuties();
    
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    @Override
    public String toString() {
        return super.toString() + " | Dept: " + department;
    }
}