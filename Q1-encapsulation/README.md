# MoMo Wallet — Encapsulation Exercise

A small Java exercise demonstrating encapsulation through a mobile money wallet.

## Requirements

- Java 8 or newer (uses `String.matches`, `String.format`, `String.substring`).

## How to compile and run

From the project root:

    javac *.java
    java WalletTest

No package statements are used, so the two `.java` files compile and run
exactly as above from the same directory.

## Files

| File            | Purpose                                             |
|-----------------|-----------------------------------------------------|
| `MoMoWallet.java` | The wallet class (private state, checked methods). |
| `WalletTest.java` | Demonstration / smoke test for every requirement. |
| `.gitignore`      | Ignores compiled `*.class` files.                 |
| `README.md`       | This file.                                        |

## What the exercise demonstrates

- **Private state**: `balance`, `pin`, `withdrawnToday`, `transactionCount`
  and `ownerName` cannot be read or written directly from outside the class.
- **Final field**: `phoneNumber` is set once in the constructor and never changes.
- **Constructor validation**: phone number must be 10 digits starting with `0`;
  PIN must be exactly 4 digits — otherwise `IllegalArgumentException`.
- **Controlled mutations**: only `deposit`, `withdraw`, `transfer` and
  `changePin` can change state, and each enforces its rules.
- **Daily limit**: withdrawals and transfers count toward
  `DAILY_LIMIT = 5000.0`.
- **Transaction count**: each successful deposit, withdrawal or transfer
  increments `transactionCount` by one.
- **Getters only**: no `setBalance()` and no `getPin()`.
- **Masked phone**: `getMaskedPhone()` returns the form `024****567`.
- **`toString()`**: returns e.g. `Ama Mensah (024****567): GHS 1200.00`.

## Why there is no `setBalance()`

A `setBalance()` method would let any code overwrite the balance arbitrarily,
bypassing every rule in the class:

- the positive-amount check in `deposit()`,
- the PIN check in `withdraw()`,
- the sufficient-balance check,
- the daily limit check,
- the transaction counter.

Without a setter, the only legal paths for changing the balance are
`deposit()`, `withdraw()` and `transfer()`, each of which enforces its own
invariants. This guarantees the class invariant — balance equals the sum of
all successful credits minus all successful debits — can never be broken from
outside the class.

## Why there is no `getPin()`

The PIN is a secret credential. Exposing it via a getter defeats its purpose:
any code holding a wallet reference could simply read the PIN, then call
`withdraw()` or `changePin()` with it, so authentication would be worthless.
The PIN is only ever compared inside the class (in `withdraw()` and
`changePin()`). `getMaskedPhone()` follows the same principle — it reveals
enough to identify the wallet but not enough to reconstruct the full number.

## What could go wrong if `balance` were public

If `balance` were a public field (or exposed via a setter), any part of the
program could do:

    ama.balance = 1_000_000;   // free money
    ama.balance = -500;        // negative balance
    ama.balance = 0;           // wipe someone's savings

Concrete consequences:

1. **Security / fraud** — money can be created or destroyed without any
   deposit or withdrawal ever happening. PIN and daily limit become
   meaningless because `withdraw()` never has to be called.
2. **Broken invariants** — the balance no longer matches the transaction
   history; `transactionCount` drifts out of sync with reality.
3. **Daily limit bypass** — an attacker could lower `balance` directly, then
   withdraw again, evading `withdrawnToday`.
4. **Consistency / thread-safety** — a public field can be read and written
   from anywhere at any time, so interleaved updates can corrupt state
   (e.g. a transfer that debits one wallet but whose credit is overwritten).
5. **No single point of control** — the class could never change its internal
   representation (e.g. `double` to `BigDecimal`) without breaking every
   caller that touched the public field.

Encapsulation is what makes the object a trustworthy gatekeeper: all money
movement passes through the small set of methods that enforce the rules, and
the object can never be left in an invalid state.

## Expected output (abridged)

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