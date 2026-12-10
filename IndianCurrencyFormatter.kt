package com.example.domain.format

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object IndianCurrencyFormatter {

  fun formatRupees(amount: Double, includeDecimals: Boolean = false): String {
    val safeAmount = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
    val isNegative = safeAmount < -0.005
    val absVal = abs(safeAmount)

    val formattedNumber =
      if (includeDecimals) {
        val paiseTotal = (absVal * 100.0).roundToLong()
        val rupees = paiseTotal / 100
        val paise = paiseTotal % 100
        val grouped = formatIndianInteger(rupees)
        if (paise == 0L) grouped else "$grouped.${paise.toString().padStart(2, '0')}"
      } else {
        formatIndianInteger(absVal.roundToLong())
      }

    return if (isNegative) "-₹$formattedNumber" else "₹$formattedNumber"
  }

  fun formatIndianInteger(value: Long): String {
    val digits = abs(value).toString()
    if (digits.length <= 3) return digits
    val lastThree = digits.takeLast(3)
    val remaining = digits.dropLast(3)
    val sb = StringBuilder()
    var count = 0
    for (i in remaining.length - 1 downTo 0) {
      sb.append(remaining[i])
      count++
      if (count % 2 == 0 && i != 0) {
        sb.append(',')
      }
    }
    return sb.reverse().toString() + "," + lastThree
  }

  fun formatCompactRupees(amount: Double): String {
    val absVal = abs(amount)
    val prefix = if (amount < 0) "-₹" else "₹"
    return when {
      absVal >= 1_00_00_000.0 -> String.format(Locale.US, "%s%.2f Cr", prefix, absVal / 1_00_00_000.0)
      absVal >= 1_00_000.0 -> String.format(Locale.US, "%s%.2f L", prefix, absVal / 1_00_000.0)
      absVal >= 1_000.0 -> String.format(Locale.US, "%s%.1f K", prefix, absVal / 1_000.0)
      else -> formatRupees(amount)
    }
  }

  fun formatPercent(value: Double, decimals: Int = 2): String {
    val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
    val pattern = "%.${decimals}f"
    val raw = String.format(Locale.US, pattern, safe)
    val trimmed =
      if (raw.contains('.')) raw.trimEnd('0').trimEnd('.') else raw
    return "$trimmed%"
  }

  fun formatInputNumber(
    value: Double,
    allowDecimals: Boolean = true,
    maxDecimals: Int = 2,
  ): String {
    if (value <= 0.0) return "0"
    return if (!allowDecimals || abs(value - value.roundToLong()) < 1e-3) {
      value.roundToLong().toString()
    } else {
      String.format(Locale.US, "%.${maxDecimals}f", value).trimEnd('0').trimEnd('.')
    }
  }
}
