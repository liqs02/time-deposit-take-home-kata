package org.ikigaidigital.web

import org.ikigaidigital.application.TimeDepositWithWithdrawals
import org.ikigaidigital.domain.Withdrawal
import org.ikigaidigital.domain.toMoney
import java.math.BigDecimal
import java.time.LocalDate

data class TimeDepositResponse(
    val id: Int,
    val planType: String,
    val balance: BigDecimal,
    val openedDate: LocalDate,
    val lastInterestAppliedDate: LocalDate?,
    val withdrawals: List<WithdrawalResponse>,
)

data class WithdrawalResponse(
    val id: Int,
    val amount: BigDecimal,
    val date: LocalDate,
)

fun TimeDepositWithWithdrawals.toResponse() = TimeDepositResponse(
    id = deposit.id,
    planType = deposit.planType,
    balance = deposit.balance.toMoney(),
    openedDate = deposit.openedDate,
    lastInterestAppliedDate = deposit.lastInterestAppliedDate,
    withdrawals = withdrawals.map { WithdrawalResponse(it.id, it.amount, it.date) },
)
