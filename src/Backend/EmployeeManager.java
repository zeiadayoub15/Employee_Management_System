package Backend;

import Entities.Department;
import Entities.Employee;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Business logic for employees: add, update, delete, list (saves to file after every change)
public class EmployeeManager
{
    private final List<Employee> employees;
    private final List<Department> departments;
    private final FileHandler fileHandler;

    // The lists are shared with DepartmentManager so both always see the same data
    public EmployeeManager(List<Department> departments, FileHandler fileHandler, List<Employee> sharedEmployees)
    {
        this.departments = departments;
        this.fileHandler = fileHandler;
        this.employees = sharedEmployees;
    }

    // Validates every loaded employee and rejects duplicate IDs
    public synchronized void loadEmployees(List<Employee> loaded)
    {
        List<Employee> source = new ArrayList<Employee>(loaded); // copy: 'loaded' may be the same list as 'employees'
        employees.clear();
        for (Employee e : source)
        {
            Validator.validateEmployee(e);
            ensureUniqueId(e.getId());
            employees.add(e);
        }
    }

    public synchronized void addEmployee(Employee employee) throws IOException
    {
        Validator.validateEmployee(employee);
        ensureDepartmentExists(employee.getDepartment());
        ensureUniqueId(employee.getId());
        employees.add(employee);
        try {
            persist();
        } catch (IOException ex) {
            employees.remove(employee); // undo, so memory matches the file
            throw ex;
        }
    }

    // Next free ID = highest existing ID + 1
    public synchronized int generateNextEmployeeId()
    {
        int max = 0;
        for (Employee e : employees)
            if (e.getId() > max)
                max = e.getId();
        return max + 1;
    }

    // The ID never changes on update, so we replace the employee that has the same ID
    public synchronized void updateEmployee(int id, Employee updated) throws IOException
    {
        int index = indexOf(id);
        Validator.validateEmployee(updated);
        ensureDepartmentExists(updated.getDepartment());
        Employee previous = employees.set(index, updated);
        try {
            persist();
        } catch (IOException ex) {
            employees.set(index, previous);
            throw ex;
        }
    }

    public synchronized void deleteEmployee(int id) throws IOException
    {
        int index = indexOf(id);
        Employee removed = employees.remove(index);
        try {
            persist();
        } catch (IOException ex) {
            employees.add(index, removed);
            throw ex;
        }
    }

    public synchronized List<Employee> getAllEmployees()
    {
        return new ArrayList<Employee>(employees);
    }

    private int indexOf(int id)
    {
        for (int i = 0; i < employees.size(); i++)
            if (employees.get(i).getId() == id)
                return i;
        throw new IllegalArgumentException("Employee " + id + " was not found.");
    }

    private void ensureUniqueId(int id)
    {
        for (Employee e : employees)
            if (e.getId() == id)
                throw new IllegalArgumentException("Employee ID " + id + " already exists.");
    }

    private void ensureDepartmentExists(String name)
    {
        for (Department d : departments)
            if (d.getName().equalsIgnoreCase(name.trim()))
                return;
        throw new IllegalArgumentException("Select an existing department. Unknown department: " + name);
    }

    private void persist() throws IOException
    {
        fileHandler.save(employees, departments);
    }
}