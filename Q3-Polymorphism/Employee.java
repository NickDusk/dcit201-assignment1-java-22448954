public class Employee {
    private final String name;
    private final String staffId;
    private final double monthlySalary;

    public Employee(String staffId, String name, double monthlySalary) {
        this.staffId = staffId;
        this.name = name;
        this.monthlySalary = monthlySalary;
    }

    public String getName() {
        return name;
    }

    public String getStaffId() {
        return staffId;
    }

    public double calculatePay() {
        return monthlySalary;
    }

    public String getRole() {
        return "Salaried";
    }

    @Override
    public String toString() {
        return "ID: " + staffId + " | Name: " + name
                + " | Role: " + getRole()
                + " | Pay: GHS " + String.format("%.2f", calculatePay());
    }
}