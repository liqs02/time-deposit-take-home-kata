package org.ikigaidigital.application

import org.ikigaidigital.domain.TimeDepositCalculator
import org.ikigaidigital.domain.Withdrawal
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class TimeDepositService(
    private val repository: TimeDepositRepository,
    @Value("\${time-deposits.balance-update.chunk-size:1000}")
    private val chunkSize: Int,
) {
    private val calculator = TimeDepositCalculator()

    @Transactional(readOnly = true)
    fun findAll(): List<TimeDepositWithWithdrawals> {
        val withdrawalsByDepositId = repository.findAllWithdrawals().groupBy(Withdrawal::timeDepositId)
        return repository.findAll().map { TimeDepositWithWithdrawals(it, withdrawalsByDepositId[it.id].orEmpty()) }
    }

    @Transactional
    fun updateBalances(asOfDate: LocalDate) {
        var lastId = 0
        do {
            val chunk = repository.findChunkForUpdate(afterId = lastId, size = chunkSize)
            calculator.updateBalance(chunk, asOfDate)
            repository.updateBalances(chunk)
            lastId = chunk.lastOrNull()?.id ?: lastId
        } while (chunk.size == chunkSize)
    }
}
