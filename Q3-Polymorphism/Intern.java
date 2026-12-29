public class Intern extends Employee {
    public static final double STIPEND = 1200.00;

    public Intern(String staffId, String name) {
        super(staffId, name, STIPEND);
    }

    @Override
    public String getRole() {
        return "Intern";
    }
}