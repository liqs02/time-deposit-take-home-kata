insert into "timeDeposits" ("planType", "openedDate", "lastInterestAppliedDate", "balance")
values ('basic', current_date - 30, null, 1000.00),
       ('basic', current_date - 31, null, 1234.56),
       ('student', current_date - 31, null, 2000.00),
       ('student', current_date - 365, current_date - 30, 2500.00),
       ('student', current_date - 366, current_date - 31, 3000.00),
       ('premium', current_date - 45, null, 5000.00),
       ('premium', current_date - 46, null, 10000.00),
       ('premium', current_date - 400, current_date - 30, 25000.00),
       ('gold', current_date - 100, null, 750.00);

insert into "withdrawals" ("timeDepositId", "amount", "date")
values (2, 100.00, current_date - 10),
       (7, 250.00, current_date - 20),
       (7, 500.00, current_date - 5),
       (8, 1000.00, current_date - 60);
