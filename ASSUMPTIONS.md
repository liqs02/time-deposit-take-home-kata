# Assumptions

## Interest

- **Withdrawals don't affect interest.** The brief doesn't say what they do, and the calculator ignores them. They are
  stored and returned as they are.
- **Each call adds one month of interest.** Calling the update twice adds interest twice. The calculator never reads
  `lastInterestAppliedDate`, and I didn't want to invent a rule it doesn't have.
- **Age is counted in whole calendar days** from `openedDate` to the as-of date. A deposit opened after that date
  earns nothing.
- **Plan types are case-sensitive.** `Basic` counts as an unknown plan and earns nothing.
- **The as-of date can be any date**, past or future. Without it, today in the server's time zone is used.

## Money

- **The calculation stays in `Double`**, exactly as in the original, so the results don't change. Balances are stored
  with two decimal places, rounded half up.
- **There is one currency**, so there is no currency column.

## API and data

- **The update is a `POST` that returns `204`.** It changes data and isn't safe to repeat, so `GET` or `PUT` wouldn't
  fit. The list endpoint shows the result.
- **The list returns every deposit**, with no paging, because the brief asks for all of them.
- **The update is all or nothing.** It runs in one transaction and reads and locks deposits in chunks of 1,000. If it
  fails, nothing changes. The trade-off is that rows stay locked until it finishes.
- **Input isn't validated.** Negative amounts and withdrawals dated before `openedDate` are accepted, since the brief
  says invalid input doesn't need handling.
- **There is no authentication**, as the brief doesn't mention users.
- **Sample data loads only with the `local` profile**, so the schema migration holds no data.

## Build

- **Java 25 instead of the starter's 17.** The brief lists 17 for the starter but doesn't require it, so I used the
  latest long-term support release. Spring Boot 4 and Kotlin both support it.
- **The calculator moved to the `domain` package.** Its public API is unchanged.
