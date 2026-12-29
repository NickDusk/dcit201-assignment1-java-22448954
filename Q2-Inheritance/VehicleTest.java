public class VehicleTest {
    public static void main(String[] args) {
        Vehicle[] vehicles = {
            new Trotro("GR-1234-24", 15, 2.00, "Accra–Madina"),
            new Taxi("GT-5678-24", 3.00, true),
            new IntercityBus("GR-9012-24", 50, 5.00, "VIP Jeoun"),
            new VipBus("GR-3456-24", 40, 10.00, "STC", true)
        };

        double km = 20.0;
        for (Vehicle v : vehicles) {
            System.out.println(v.getDetails());
            System.out.printf("Fare for %.0f km: GHS %.2f%n%n", km, v.calculateFare(km));
        }
    }
}