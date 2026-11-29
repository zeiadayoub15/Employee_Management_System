package GUI;

import Backend.BackendContext;
import Backend.DepartmentManager;
import Backend.EmployeeManager;
import Entities.Department;
import Entities.Employee;

import java.io.IOException;
import java.util.List;

// access point to the backend
public class SharedData {

    private static BackendContext backend;

    // call once at startup, before opening any window
    public static void init() throws IOException {
        if (backend == null) {
            backend = new BackendContext();
        }
    }

    public static EmployeeManager employees() {
        return backend.getEmployeeManager();
    }

    public static DepartmentManager departments() {
        return backend.getDepartmentManager();
    }

    // read only 
    public static List<Employee> getEmployees() {
        return employees().getAllEmployees();
    }

    public static List<Department> getDepartments() {
        return departments().getAllDepartments();
    }

    public static Employee findEmployeeById(int id) {
        return employees().findEmployeeById(id);
    }

}
