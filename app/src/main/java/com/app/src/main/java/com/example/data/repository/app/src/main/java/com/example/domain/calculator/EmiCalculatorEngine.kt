package com.example.domain.calculator

import com.example.domain.model.AmortizationRow
import com.example.domain.model.CategoryPreset
import com.example.domain.model.ExtraCharges
import com.example.domain.model.InterestMethod
import com.example.domain.model.LoanCalculationResult
import com.example.domain.model.LoanCategory
import com.example.domain.model.LoanInput
import com.example.domain.model.ProcessingFeeMode
import com.example.domain.model.YearlyAmortizationSummary
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

object EmiCalculatorEngine {

  private const val EPSILON = 1e-6

  fun getPreset(category: LoanCategory): CategoryPreset {
    return when (category) {
      LoanCategory.BIKE ->
        CategoryPreset(
          category = category,
          vehiclePrice = 120000.0,
          downPaymentPercent = 20.0,
          annualInterestRate = 14.0,
          tenureYears = 3,
          tenureMonths = 0,
          processingFeePercent = 1.5,
          insuranceCharges = 4500.0,
          rtoCharges = 8500.0,
          documentationCharges = 1000.0,
        )
      LoanCategory.CAR ->
        CategoryPreset(
          category = category,
          vehiclePrice = 1000000.0,
          downPaymentPercent = 20.0,
          annualInterestRate = 14.0,
          tenureYears = 5,
          tenureMonths = 0,
          processingFeePercent = 1.0,
          insuranceCharges = 28000.0,
          rtoCharges = 65000.0,
          documentationCharges = 3500.0,
        )
      LoanCategory.HOME ->
        CategoryPreset(
          category = category,
          vehiclePrice = 5000000.0,
          downPaymentPercent = 20.0,
          annualInterestRate = 8.75,
          tenureYears = 20,
          tenureMonths = 0,
          processingFeePercent = 0.5,
          insuranceCharges = 0.0,
          rtoCharges = 0.0,
          documentationCharges = 10000.0,
        )
      LoanCategory.PERSONAL ->
        CategoryPreset(
          category = category,
          vehiclePrice = 300000.0,
          downPaymentPercent = 0.0,
          annualInterestRate = 14.0,
          tenureYears = 3,
          tenureMonths = 0,
          processingFeePercent = 2.0,
          insuranceCharges = 0.0,
          rtoCharges = 0.0,
          documentationCharges = 1500.0,
        )
      LoanCategory.BUSINESS ->
        CategoryPreset(
          category = category,
          vehiclePrice = 1500000.0,
          downPaymentPercent = 10.0,
          annualInterestRate = 13.5,
          tenureYears = 4,
          tenureMonths = 0,
          processingFeePercent = 1.5,
          insuranceCharges = 0.0,
          rtoCharges = 0.0,
          documentationCharges = 5000.0,
        )
      LoanCategory.EDUCATION ->
        CategoryPreset(
          category = category,
          vehiclePrice = 800000.0,
          downPaymentPercent = 10.0,
          annualInterestRate = 10.5,
          tenureYears = 7,
          tenureMonths = 0,
          processingFeePercent = 0.5,
          insuranceCharges = 0.0,
          rtoCharges = 0.0,
          documentationCharges = 2000.0,
        )
      LoanCategory.CUSTOM ->
        CategoryPreset(
          category = category,
          vehiclePrice = 500000.0,
          downPaymentPercent = 20.0,
          annualInterestRate = 14.0,
          tenureYears = 3,
          tenureMonths = 0,
          processingFeePercent = 1.0,
          insuranceCharges = 0.0,
          rtoCharges = 0.0,
          documentationCharges = 0.0,
        )
    }
  }

