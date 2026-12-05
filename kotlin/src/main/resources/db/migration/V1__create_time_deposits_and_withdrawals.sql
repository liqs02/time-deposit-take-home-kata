create table "timeDeposits" (
    "id"                      integer generated always as identity primary key,
    "planType"                text           not null,
    "openedDate"              date           not null,
    "lastInterestAppliedDate" date,
    "balance"                 numeric(19, 2) not null
);

create table "withdrawals" (
    "id"            integer generated always as identity primary key,
    "timeDepositId" integer        not null references "timeDeposits" ("id"),
    "amount"        numeric(19, 2) not null,
    "date"          date           not null
);

create index "withdrawals_timeDepositId_idx" on "withdrawals" ("timeDepositId");
