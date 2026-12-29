public class CommissionEmployee extends Employee {
    private final double salesTotal;
    private final double commissionRate;

    public CommissionEmployee(String staffId, String name, double baseSalary,
                              double salesTotal, double commissionRate) {
        super(staffId, name, baseSalary);
        this.salesTotal = salesTotal;
        this.commissionRate = commissionRate;
    }

    @Override
    public double calculatePay() {
        return super.calculatePay() + salesTotal * commissionRate;
    }

    @Override
    public String getRole() {
        return "Commission";
    }
}