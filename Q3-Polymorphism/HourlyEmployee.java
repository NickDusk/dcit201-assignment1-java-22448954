public class HourlyEmployee extends Employee {
    private final double hourlyRate;
    private final double hoursWorked;

    public HourlyEmployee(String staffId, String name, double hourlyRate, double hoursWorked) {
        super(staffId, name, 0.0); // monthlySalary unused for hourly staff
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    @Override
    public double calculatePay() {
        if (hoursWorked <= 160) {
            return hourlyRate * hoursWorked;
        }
        double normalPay = hourlyRate * 160;
        double overtimePay = hourlyRate * 1.5 * (hoursWorked - 160);
        return normalPay + overtimePay;
    }

    @Override
    public String getRole() {
        return "Hourly";
    }
}