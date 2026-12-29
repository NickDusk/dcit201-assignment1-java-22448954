public class PayrollTest {
    public static void main(String[] args) {
        Employee[] staff = {
            new Employee("E001", "Ama Mensah", 4500.00),
            new HourlyEmployee("E002", "Kofi Boateng", 25.00, 180.0),
            new CommissionEmployee("E003", "Yaw Asante", 2000.00, 50000.00, 0.05),
            new Intern("E004", "Akua Darko")
        };

        System.out.println("=== Staff ===");
        for (Employee e : staff) {
            System.out.println(e);
        }

        System.out.printf("%nTotal payroll: GHS %.2f%n", Payroll.totalPayroll(staff));

        Employee sample = staff[2];
        System.out.printf("%nBonus (default 10%%) for %s: GHS %.2f%n",
                sample.getName(), Payroll.calculateBonus(sample));
        System.out.printf("Bonus (15%%) for %s: GHS %.2f%n",
                sample.getName(), Payroll.calculateBonus(sample, 15.0));

        System.out.println("\n=== Describe ===");
        for (Employee e : staff) {
            System.out.println(Payroll.describe(e));
        }
    }
}