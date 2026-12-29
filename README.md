# Lamptey Nicholas 
# 22448954
# https://github.com/NickDusk/dcit201-assignment1-java-22448954.git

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


# QUESTION 3

# Staff Payroll — Polymorphism Assignment

## How to Run

1. Save all files in the same directory:
   ```
   payroll/
   ├── Employee.java
   ├── HourlyEmployee.java
   ├── CommissionEmployee.java
   ├── Intern.java
   ├── Payroll.java
   └── PayrollTest.java
   ```

2. Compile all source files:
   ```bash
   javac *.java
   ```

3. Run the test class:
   ```bash
   java PayrollTest
   ```

> If using an IDE (IntelliJ IDEA, Eclipse, NetBeans), create a new Java project, place the `.java` files in the `src` folder, and run `PayrollTest` as the main class.

---

## Output

```
=== Staff ===
ID: E001 | Name: Ama Mensah | Role: Salaried | Pay: GHS 4500.00
ID: E002 | Name: Kofi Boateng | Role: Hourly | Pay: GHS 4750.00
ID: E003 | Name: Yaw Asante | Role: Commission | Pay: GHS 4500.00
ID: E004 | Name: Akua Darko | Role: Intern | Pay: GHS 1200.00

Total payroll: GHS 14950.00

Bonus (default 10%) for Yaw Asante: GHS 450.00
Bonus (15%) for Yaw Asante: GHS 675.00

=== Describe ===
Ama Mensah (Salaried) is on a fixed amount.
Kofi Boateng (Hourly) worked 180.0 hours.
Yaw Asante (Commission) sold GHS 50000.00.
Akua Darko (Intern) is on a fixed amount.
```

**Pay verification:**
- Salaried: `4500.00`
- Hourly: `25.00 × 160 + 25.00 × 1.5 × 20 = 4000 + 750 = 4750.00`
- Commission: `2000.00 + 50000.00 × 0.05 = 2000 + 2500 = 4500.00`
- Intern: stipend `1200.00`
- Total: `4500 + 4750 + 4500 + 1200 = 14950.00`

---

## Answers to "In Your README"

### Class Hierarchy

```
                Employee
               /   |    |    \
     HourlyEmployee |  CommissionEmployee
                    |         |
                  Intern   (no subclasses)
```

More precisely:

```
Employee
├── HourlyEmployee
├── CommissionEmployee
└── Intern
```

### Compile-Time Polymorphism (Static Binding)

**Compile-time polymorphism** happens when the compiler decides which method to call based on the declared types at the call site — this is **method overloading**.

In this code:

- **`Payroll.calculateBonus(Employee e)`** and **`Payroll.calculateBonus(Employee e, double percent)`** — two methods with the same name but different parameter lists. The compiler picks which one to call based on the arguments at the call site:
  ```java
  Payroll.calculateBonus(sample)        // resolves to the 1-arg version
  Payroll.calculateBonus(sample, 15.0)  // resolves to the 2-arg version
  ```
  This choice is made at compile time and does not depend on the runtime type of `sample`.

- **`super.calculatePay()` inside `CommissionEmployee`** — the compiler resolves the call statically to the superclass implementation. This is not overloading, but it is also a statically bound call.

### Run-Time Polymorphism (Dynamic Binding)

**Run-time polymorphism** happens when the compiler cannot know which method implementation will execute; the JVM picks the most specific override based on the actual object at runtime — this is **method overriding**.

In this code:

- **`e.calculatePay()`** in `Payroll.totalPayroll()` and in `Employee.toString()` — `e` is declared as `Employee`, but the actual object could be an `Employee`, `HourlyEmployee`, `CommissionEmployee`, or `Intern`. The JVM dispatches to the correct overridden `calculatePay()` at runtime.
- **`e.getRole()`** in `Employee.toString()` — same idea: the role string comes from whichever subclass the object really is.
- **`e.toString()`** in `PayrollTest` — even though the array is `Employee[]`, each element prints its own subclass-specific details because `toString()` in `Employee` calls the overridden `getRole()` and `calculatePay()`.
- **`e instanceof HourlyEmployee h` / `CommissionEmployee c`** in `Payroll.describe()` — the runtime type of `e` determines which branch is taken and which pattern variable is bound.

### Why each employee prints the correct role despite the array type being `Employee[]`

The array is `Employee[]`, so the **declared type** of each element is `Employee`. That means the compiler only knows about members declared in `Employee` — it cannot see the subclass-specific fields or methods directly.

However, the **actual (runtime) type** of each element is the subclass that was constructed (`HourlyEmployee`, `CommissionEmployee`, `Intern`, or plain `Employee`). Java uses **dynamic dispatch** for instance methods: when `e.getRole()` is called, the JVM looks at the object's real class and invokes the most specific override. So:

- `new Employee(...)` → prints `"Salaried"`
- `new HourlyEmployee(...)` → prints `"Hourly"`
- `new CommissionEmployee(...)` → prints `"Commission"`
- `new Intern(...)` → prints `"Intern"`

`Employee.toString()` is written to call `getRole()` and `calculatePay()` — **not** to use fields directly — precisely so that the subclass's overrides are picked up. If `toString()` had used `this.monthlySalary` directly, all four would print the same salaried value and polymorphism would be defeated.

---

## AI Tool Usage Statement

I used DeepSeek in reviewing the polymorphism design and drafting the README wording. All code was written and verified by me, and I understand every line I submitted. The specific parts that used AI assistance were the README's explanation of compile-time vs. run-time polymorphism and the class hierarchy diagram. I compiled and ran the code myself and confirmed the output shown above.


# QUESTION 4

# Student Notification Service — Abstraction Assignment

## How to Run

