package Backend;

import Entities.Department;
import Entities.Employee;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

// Saves and loads employees + departments in one serialized file 
public class FileHandler
{
    private final Path dataFile = Paths.get("data", "ems-data.ser");

    // Wraps both lists so they are written to / read from the file together
    public static final class Snapshot implements Serializable
    {
        private static final long serialVersionUID = 1L;
        private final ArrayList<Employee> employees;
        private final ArrayList<Department> departments;

        public Snapshot(List<Employee> employees, List<Department> departments)
        {
            this.employees = new ArrayList<Employee>(employees);
            this.departments = new ArrayList<Department>(departments);
        }

        public List<Employee> getEmployees()
        {
            return employees;
        }

        public List<Department> getDepartments()
        {
            return departments;
        }
    }

    // A missing file means first launch, so we return empty lists
    public synchronized Snapshot load() throws IOException
    {
        if (!Files.exists(dataFile))
            return new Snapshot(new ArrayList<Employee>(), new ArrayList<Department>());
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(dataFile))))
        {
            return (Snapshot) in.readObject();
        }
        catch (ClassNotFoundException ex) {
            throw new IOException("A saved class could not be loaded. Check that model classes have not been renamed.", ex);
        }
        catch (InvalidClassException ex) {
            throw new IOException("Saved data is incompatible with the current model classes.", ex);
        }
    }

    // Writes to a temporary file first, then replaces the old file (so a crash can't corrupt the data)
    public synchronized void save(List<Employee> employees, List<Department> departments) throws IOException
    {
        Files.createDirectories(dataFile.getParent());
        Path temp = dataFile.resolveSibling("ems-data.ser.tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temp))))
        {
            out.writeObject(new Snapshot(employees, departments));
        }
        Files.move(temp, dataFile, StandardCopyOption.REPLACE_EXISTING);
    }
}