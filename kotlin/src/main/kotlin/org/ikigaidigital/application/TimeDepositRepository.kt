package org.ikigaidigital.application

import org.ikigaidigital.domain.TimeDeposit
import org.ikigaidigital.domain.Withdrawal

interface TimeDepositRepository {
    fun findAll(): List<TimeDeposit>

    fun findAllWithdrawals(): List<Withdrawal>

    fun findChunkForUpdate(afterId: Int, size: Int): List<TimeDeposit>

    fun updateBalances(deposits: List<TimeDeposit>)
}
