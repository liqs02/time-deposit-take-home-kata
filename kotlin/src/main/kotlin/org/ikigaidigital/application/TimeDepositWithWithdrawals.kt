package org.ikigaidigital.application

import org.ikigaidigital.domain.TimeDeposit
import org.ikigaidigital.domain.Withdrawal

data class TimeDepositWithWithdrawals(
    val deposit: TimeDeposit,
    val withdrawals: List<Withdrawal>,
)
