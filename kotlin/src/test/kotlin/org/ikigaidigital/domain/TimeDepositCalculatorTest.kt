package org.ikigaidigital.domain

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.LocalDate

private val OPENED_DATE = LocalDate.of(2024, 1, 1)

class TimeDepositCalculatorTest {
    private val calculator = TimeDepositCalculator()

    @ParameterizedTest
    @CsvSource(
        "2024-01-31, 1200.0,",
        "2024-02-01, 1201.0, 2024-02-01",
    )
    fun `basic earns one percent a year only after thirty days`(
        asOfDate: LocalDate,
        expectedBalance: Double,
        expectedDate: LocalDate?,
    ) {
        assertUpdated("basic", asOfDate, expectedBalance, expectedDate)
    }

    @ParameterizedTest
    @CsvSource(
        "2024-01-31, 1200.0,",
        "2024-02-01, 1203.0, 2024-02-01",
        "2024-12-31, 1203.0, 2024-12-31",
        "2025-01-01, 1200.0,",
    )
    fun `student earns three percent a year from day thirty one to day three hundred sixty five`(
        asOfDate: LocalDate,
        expectedBalance: Double,
        expectedDate: LocalDate?,
    ) {
        assertUpdated("student", asOfDate, expectedBalance, expectedDate)
    }

    @ParameterizedTest
    @CsvSource(
        "2024-02-15, 1200.0,",
        "2024-02-16, 1205.0, 2024-02-16",
    )
    fun `premium earns five percent a year only after forty five days`(
        asOfDate: LocalDate,
        expectedBalance: Double,
        expectedDate: LocalDate?,
    ) {
        assertUpdated("premium", asOfDate, expectedBalance, expectedDate)
    }

    @Test
    fun `unknown plan type earns nothing`() {
        assertUpdated("gold", LocalDate.of(2024, 6, 1), expectedBalance = 1200.0, expectedDate = null)
    }

    @ParameterizedTest
    @CsvSource(
        "150.0, 150.13",
        "18.0, 18.01",
    )
    fun `rounds the binary value of the interest half up to cents`(balance: Double, expectedBalance: Double) {
        val deposit = TimeDeposit(1, "basic", balance, OPENED_DATE)

        calculator.updateBalance(listOf(deposit), LocalDate.of(2024, 6, 1))

        assertThat(deposit).isEqualTo(TimeDeposit(1, "basic", expectedBalance, OPENED_DATE, LocalDate.of(2024, 6, 1)))
    }

    @Test
    fun `stamps the date when interest rounds down to zero cents`() {
        val deposit = TimeDeposit(1, "basic", 0.5, OPENED_DATE)

        calculator.updateBalance(listOf(deposit), LocalDate.of(2024, 6, 1))

        assertThat(deposit).isEqualTo(TimeDeposit(1, "basic", 0.5, OPENED_DATE, LocalDate.of(2024, 6, 1)))
    }

    @Test
    fun `second run earns interest on the balance left by the first`() {
        val deposit = TimeDeposit(1, "premium", 1200.0, OPENED_DATE)

        calculator.updateBalance(listOf(deposit), LocalDate.of(2024, 3, 1))
        calculator.updateBalance(listOf(deposit), LocalDate.of(2024, 4, 1))

        assertThat(deposit).isEqualTo(TimeDeposit(1, "premium", 1210.02, OPENED_DATE, LocalDate.of(2024, 4, 1)))
    }

    @Test
    fun `deposit opened after the as-of date earns nothing`() {
        assertUpdated("basic", LocalDate.of(2023, 6, 1), expectedBalance = 1200.0, expectedDate = null)
    }

    @Test
    fun `updates every deposit in one call and stamps only those that earned interest`() {
        val asOfDate = LocalDate.of(2024, 6, 1)
        val deposits = listOf(
            TimeDeposit(1, "basic", 1200.0, OPENED_DATE),
            TimeDeposit(2, "student", 2400.0, LocalDate.of(2024, 3, 1)),
            TimeDeposit(3, "premium", 1200.0, LocalDate.of(2024, 5, 1)),
            TimeDeposit(4, "premium", 3600.0, OPENED_DATE),
        )

        calculator.updateBalance(deposits, asOfDate)

        assertThat(deposits).containsExactly(
            TimeDeposit(1, "basic", 1201.0, OPENED_DATE, asOfDate),
            TimeDeposit(2, "student", 2406.0, LocalDate.of(2024, 3, 1), asOfDate),
            TimeDeposit(3, "premium", 1200.0, LocalDate.of(2024, 5, 1)),
            TimeDeposit(4, "premium", 3615.0, OPENED_DATE, asOfDate),
        )
    }

    private fun assertUpdated(planType: String, asOfDate: LocalDate, expectedBalance: Double, expectedDate: LocalDate?) {
        val deposit = TimeDeposit(1, planType, 1200.0, OPENED_DATE)

        calculator.updateBalance(listOf(deposit), asOfDate)

        assertThat(deposit).isEqualTo(TimeDeposit(1, planType, expectedBalance, OPENED_DATE, expectedDate))
    }
}
