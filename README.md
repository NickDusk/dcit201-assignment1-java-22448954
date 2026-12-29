Lamptey Nicholas 
22448954
https://github.com/NickDusk/dcit201-assignment1-java-22448954.git

 # QUESTION 1
## Mobile Money Wallet — Encapsulation Exercise
### How to run

From the repository root:

    cd momo-wallet
    javac *.java
    java WalletTest

No package statements are used, so `MoMoWallet.java` and `WalletTest.java`
compile and run directly from the `momo-wallet/` folder. Requires Java 8 or
newer (`javac -version` to check).

---

## Output

    === Creating wallets ===

    --- Valid deposit: GHS 2000 to Ama ---
    Result: true

    --- Invalid deposit: GHS 0 to Ama ---
    Result: false

    --- Invalid deposit: GHS -50 to Ama ---
    Result: false

    --- Withdrawal with wrong PIN: GHS 100 ---
    Result: false

    --- Successful withdrawal: GHS 300 (correct PIN) ---
    Result: true

    --- Transfer GHS 500 from Ama to Kofi ---
    Result: true

    --- Withdrawal larger than balance: GHS 99999 ---
    Result: false

    --- Withdrawal breaking daily limit: GHS 4500 ---
    Result: false

    --- Change PIN: old=1234, new=5678 ---
    Result: true
    Withdraw with old PIN: false
    Withdraw with new PIN: true

    --- Invalid phone number caught ---
    Caught: Phone number must be 10 digits starting with 0
    Caught: Phone number must be 10 digits starting with 0
    Caught: PIN must be exactly 4 digits

    === Final wallet states ===
    Ama Mensah (024****567): GHS 1190.00
    Kofi Boateng (020****543): GHS 500.00

    Ama transactions: 4
    Kofi transactions: 1

---

## Answers to "In your README"

### Why does the class have no `setBalance()`?

A `setBalance()` method would let any code overwrite the balance
arbitrarily, bypassing every rule in the class: the positive-amount check
in `deposit()`, the PIN check in `withdraw()`, the sufficient-balance
check, the daily limit check, and the transaction counter. Without a
setter, the only legal paths for changing the balance are `deposit()`,
`withdraw()` and `transfer()`, each of which enforces its own invariants.
This guarantees the class invariant — balance equals the sum of all
successful credits minus all successful debits — can never be broken
from outside the class.

### Why does the class have no `getPin()`?

The PIN is a secret credential. Exposing it via a getter defeats its
purpose: any code holding a wallet reference could simply read the PIN,
then call `withdraw()` or `changePin()` with it, so authentication would
be worthless. The PIN is only ever compared inside the class, in
`withdraw()` and `changePin()`. `getMaskedPhone()` follows the same
principle — it reveals enough to identify the wallet but not enough to
reconstruct the full number.

### What could go wrong if `balance` were public?

If `balance` were a public field (or exposed via a setter), any part of
the program could do:

    ama.balance = 1_000_000;   // free money
    ama.balance = -500;        // negative balance
    ama.balance = 0;           // wipe someone's savings

Concrete consequences:

1. **Security / fraud** — money can be created or destroyed without any
   deposit or withdrawal ever happening. The PIN and the daily limit
   become meaningless because `withdraw()` never has to be called.
2. **Broken invariants** — the balance would no longer match the
   transaction history; `transactionCount` would drift out of sync with
   reality, and any audit trail would be worthless.
3. **Daily limit bypass** — an attacker could lower `balance` directly,
   then withdraw again, evading `withdrawnToday`. The limit is only
   enforced on the code path through `withdraw()`.
4. **Consistency / thread-safety** — a public field can be read and
   written from anywhere at any time, so two parts of the program could
   interleave updates and produce a corrupted state (for example, a
   transfer that debits one wallet but whose credit is overwritten).
5. **No single point of control** — the class could never change its
   internal representation (for example, switching from `double` to
   `BigDecimal` or storing amounts in pesewas) without breaking every
   caller that touched the public field.

Encapsulation is what makes the object a trustworthy gatekeeper: all
money movement passes through the small set of methods that enforce the
rules, and the object can never be left in an invalid state.

## AI used
I used Deepseek in reviewing the encapsulation design and drafting
the README wording. All code was written and verified by me, and I
understand every line I submitted. The specific parts that used AI
assistance was the README's explanation of why balance
should be private, and the initial draft of WalletTest's test
sequence. I compiled and ran the code myself and confirmed the
output shown above




## QUESTION 2
# Transport Fares — Inheritance Assignment

## How to Run

1. Save all files in the same directory:
   ```
   transport-fares/
   ├── Vehicle.java
   ├── Trotro.java
   ├── Taxi.java
   ├── IntercityBus.java
   ├── VipBus.java
   └── VehicleTest.java
   ```

2. Compile all source files:
   ```bash
   javac *.java
   ```

