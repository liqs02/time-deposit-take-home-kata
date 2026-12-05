package org.ikigaidigital.domain

private const val MONTHS_PER_YEAR = 12

enum class InterestPlan(
    val planType: String,
    private val annualRate: Double,
    private val eligibleAgeInDays: LongRange,
) {
    BASIC("basic", annualRate = 0.01, eligibleAgeInDays = 31..Long.MAX_VALUE),
    STUDENT("student", annualRate = 0.03, eligibleAgeInDays = 31L..365L),
    PREMIUM("premium", annualRate = 0.05, eligibleAgeInDays = 46..Long.MAX_VALUE);

    fun monthlyInterest(balance: Double, ageInDays: Long): Double =
        if (ageInDays in eligibleAgeInDays) balance * annualRate / MONTHS_PER_YEAR else 0.0
}