  fun calculate(input: LoanInput): LoanCalculationResult {
    val safePrice = input.vehiclePrice.coerceAtLeast(0.0)
    val safeDownPayment = input.downPaymentAmount.coerceIn(0.0, safePrice)
    val downPaymentPercent =
      if (safePrice > 0.0) (safeDownPayment / safePrice) * 100.0 else 0.0
    val principal = (safePrice - safeDownPayment).coerceAtLeast(0.0)

    val safeAnnualRate = input.annualInterestRate.coerceIn(0.0, 200.0)
    val monthlyRatePercent = safeAnnualRate / 12.0
    val monthlyRateDecimal = monthlyRatePercent / 100.0

    val safeYears = input.tenureYears.coerceIn(0, 50)
    val safeMonths = input.tenureMonths.coerceIn(0, 600)
    val safeDays = input.tenureDays.coerceIn(0, 36500)

    val baseMonths = safeYears * 12 + safeMonths
    val exactMonths = (baseMonths + (safeDays / 30.0)).coerceAtLeast(0.0)
    val totalDays = safeYears * 365 + safeMonths * 30 + safeDays

    val processingFeeAmount =
      when (input.extraCharges.processingFeeMode) {
        ProcessingFeeMode.RUPEES -> input.extraCharges.processingFeeValue.coerceAtLeast(0.0)
        ProcessingFeeMode.PERCENT ->
          principal * (input.extraCharges.processingFeeValue.coerceIn(0.0, 100.0) / 100.0)
      }
    val insurance = input.extraCharges.insuranceCharges.coerceAtLeast(0.0)
    val rto = input.extraCharges.rtoCharges.coerceAtLeast(0.0)
    val docs = input.extraCharges.documentationCharges.coerceAtLeast(0.0)
    val other = input.extraCharges.otherCharges.coerceAtLeast(0.0)
    val totalExtraCharges = processingFeeAmount + insurance + rto + docs + other

    if (principal <= EPSILON || exactMonths <= EPSILON) {
      val upfront = safeDownPayment + totalExtraCharges
      val totalPurchase = safePrice + totalExtraCharges
      return LoanCalculationResult(
        vehiclePrice = safePrice,
        downPaymentAmount = safeDownPayment,
        downPaymentPercent = downPaymentPercent,
        principalAmount = principal,
        annualInterestRate = safeAnnualRate,
        monthlyInterestRate = monthlyRatePercent,
        interestMethod = input.interestMethod,
        totalMonthsExact = exactMonths,
        totalTenureDays = totalDays,
        monthlyEmi = 0.0,
        totalInterest = 0.0,
        totalRepayment = principal,
        processingFeeAmount = processingFeeAmount,
        insuranceCharges = insurance,
        rtoCharges = rto,
        documentationCharges = docs,
        otherCharges = other,
        totalExtraCharges = totalExtraCharges,
        upfrontCashRequired = upfront,
        totalPurchaseCost = totalPurchase,
        effectiveReducingApr = 0.0,
        amortizationSchedule = emptyList(),
        yearlySummary = emptyList(),
      )
    }

    val monthlyEmi: Double
    val totalRepayment: Double
    val totalInterest: Double
    val schedule: List<AmortizationRow>
    val effectiveApr: Double

    when (input.interestMethod) {
      InterestMethod.REDUCING -> {
        if (monthlyRateDecimal <= EPSILON) {
          monthlyEmi = principal / exactMonths
          totalRepayment = principal
          totalInterest = 0.0
          effectiveApr = 0.0
        } else {
          val factor = (1.0 + monthlyRateDecimal).pow(exactMonths)
          val denominator = (factor - 1.0).coerceAtLeast(EPSILON)
          monthlyEmi = (principal * monthlyRateDecimal * factor) / denominator
          totalRepayment = monthlyEmi * exactMonths
          totalInterest = (totalRepayment - principal).coerceAtLeast(0.0)
          effectiveApr = safeAnnualRate
        }
        schedule = buildReducingSchedule(principal, monthlyRateDecimal, exactMonths, monthlyEmi)
      }
      InterestMethod.FLAT -> {
        val tenureYears = exactMonths / 12.0
        totalInterest = principal * (safeAnnualRate / 100.0) * tenureYears
        totalRepayment = principal + totalInterest
        monthlyEmi = totalRepayment / exactMonths
        effectiveApr = solveEffectiveAnnualRate(principal, monthlyEmi, exactMonths)
        schedule = buildFlatSchedule(principal, totalInterest, exactMonths, monthlyEmi)
      }
    }

    val yearlySummary = buildYearlySummary(schedule)
    val upfrontCashRequired = safeDownPayment + totalExtraCharges
    val totalPurchaseCost = safeDownPayment + totalRepayment + totalExtraCharges

    return LoanCalculationResult(
      vehiclePrice = safePrice,
      downPaymentAmount = safeDownPayment,
      downPaymentPercent = downPaymentPercent,
      principalAmount = principal,
      annualInterestRate = safeAnnualRate,
      monthlyInterestRate = monthlyRatePercent,
      interestMethod = input.interestMethod,
      totalMonthsExact = exactMonths,
      totalTenureDays = totalDays,
      monthlyEmi = monthlyEmi,
      totalInterest = totalInterest,
      totalRepayment = totalRepayment,
      processingFeeAmount = processingFeeAmount,
      insuranceCharges = insurance,
      rtoCharges = rto,
      documentationCharges = docs,
      otherCharges = other,
      totalExtraCharges = totalExtraCharges,
      upfrontCashRequired = upfrontCashRequired,
      totalPurchaseCost = totalPurchaseCost,
      effectiveReducingApr = effectiveApr,
      amortizationSchedule = schedule,
      yearlySummary = yearlySummary,
    )
  }

