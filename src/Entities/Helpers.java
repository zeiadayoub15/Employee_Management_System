package Entities;

public final class Helpers { // class final y3ny b3refsh a inherit meno
    // private constructor 3shan m7desh y3mel new object mn helpers
    // el methods static 3shan ast5demha 3la tol b esm el class mn 8er ma a3mel new object 
    private Helpers() { 
    }

    public static boolean isValidString(String value) {

    if (value == null) {
        return false;
    }
         // msh fadya aw space 
    if (value.trim().length() == 0) { // trim tshel el spaces awel w a5er & .length tshof 3dad el 7rof 
        return false;
    }

    return true;
}
    public static boolean isPositiveInt(int value) {

        if (value > 0) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isNonNegativeInt(int value) {

        if (value >= 0) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isNonNegativeDouble(double value) {

        if (Double.isNaN(value)) {
            return false;
        } else if (Double.isInfinite(value)) {
            return false;
        } else if (value >= 0.0) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isValidDepartment(Department department) {

        if (department == null) {
            return false;
        } else if (!isPositiveInt(department.getId())) {
            return false;
        } else if (!isValidString(department.getName())) {
            return false;
        } else {
            return true;
        }
    }
}
