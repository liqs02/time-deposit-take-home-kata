package org.ikigaidigital

import org.springframework.boot.fromApplication
import org.springframework.boot.with

fun main(args: Array<String>) {
    fromApplication<TimeDepositApplication>().with(PostgresContainerConfig::class).withAdditionalProfiles("local").run(*args)
}