  private fun buildReducingSchedule(
    principal: Double,
    monthlyRateDecimal: Double,
    exactMonths: Double,
    monthlyEmi: Double,
  ): List<AmortizationRow> {
    val rows = mutableListOf<AmortizationRow>()
    val wholeMonths = floor(exactMonths + EPSILON).toInt()
    val fractionalMonth = (exactMonths - wholeMonths).coerceAtLeast(0.0)
    var balance = principal

    for (month in 1..wholeMonths) {
      if (balance <= EPSILON) break
      val opening = balance
      val interest = opening * monthlyRateDecimal
      val isFinalWholeRow = (month == wholeMonths && fractionalMonth < 1e-4)
      val principalComponent: Double
      val emiValue: Double
      if (isFinalWholeRow) {
        principalComponent = opening
        emiValue = principalComponent + interest
        balance = 0.0
      } else {
        emiValue = monthlyEmi
        principalComponent = (emiValue - interest).coerceIn(0.0, opening)
        balance = (opening - principalComponent).coerceAtLeast(0.0)
      }
      rows.add(
        AmortizationRow(
          monthNumber = month,
          periodLabel = month.toString(),
          openingPrincipal = opening,
          emi = emiValue,
          principalPaid = principalComponent,
          interestPaid = interest,
          remainingBalance = balance,
        )
      )
    }

    if (fractionalMonth >= 1e-4 && balance > EPSILON) {
      val extraDays = (fractionalMonth * 30.0).roundToInt().coerceAtLeast(1)
      val opening = balance
      val interest = opening * monthlyRateDecimal * fractionalMonth
      val principalComponent = opening
      val emiValue = principalComponent + interest
      rows.add(
        AmortizationRow(
          monthNumber = wholeMonths + 1,
          periodLabel = "${wholeMonths + 1} (${extraDays}d)",
          openingPrincipal = opening,
          emi = emiValue,
          principalPaid = principalComponent,
          interestPaid = interest,
          remainingBalance = 0.0,
        )
      )
    }
    return rows
  }

  private fun buildFlatSchedule(
    principal: Double,
    totalInterest: Double,
    exactMonths: Double,
    monthlyEmi: Double,
  ): List<AmortizationRow> {
    val rows = mutableListOf<AmortizationRow>()
    val wholeMonths = floor(exactMonths + EPSILON).toInt()
    val fractionalMonth = (exactMonths - wholeMonths).coerceAtLeast(0.0)

    val principalPerMonth = principal / exactMonths
    val interestPerMonth = totalInterest / exactMonths
    var remainingPrincipal = principal
    var remainingInterest = totalInterest

    for (month in 1..wholeMonths) {
      if (remainingPrincipal <= EPSILON && remainingInterest <= EPSILON) break
      val opening = remainingPrincipal
      val isFinalWholeRow = (month == wholeMonths && fractionalMonth < 1e-4)
      val principalPaid: Double
      val interestPaid: Double
      val emiValue: Double

      if (isFinalWholeRow) {
        principalPaid = remainingPrincipal
        interestPaid = remainingInterest.coerceAtLeast(0.0)
        emiValue = principalPaid + interestPaid
        remainingPrincipal = 0.0
        remainingInterest = 0.0
      } else {
        principalPaid = principalPerMonth.coerceAtMost(remainingPrincipal)
        interestPaid = interestPerMonth.coerceAtMost(remainingInterest.coerceAtLeast(0.0))
        emiValue = monthlyEmi
        remainingPrincipal = (remainingPrincipal - principalPaid).coerceAtLeast(0.0)
        remainingInterest = (remainingInterest - interestPaid).coerceAtLeast(0.0)
      }

      rows.add(
        AmortizationRow(
          monthNumber = month,
          periodLabel = month.toString(),
          openingPrincipal = opening,
          emi = emiValue,
          principalPaid = principalPaid,
          interestPaid = interestPaid,
          remainingBalance = remainingPrincipal,
        )
      )
    }

    if (fractionalMonth >= 1e-4 && (remainingPrincipal > EPSILON || remainingInterest > EPSILON)) {
      val extraDays = (fractionalMonth * 30.0).roundToInt().coerceAtLeast(1)
      val opening = remainingPrincipal
      val principalPaid = remainingPrincipal
      val interestPaid = remainingInterest.coerceAtLeast(0.0)
      rows.add(
        AmortizationRow(
          monthNumber = wholeMonths + 1,
          periodLabel = "${wholeMonths + 1} (${extraDays}d)",
          openingPrincipal = opening,
          emi = principalPaid + interestPaid,
          principalPaid = principalPaid,
          interestPaid = interestPaid,
          remainingBalance = 0.0,
        )
      )
    }

    return rows
  }

