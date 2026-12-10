package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.ExtraCharges
import com.example.domain.model.InterestMethod
import com.example.domain.model.LoanCategory
import com.example.domain.model.LoanInput
import com.example.domain.model.ProcessingFeeMode
import com.example.domain.model.RateInputMode

@Entity(tableName = "saved_calculations")
data class SavedCalculationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val categoryKey: String,
  val vehiclePrice: Double,
  val downPaymentAmount: Double,
  val downPaymentPercent: Double,
  val principalAmount: Double,
  val annualInterestRate: Double,
  val interestMethodKey: String,
  val tenureYears: Int,
  val tenureMonths: Int,
  val tenureDays: Int,
  val processingFeeValue: Double,
  val processingFeeModeKey: String,
  val insuranceCharges: Double,
  val rtoCharges: Double,
  val documentationCharges: Double,
  val otherCharges: Double,
  val monthlyEmi: Double,
  val totalInterest: Double,
  val totalRepayment: Double,
  val totalPurchaseCost: Double,
  val createdAtMillis: Long = System.currentTimeMillis(),
) {
  fun toLoanInput(): LoanInput {
    return LoanInput(
      category = LoanCategory.fromKey(categoryKey),
      vehiclePrice = vehiclePrice,
      downPaymentAmount = downPaymentAmount,
      annualInterestRate = annualInterestRate,
      rateInputMode = RateInputMode.ANNUAL,
      interestMethod = InterestMethod.fromKey(interestMethodKey),
      tenureYears = tenureYears,
      tenureMonths = tenureMonths,
      tenureDays = tenureDays,
      extraCharges =
        ExtraCharges(
          processingFeeValue = processingFeeValue,
          processingFeeMode = ProcessingFeeMode.fromKey(processingFeeModeKey),
          insuranceCharges = insuranceCharges,
          rtoCharges = rtoCharges,
          documentationCharges = documentationCharges,
          otherCharges = otherCharges,
        ),
    )
  }
}
