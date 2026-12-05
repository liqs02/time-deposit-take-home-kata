package org.ikigaidigital.web

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import org.ikigaidigital.application.TimeDepositService
import org.ikigaidigital.application.TimeDepositWithWithdrawals
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Clock
import java.time.LocalDate

@RestController
@RequestMapping("/time-deposits")
class TimeDepositController(
    private val service: TimeDepositService,
    private val clock: Clock,
) {
    @GetMapping
    @Operation(summary = "List all time deposits with their withdrawals")
    fun list(): List<TimeDepositResponse> = service.findAll().map(TimeDepositWithWithdrawals::toResponse)

    @PostMapping("/balance-updates")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Add one month of interest to every time deposit that earns it")
    fun updateBalances(
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Parameter(description = "Date the interest is calculated for, defaults to today")
        asOfDate: LocalDate = LocalDate.now(clock),
    ) {
        service.updateBalances(asOfDate)
    }
}
