package org.ikigaidigital.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val PLANS_BY_TYPE = InterestPlan.entries.associateBy(InterestPlan::planType)

class TimeDepositCalculator {
    fun updateBalance(deposits: List<TimeDeposit>, asOfDate: LocalDate) {
        deposits.forEach { applyInterest(it, asOfDate) }
    }

    private fun applyInterest(deposit: TimeDeposit, asOfDate: LocalDate) {
        val ageInDays = ChronoUnit.DAYS.between(deposit.openedDate, asOfDate)
        val interest = PLANS_BY_TYPE[deposit.planType]?.monthlyInterest(deposit.balance, ageInDays) ?: 0.0
        deposit.balance += BigDecimal(interest).setScale(2, RoundingMode.HALF_UP).toDouble()
        if (interest > 0) deposit.lastInterestAppliedDate = asOfDate
    }
}
