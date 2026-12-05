package org.ikigaidigital.domain

import java.math.BigDecimal
import java.math.RoundingMode

fun Double.toMoney(): BigDecimal = BigDecimal.valueOf(this).setScale(2, RoundingMode.HALF_UP)
