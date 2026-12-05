package org.ikigaidigital.persistence

import org.ikigaidigital.application.TimeDepositRepository
import org.ikigaidigital.domain.TimeDeposit
import org.ikigaidigital.domain.Withdrawal
import org.ikigaidigital.domain.toMoney
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet

private const val TIME_DEPOSIT_COLUMNS = """"id", "planType", "balance", "openedDate", "lastInterestAppliedDate""""

@Repository
class JdbcTimeDepositRepository(private val jdbcClient: JdbcClient) : TimeDepositRepository {
    override fun findAll(): List<TimeDeposit> =
        jdbcClient.sql(
            """
                select $TIME_DEPOSIT_COLUMNS
                from "timeDeposits"
                order by "id"
            """.trimIndent(),
        ).query(::toTimeDeposit).list()

    override fun findAllWithdrawals(): List<Withdrawal> =
        jdbcClient.sql(
            """
                select "id", "timeDepositId", "amount", "date"
                from "withdrawals"
                order by "id"
            """.trimIndent(),
        ).query(::toWithdrawal).list()

    override fun findChunkForUpdate(afterId: Int, size: Int): List<TimeDeposit> =
        jdbcClient.sql(
            """
                select $TIME_DEPOSIT_COLUMNS
                from "timeDeposits"
                where "id" > :afterId
                order by "id"
                limit :size
                for update
            """.trimIndent(),
        ).param("afterId", afterId).param("size", size).query(::toTimeDeposit).list()

    override fun updateBalances(deposits: List<TimeDeposit>) {
        jdbcClient.sql(
            """
                update "timeDeposits"
                set "balance" = :balance, "lastInterestAppliedDate" = :lastInterestAppliedDate
                where "id" = :id
            """.trimIndent(),
        ).batch().entries(deposits.map(TimeDeposit::toBalanceParameters)).update()
    }
}

private fun TimeDeposit.toBalanceParameters(): Map<String, Any?> = mapOf(
    "id" to id,
    "balance" to balance.toMoney(),
    "lastInterestAppliedDate" to lastInterestAppliedDate,
)

private fun toTimeDeposit(row: ResultSet, rowNumber: Int) = TimeDeposit(
    id = row.getInt("id"),
    planType = row.getString("planType"),
    balance = row.getBigDecimal("balance").toDouble(),
    openedDate = row.getDate("openedDate").toLocalDate(),
    lastInterestAppliedDate = row.getDate("lastInterestAppliedDate")?.toLocalDate(),
)

private fun toWithdrawal(row: ResultSet, rowNumber: Int) = Withdrawal(
    id = row.getInt("id"),
    timeDepositId = row.getInt("timeDepositId"),
    amount = row.getBigDecimal("amount"),
    date = row.getDate("date").toLocalDate(),
)
