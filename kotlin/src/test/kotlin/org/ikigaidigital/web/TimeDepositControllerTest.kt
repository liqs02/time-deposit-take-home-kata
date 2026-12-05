package org.ikigaidigital.web

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.PostgresContainerConfig
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.test.web.servlet.assertj.MockMvcTester
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.concurrent.CompletableFuture

@SpringBootTest(properties = ["time-deposits.balance-update.chunk-size=2"])
@AutoConfigureMockMvc
@Import(PostgresContainerConfig::class)
class TimeDepositControllerTest(
    private val mockMvc: MockMvcTester,
    private val jdbcClient: JdbcClient,
) {
    @BeforeEach
    fun clearTables() {
        jdbcClient.sql("""truncate "withdrawals", "timeDeposits" restart identity""").update()
    }

    @Test
    fun `lists every deposit with its withdrawals ordered by id`() {
        val basicId = insertDeposit("basic", BigDecimal("1000.00"), LocalDate.of(2024, 1, 1))
        val premiumId = insertDeposit(
            "premium",
            BigDecimal("2500.50"),
            LocalDate.of(2023, 6, 15),
            lastInterestAppliedDate = LocalDate.of(2024, 5, 1),
        )
        val firstWithdrawalId = insertWithdrawal(premiumId, BigDecimal("100.00"), LocalDate.of(2024, 2, 1))
        val secondWithdrawalId = insertWithdrawal(premiumId, BigDecimal("50.25"), LocalDate.of(2024, 3, 1))

        assertThat(mockMvc.get().uri("/time-deposits")).hasStatusOk().bodyJson().isStrictlyEqualTo(
            """
                [
                  {
                    "id": $basicId,
                    "planType": "basic",
                    "balance": 1000.00,
                    "openedDate": "2024-01-01",
                    "lastInterestAppliedDate": null,
                    "withdrawals": []
                  },
                  {
                    "id": $premiumId,
                    "planType": "premium",
                    "balance": 2500.50,
                    "openedDate": "2023-06-15",
                    "lastInterestAppliedDate": "2024-05-01",
                    "withdrawals": [
                      { "id": $firstWithdrawalId, "amount": 100.00, "date": "2024-02-01" },
                      { "id": $secondWithdrawalId, "amount": 50.25, "date": "2024-03-01" }
                    ]
                  }
                ]
            """.trimIndent(),
        )
    }

    @Test
    fun `stores updated balances rounded to cents and stamps the as-of date`() {
        insertDeposit("premium", BigDecimal("1234.56"), LocalDate.of(2024, 1, 1))
        insertDeposit("premium", BigDecimal("1000.00"), LocalDate.of(2024, 5, 1))

        assertThat(mockMvc.post().uri("/time-deposits/balance-updates?asOfDate=2024-06-01"))
            .hasStatus(HttpStatus.NO_CONTENT)

        assertThat(storedBalances()).containsExactly(
            StoredBalance(BigDecimal("1239.70"), LocalDate.of(2024, 6, 1)),
            StoredBalance(BigDecimal("1000.00"), lastInterestAppliedDate = null),
        )
    }

    @Test
    fun `uses today when no as-of date is given`() {
        insertDeposit("basic", BigDecimal("1200.00"), LocalDate.of(2024, 5, 1))

        assertThat(mockMvc.post().uri("/time-deposits/balance-updates")).hasStatus(HttpStatus.NO_CONTENT)

        assertThat(storedBalances()).containsExactly(StoredBalance(BigDecimal("1201.00"), LocalDate.of(2024, 6, 1)))
    }

    @ParameterizedTest
    @ValueSource(ints = [3, 4])
    fun `updates every deposit across chunks of two`(depositCount: Int) {
        repeat(depositCount) { insertDeposit("basic", BigDecimal("1200.00"), LocalDate.of(2024, 1, 1)) }

        assertThat(mockMvc.post().uri("/time-deposits/balance-updates?asOfDate=2024-06-01"))
            .hasStatus(HttpStatus.NO_CONTENT)

        assertThat(storedBalances()).containsOnly(StoredBalance(BigDecimal("1201.00"), LocalDate.of(2024, 6, 1)))
            .hasSize(depositCount)
    }

    @Test
    fun `two parallel updates both add interest without overwriting each other`() {
        val depositCount = 300
        jdbcClient.sql(
            """
                insert into "timeDeposits" ("planType", "balance", "openedDate")
                select 'basic', 1200.00, date '2024-01-01' from generate_series(1, $depositCount)
            """.trimIndent(),
        ).update()

        CompletableFuture.allOf(*Array(2) { CompletableFuture.runAsync(::updateBalancesOnFirstOfJune) }).join()

        assertThat(storedBalances()).containsOnly(StoredBalance(BigDecimal("1202.00"), LocalDate.of(2024, 6, 1)))
            .hasSize(depositCount)
    }

    private fun updateBalancesOnFirstOfJune() {
        assertThat(mockMvc.post().uri("/time-deposits/balance-updates?asOfDate=2024-06-01"))
            .hasStatus(HttpStatus.NO_CONTENT)
    }

    private fun insertDeposit(
        planType: String,
        balance: BigDecimal,
        openedDate: LocalDate,
        lastInterestAppliedDate: LocalDate? = null,
    ): Int = insertReturningId(
        """
            insert into "timeDeposits" ("planType", "balance", "openedDate", "lastInterestAppliedDate")
            values (:planType, :balance, :openedDate, :lastInterestAppliedDate)
        """.trimIndent(),
        mapOf(
            "planType" to planType,
            "balance" to balance,
            "openedDate" to openedDate,
            "lastInterestAppliedDate" to lastInterestAppliedDate,
        ),
    )

    private fun insertWithdrawal(timeDepositId: Int, amount: BigDecimal, date: LocalDate): Int = insertReturningId(
        """
            insert into "withdrawals" ("timeDepositId", "amount", "date")
            values (:timeDepositId, :amount, :date)
        """.trimIndent(),
        mapOf("timeDepositId" to timeDepositId, "amount" to amount, "date" to date),
    )

    private fun insertReturningId(sql: String, parameters: Map<String, Any?>): Int {
        val keyHolder = GeneratedKeyHolder()
        jdbcClient.sql(sql).params(parameters).update(keyHolder, "id")
        return checkNotNull(keyHolder.key).toInt()
    }

    private fun storedBalances(): List<StoredBalance> =
        jdbcClient.sql("""select "balance", "lastInterestAppliedDate" from "timeDeposits" order by "id"""")
            .query { row, _ -> StoredBalance(row.getBigDecimal(1), row.getDate(2)?.toLocalDate()) }
            .list()

    private data class StoredBalance(val balance: BigDecimal, val lastInterestAppliedDate: LocalDate?)

    @TestConfiguration(proxyBeanMethods = false)
    class Config {
        @Bean
        @Primary
        fun fixedClock(): Clock = Clock.fixed(Instant.parse("2024-06-01T10:00:00Z"), ZoneOffset.UTC)
    }
}
