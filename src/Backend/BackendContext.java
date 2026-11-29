package Backend;

import Entities.Department;
import Entities.Employee;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Creates the shared backend services and loads persistent data once at startup
public class BackendContext
{
    private final List<Employee> employees = new ArrayList<Employee>();
    private final List<Department> departments = new ArrayList<Department>();
    private final EmployeeManager employeeManager;
    private final DepartmentManager departmentManager;

    public BackendContext() throws IOException
    {
        this(new FileHandler());
    }

    public BackendContext(FileHandler handler) throws IOException
    {
        FileHandler.Snapshot snapshot = handler.load();
        employees.addAll(snapshot.getEmployees());
        departments.addAll(snapshot.getDepartments());

        this.employeeManager = new EmployeeManager(departments, handler, employees);
        this.departmentManager = new DepartmentManager(employees, handler, departments);

        employeeManager.loadEmployees(employees);
        departmentManager.loadDepartments(departments);

        // First launch: no departments yet, so create the defaults and save them
        if (departments.isEmpty())
        {
            seedDefaultDepartments();
            handler.save(employees, departments);
        }
    }

    private void seedDefaultDepartments()
    {
        departments.add(new Department(1, "IT"));
        departments.add(new Department(2, "Human Resources"));
        departments.add(new Department(3, "Finance"));
        departments.add(new Department(4, "Marketing"));
        departments.add(new Department(5, "Sales"));
    }

    public EmployeeManager getEmployeeManager()
    {
        return employeeManager;
    }

    public DepartmentManager getDepartmentManager()
    {
        return departmentManager;
    }
}