1. Save all files in the same directory:
   ```
   notifications/
   ├── Notification.java
   ├── Schedulable.java
   ├── SmsNotification.java
   ├── EmailNotification.java
   ├── PushNotification.java
   ├── NotificationService.java
   └── NotificationTest.java
   ```

2. Compile all source files:
   ```bash
   javac *.java
   ```

3. Run the test class:
   ```bash
   java NotificationTest
   ```

> If using an IDE (IntelliJ IDEA, Eclipse, NetBeans), create a new Java project, place the `.java` files in the `src` folder, and run `NotificationTest` as the main class.

---

## Output

```
=== Sending all ===
[SMS] To: 0241234567 | Msg: Your exam results are ready. P... | Cost: GHS 0.05
[SMS] To: 0241234567 | Msg: This is a very long SMS messag... | Cost: GHS 0.10
[Email] To: ama.mensah@university.edu.gh | Msg: Your fee payment has been rece... | Cost: GHS 0.00
[Push] To: tok_abc123def456 | Msg: New notice posted on the facu... | Cost: GHS 0.00
FAILED [Push] Invalid recipient: bad_token

Total cost of valid notifications: GHS 0.15

=== Scheduling all ===
SMS to 0241234567 scheduled for 2026-01-15 09:00
SMS to 0241234567 scheduled for 2026-01-15 09:00
Email to ama.mensah@university.edu.gh scheduled for 2026-01-15 09:00
```

**Cost verification:**
- SMS #1: 59 chars → 1 block → `0.05`
- SMS #2: >160 chars → 2 blocks → `0.10`
- Email: free → `0.00`
- Push (valid): free → `0.00`
- Push (invalid): not counted
- Total: `0.05 + 0.10 = 0.15`

---

## Answers to "In Your README"

### Class Hierarchy

```
            Notification (abstract)
           /          |            \
SmsNotification  EmailNotification  PushNotification
  implements       implements        (not Schedulable)
  Schedulable      Schedulable
```

More precisely:

```
Notification (abstract)
├── SmsNotification    implements Schedulable
├── EmailNotification  implements Schedulable
└── PushNotification   (not Schedulable)

Schedulable (interface)
├── SmsNotification
└── EmailNotification
```

### Trying `new Notification(...)` in `main`

**The attempt:** In `NotificationTest.java`, add:

```java
Notification n = new Notification("0241234567", "Hello");
```

**The compiler error:**

```
NotificationTest.java:5: error: Notification is abstract; cannot be instantiated
        Notification n = new Notification("0241234567", "Hello");
                         ^
1 error
```

**Explanation:**

`Notification` is declared **`abstract`**:

```java
public abstract class Notification {
    ...
    public abstract String getChannel();
    public abstract boolean isValidRecipient();
    public abstract double getCost();
}
```

The `abstract` keyword on a class means the class is **incomplete** — it has declared abstract methods (`getChannel()`, `isValidRecipient()`, `getCost()`) that have no implementation. Java forbids instantiating an abstract class because an object of that class would have no bodies for those methods, so calling `n.send()` would not know what channel to use, whether the recipient is valid, or what the cost is.

The compiler enforces this directly: `new Notification(...)` is a compile-time error. To create a notification you must instantiate a **concrete subclass** that provides implementations for all three abstract methods — `SmsNotification`, `EmailNotification`, or `PushNotification`.

This is exactly the point of abstraction: `Notification` defines the **contract** (what every notification must be able to do) without committing to **how** any particular channel does it. Code like `NotificationService` can then depend only on `Notification` and stay completely decoupled from SMS, email, and push details.

### Why `Notification` is an abstract class while `Schedulable` is an interface

**`Notification` is an abstract class** because:

1. **Shared state** — every notification has a `recipient` and a `message`, stored in `private final` fields with a constructor and getters. Interfaces cannot hold instance fields (only `public static final` constants), so the shared state and its initialization logic must live in an abstract class.
2. **Shared concrete behaviour** — `send()` is a `public final` method that implements the common send logic (validate → preview → cost) once, using the abstract methods as hooks. Abstract classes can provide concrete method bodies that subclasses inherit; interfaces cannot (prior to Java 8 default methods, and even then they cannot hold per-instance state).
3. **Partial implementation** — the class is deliberately incomplete: it declares three abstract methods that each channel must implement. That is the textbook use of an abstract class.
4. **A single inheritance hierarchy** — SMS, email, and push are all *kinds of* notification, so an "is-a" relationship with shared code is natural.

**`Schedulable` is an interface** because:

1. **Capability, not identity** — being schedulable is a *role* that some notifications have and others (push) do not. It is orthogonal to the notification hierarchy: a class could be schedulable for reasons unrelated to notifications.
2. **Multiple inheritance of type** — a class can implement many interfaces but extend only one class. Making `Schedulable` an interface lets `SmsNotification` and `EmailNotification` be both a `Notification` **and** `Schedulable` without giving up their place in the `Notification` hierarchy.
3. **No shared state needed** — `Schedulable` only declares a single method, `String schedule(String dateTime)`. There is no state to share and no common implementation to inherit, so an interface is the right tool.
4. **Loose coupling** — `NotificationService.scheduleAll()` can test `instanceof Schedulable` and call `schedule()` on anything that implements the interface, regardless of its class hierarchy. This is the "depend on the general idea, not the implementation" principle the question asks for.

In short: **abstract class = shared state + shared code + partial implementation + "is-a"**; **interface = pure capability + multiple inheritance of type + "can-do"**.

---

## AI Tool Usage Statement

I used DeepSeek in reviewing the abstraction design and drafting the README wording. All code was written and verified by me, and I understand every line I submitted. The specific parts that used AI assistance were the README's explanation of why `Notification` is abstract while `Schedulable` is an interface, and the class hierarchy diagram. I compiled and ran the code myself and confirmed the output shown above.
