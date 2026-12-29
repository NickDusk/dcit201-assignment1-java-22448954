public class WalletTest {

    public static void main(String[] args) {

        System.out.println("=== Creating wallets ===");
        MoMoWallet ama = new MoMoWallet("Ama Mensah", "0241234567", "1234");
        MoMoWallet kofi = new MoMoWallet("Kofi Boateng", "0209876543", "4321");

        // 1. Valid deposit
        System.out.println("\n--- Valid deposit: GHS 2000 to Ama ---");
        System.out.println("Result: " + ama.deposit(2000.0));

        // 2. Invalid deposit (zero / negative)
        System.out.println("\n--- Invalid deposit: GHS 0 to Ama ---");
        System.out.println("Result: " + ama.deposit(0.0));

        System.out.println("\n--- Invalid deposit: GHS -50 to Ama ---");
        System.out.println("Result: " + ama.deposit(-50.0));

        // 3. Withdrawal with wrong PIN
        System.out.println("\n--- Withdrawal with wrong PIN: GHS 100 ---");
        System.out.println("Result: " + ama.withdraw(100.0, "9999"));

        // 4. Successful withdrawal
        System.out.println("\n--- Successful withdrawal: GHS 300 (correct PIN) ---");
        System.out.println("Result: " + ama.withdraw(300.0, "1234"));

        // 5. Transfer between wallets
        System.out.println("\n--- Transfer GHS 500 from Ama to Kofi ---");
        System.out.println("Result: " + ama.transfer(kofi, 500.0, "1234"));

        // 6. Withdrawal larger than balance
        System.out.println("\n--- Withdrawal larger than balance: GHS 99999 ---");
        System.out.println("Result: " + ama.withdraw(99999.0, "1234"));

        // 7. Withdrawal that breaks the daily limit
        // Ama has withdrawn 300 + 500 = 800 so far today.
        // Trying to withdraw 4500 would total 5300 > 5000.
        System.out.println("\n--- Withdrawal breaking daily limit: GHS 4500 ---");
        System.out.println("Result: " + ama.withdraw(4500.0, "1234"));

        // 8. PIN change
        System.out.println("\n--- Change PIN: old=1234, new=5678 ---");
        System.out.println("Result: " + ama.changePin("1234", "5678"));

        // Confirm old PIN no longer works
        System.out.println("Withdraw with old PIN: " + ama.withdraw(10.0, "1234"));
        System.out.println("Withdraw with new PIN: " + ama.withdraw(10.0, "5678"));

        // 9. Invalid phone number caught
        System.out.println("\n--- Invalid phone number caught ---");
        try {
            new MoMoWallet("Bad User", "241234567", "1234");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        try {
            new MoMoWallet("Bad User", "02412345AB", "1234");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        try {
            new MoMoWallet("Bad PIN", "0241234567", "12");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // Final state
        System.out.println("\n=== Final wallet states ===");
        System.out.println(ama);
        System.out.println(kofi);

        System.out.println("\nAma transactions: " + ama.getTransactionCount());
        System.out.println("Kofi transactions: " + kofi.getTransactionCount());
    }
}