  private fun buildYearlySummary(schedule: List<AmortizationRow>): List<YearlyAmortizationSummary> {
    if (schedule.isEmpty()) return emptyList()
    return schedule.chunked(12).mapIndexed { index, chunk ->
      YearlyAmortizationSummary(
        yearNumber = index + 1,
        openingPrincipal = chunk.first().openingPrincipal,
        totalEmiPaid = chunk.sumOf { it.emi },
        totalPrincipalPaid = chunk.sumOf { it.principalPaid },
        totalInterestPaid = chunk.sumOf { it.interestPaid },
        closingBalance = chunk.last().remainingBalance,
      )
    }
  }

  /**
   * Computes the equivalent reducing annual interest rate (APR) for a given monthly EMI,
   * principal, and tenure via bisection.
   */
  fun solveEffectiveAnnualRate(
    principal: Double,
    monthlyEmi: Double,
    exactMonths: Double,
  ): Double {
    if (principal <= EPSILON || exactMonths <= EPSILON) return 0.0
    val zeroInterestEmi = principal / exactMonths
    if (monthlyEmi <= zeroInterestEmi + EPSILON) return 0.0

    var low = 0.0
    var high = 1.0 // 100% monthly = 1200% annual upper bound
    repeat(60) {
      val mid = (low + high) / 2.0
      val factor = (1.0 + mid).pow(exactMonths)
      val computedEmi =
        if (abs(mid) < 1e-9) zeroInterestEmi else (principal * mid * factor) / (factor - 1.0)
      if (computedEmi > monthlyEmi) {
        high = mid
      } else {
        low = mid
      }
    }
    return ((low + high) / 2.0) * 12.0 * 100.0
  }

  /**
   * Reverse tenure calculation: Given Principal, Annual Interest Rate (reducing), and Target EMI,
   * returns exact months required, or null if Target EMI <= monthly interest (loan never amortizes).
   */
  fun calculateRequiredMonthsForTargetEmi(
    principal: Double,
    annualInterestRate: Double,
    targetEmi: Double,
  ): Double? {
    if (principal <= EPSILON || targetEmi <= EPSILON) return null
    val r = (annualInterestRate.coerceAtLeast(0.0) / 12.0) / 100.0
    if (r <= EPSILON) {
      return principal / targetEmi
    }
    val minInterestOnlyEmi = principal * r
    if (targetEmi <= minInterestOnlyEmi + 0.01) {
      return null
    }
    val numerator = ln(targetEmi / (targetEmi - minInterestOnlyEmi))
    val denominator = ln(1.0 + r)
    if (denominator <= EPSILON) return null
    return (numerator / denominator).coerceAtLeast(0.0)
  }

  fun calculateDownPaymentFromPercent(vehiclePrice: Double, percent: Double): Double {
    val safePrice = vehiclePrice.coerceAtLeast(0.0)
    val safePercent = percent.coerceIn(0.0, 100.0)
    return (safePrice * safePercent) / 100.0
  }

  fun calculatePercentFromDownPayment(vehiclePrice: Double, downPaymentAmount: Double): Double {
    val safePrice = vehiclePrice.coerceAtLeast(0.0)
    if (safePrice <= EPSILON) return 0.0
    return ((downPaymentAmount.coerceIn(0.0, safePrice)) / safePrice) * 100.0
  }

  fun quickCalculateFlatAndReducing(
    principal: Double,
    annualRate: Double,
    exactMonths: Double,
  ): Pair<LoanCalculationResult, LoanCalculationResult> {
    val reducing =
      calculate(
        LoanInput(
          vehiclePrice = principal,
          downPaymentAmount = 0.0,
          annualInterestRate = annualRate,
          interestMethod = InterestMethod.REDUCING,
          tenureYears = 0,
          tenureMonths = floor(exactMonths).toInt(),
          tenureDays = ((exactMonths - floor(exactMonths)) * 30.0).roundToInt(),
          extraCharges = ExtraCharges(processingFeeValue = 0.0),
        )
      )
    val flat =
      calculate(
        LoanInput(
          vehiclePrice = principal,
          downPaymentAmount = 0.0,
          annualInterestRate = annualRate,
          interestMethod = InterestMethod.FLAT,
          tenureYears = 0,
          tenureMonths = floor(exactMonths).toInt(),
          tenureDays = ((exactMonths - floor(exactMonths)) * 30.0).roundToInt(),
          extraCharges = ExtraCharges(processingFeeValue = 0.0),
        )
      )
    return reducing to flat
  }
}
