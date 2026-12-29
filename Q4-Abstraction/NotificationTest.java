public class NotificationTest {
    public static void main(String[] args) {
        NotificationService service = new NotificationService();

        service.add(new SmsNotification("0241234567",
                "Your exam results are ready. Please check the portal."));
        service.add(new SmsNotification("0241234567",
                "This is a very long SMS message that is definitely longer than one hundred and sixty characters in total length so that it spans more than one billing block and costs more than five pesewas."));
        service.add(new EmailNotification("ama.mensah@university.edu.gh",
                "Your fee payment has been received."));
        service.add(new PushNotification("tok_abc123def456",
                "New notice posted on the faculty board."));
        service.add(new PushNotification("bad_token",
                "This push will fail."));

        System.out.println("=== Sending all ===");
        double total = service.sendAll();
        System.out.printf("%nTotal cost of valid notifications: GHS %.2f%n", total);

        System.out.println("\n=== Scheduling all ===");
        service.scheduleAll("2026-01-15 09:00");
    }
}