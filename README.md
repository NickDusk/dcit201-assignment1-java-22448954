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




QUESTION 2