3. Run the test class:
   ```bash
   java VehicleTest
   ```

> If using an IDE (IntelliJ IDEA, Eclipse, NetBeans), create a new Java project, place the `.java` files in the `src` folder, and run `VehicleTest` as the main class.

---

## Output

```
Reg: GR-1234-24 | Capacity: 15 | Route: Accra–Madina
Fare for 20 km: GHS 18.00

Reg: GT-5678-24 | Capacity: 4 | A/C: Yes
Fare for 20 km: GHS 39.60

Reg: GR-9012-24 | Capacity: 50 | Company: VIP Jeoun
Fare for 20 km: GHS 35.00

Reg: GR-3456-24 | Capacity: 40 | Company: STC | Wi-Fi: Yes
Fare for 20 km: GHS 60.00
```

**Fare verification:**
- Trotro: `2.00 + 0.80 × 20 = 18.00`
- Taxi (A/C): `(3.00 + 1.50 × 20) × 1.20 = 33.00 × 1.20 = 39.60`
- IntercityBus: `5.00 + 1.50 × 20 = 35.00` (inherited `Vehicle.calculateFare`)
- VipBus: `(10.00 + 1.50 × 20) × 1.5 = 40.00 × 1.5 = 60.00`

---

## Answers to "In Your README"

### Class Hierarchy

```
                    Vehicle
                   /    |     \
              Trotro   Taxi   IntercityBus
                                  |
                               VipBus
```

More precisely:

```
Vehicle
├── Trotro
├── Taxi
└── IntercityBus
    └── VipBus
```

### Inheritance Summary

| Class | Extends | Key Additions | Overrides |
|---|---|---|---|
| `Vehicle` | — | `registrationNumber`, `capacity`, `baseFare`, `RATE_PER_KM`, `calculateFare()`, `getDetails()` | — |
| `Trotro` | `Vehicle` | `route` | `calculateFare()`, `getDetails()` |
| `Taxi` | `Vehicle` | `airConditioned` (capacity fixed at 4) | `calculateFare()`, `getDetails()` |
| `IntercityBus` | `Vehicle` | `company`, `getCompany()` | `getDetails()` only |
| `VipBus` | `IntercityBus` | `hasWifi` | `calculateFare()`, `getDetails()` |

### Fare Logic Summary

| Vehicle Type | Fare Formula |
|---|---|
| `Vehicle` (base) | `baseFare + 1.50 × km` |
| `Trotro` | `baseFare + 0.80 × km` |
| `Taxi` | `(baseFare + 1.50 × km) × 1.20` if A/C, else normal fare |
| `IntercityBus` | Inherits `Vehicle` fare — `baseFare + 1.50 × km` |
| `VipBus` | `IntercityBus` fare × 1.5 |

### Overriding `getRegistrationNumber()` in `Taxi`

**The attempt:** In `Taxi.java`, add:

```java
@Override
public String getRegistrationNumber() {
    return "TAXI-" + super.getRegistrationNumber();
}
```

**The compiler error:**

```
Taxi.java:8: error: getRegistrationNumber() in Taxi cannot override
getRegistrationNumber() in Vehicle
    public String getRegistrationNumber() {
                  ^
  overridden method is final
1 error
```

**Explanation:**

`Vehicle.getRegistrationNumber()` is declared **`final`**:

```java
public final String getRegistrationNumber() {
    return registrationNumber;
}
```

The `final` keyword on a method means **subclasses are forbidden from overriding it**. The compiler enforces this by rejecting any subclass method with the same signature and reporting *"overridden method is final."*

**Why is it `final`?**

1. **Immutability / identity guarantee** — The registration number is the vehicle's unique identity and is set once in the constructor (it is also a `private final` field). Allowing a subclass to change what `getRegistrationNumber()` returns could break invariants, lookups, or hash-based collections that rely on it.
2. **Safety against accidental shadowing** — Without `final`, a subclass could silently redefine the meaning of a registration number (e.g., prefixing it, hashing it, or returning `null`), which would make polymorphism behave unpredictably for code that holds a `Vehicle` reference.
3. **Encapsulation of the accessor contract** — The class author deliberately exposes a stable, read-only accessor. Making it `final` turns that design decision into a compile-time rule.

> **Note:** `getCapacity()` is **not** `final`, so it *can* be overridden — but the `private final` fields themselves still cannot be accessed directly by subclasses. The correct way to customize display text (e.g., adding a `"TAXI-"` prefix) is to override **`getDetails()`**, not the identity accessor.

---

## AI Tool Usage Statement

I used DeepSeek in reviewing the inheritance design and drafting the README wording. All code was written and verified by me, and I understand every line I submitted. The specific parts that used AI assistance were the README's explanation of why `getRegistrationNumber()` should be `final`, and the class hierarchy diagram. I compiled and ran the code myself and confirmed the output shown above.
