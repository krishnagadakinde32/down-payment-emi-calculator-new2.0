package com.example.domain.model

enum class LoanCategory(val key: String) {
  BIKE("bike"),
  CAR("car"),
  HOME("home"),
  PERSONAL("personal"),
  BUSINESS("business"),
  EDUCATION("education"),
  CUSTOM("custom");

  companion object {
    fun fromKey(key: String): LoanCategory = entries.firstOrNull { it.key == key } ?: CUSTOM
  }
}

enum class InterestMethod(val key: String) {
  REDUCING("reducing"),
  FLAT("flat");

  companion object {
    fun fromKey(key: String): InterestMethod = entries.firstOrNull { it.key == key } ?: REDUCING
  }
}

enum class RateInputMode {
  ANNUAL,
  MONTHLY,
}

enum class ProcessingFeeMode(val key: String) {
  RUPEES("rupees"),
  PERCENT("percent");

  companion object {
    fun fromKey(key: String): ProcessingFeeMode = entries.firstOrNull { it.key == key } ?: PERCENT
  }
}

enum class TenureInputMode {
  YEARS,
  MONTHS,
  DAYS,
  YEARS_MONTHS,
  CUSTOM,
}

enum class AppLanguage(val code: String) {
  ENGLISH("en"),
  HINDI("hi");

  companion object {
    fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
  }
}

enum class ThemeMode(val key: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromKey(key: String): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
  }
}

data class ExtraCharges(
  val processingFeeValue: Double = 1.0,
  val processingFeeMode: ProcessingFeeMode = ProcessingFeeMode.PERCENT,
  val insuranceCharges: Double = 0.0,
  val rtoCharges: Double = 0.0,
  val documentationCharges: Double = 0.0,
  val otherCharges: Double = 0.0,
)

data class LoanInput(
  val category: LoanCategory = LoanCategory.CAR,
  val vehiclePrice: Double = 1000000.0,
  val downPaymentAmount: Double = 200000.0,
  val annualInterestRate: Double = 14.0,
  val rateInputMode: RateInputMode = RateInputMode.ANNUAL,
  val interestMethod: InterestMethod = InterestMethod.REDUCING,
  val tenureYears: Int = 5,
  val tenureMonths: Int = 0,
  val tenureDays: Int = 0,
  val extraCharges: ExtraCharges = ExtraCharges(),
)

data class AmortizationRow(
  val monthNumber: Int,
  val periodLabel: String,
  val openingPrincipal: Double,
  val emi: Double,
  val principalPaid: Double,
  val interestPaid: Double,
  val remainingBalance: Double,
)

data class YearlyAmortizationSummary(
  val yearNumber: Int,
  val openingPrincipal: Double,
  val totalEmiPaid: Double,
  val totalPrincipalPaid: Double,
  val totalInterestPaid: Double,
  val closingBalance: Double,
)

data class LoanCalculationResult(
  val vehiclePrice: Double,
  val downPaymentAmount: Double,
  val downPaymentPercent: Double,
  val principalAmount: Double,
  val annualInterestRate: Double,
  val monthlyInterestRate: Double,
  val interestMethod: InterestMethod,
  val totalMonthsExact: Double,
  val totalTenureDays: Int,
  val monthlyEmi: Double,
  val totalInterest: Double,
  val totalRepayment: Double,
  val processingFeeAmount: Double,
  val insuranceCharges: Double,
  val rtoCharges: Double,
  val documentationCharges: Double,
  val otherCharges: Double,
  val totalExtraCharges: Double,
  val upfrontCashRequired: Double,
  val totalPurchaseCost: Double,
  val effectiveReducingApr: Double,
  val amortizationSchedule: List<AmortizationRow>,
  val yearlySummary: List<YearlyAmortizationSummary>,
)

data class LoanComparisonOffer(
  val id: String,
  val offerName: String,
  val category: LoanCategory = LoanCategory.CAR,
  val vehiclePrice: Double = 1000000.0,
  val downPaymentAmount: Double = 200000.0,
  val annualInterestRate: Double = 14.0,
  val interestMethod: InterestMethod = InterestMethod.REDUCING,
  val tenureYears: Int = 5,
  val tenureMonths: Int = 0,
  val processingFeeAmount: Double = 5000.0,
)

data class LoanComparisonResult(
  val offer: LoanComparisonOffer,
  val calculation: LoanCalculationResult,
)

data class CategoryPreset(
  val category: LoanCategory,
  val vehiclePrice: Double,
  val downPaymentPercent: Double,
  val annualInterestRate: Double,
  val tenureYears: Int,
  val tenureMonths: Int,
  val processingFeePercent: Double,
  val insuranceCharges: Double,
  val rtoCharges: Double,
  val documentationCharges: Double,
)
