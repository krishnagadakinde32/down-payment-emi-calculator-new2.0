package com.example.data.repository

import com.example.data.local.SavedCalculationDao
import com.example.data.local.SavedCalculationEntity
import com.example.domain.model.LoanCalculationResult
import com.example.domain.model.LoanInput
import kotlinx.coroutines.flow.Flow

class LoanRepository(private val dao: SavedCalculationDao) {

  val savedCalculations: Flow<List<SavedCalculationEntity>> = dao.observeAll()

  suspend fun saveCalculation(
    title: String,
    input: LoanInput,
    result: LoanCalculationResult,
  ): Long {
    val entity =
      SavedCalculationEntity(
        title = title.trim(),
        categoryKey = input.category.key,
        vehiclePrice = result.vehiclePrice,
        downPaymentAmount = result.downPaymentAmount,
        downPaymentPercent = result.downPaymentPercent,
        principalAmount = result.principalAmount,
        annualInterestRate = result.annualInterestRate,
        interestMethodKey = input.interestMethod.key,
        tenureYears = input.tenureYears,
        tenureMonths = input.tenureMonths,
        tenureDays = input.tenureDays,
        processingFeeValue = input.extraCharges.processingFeeValue,
        processingFeeModeKey = input.extraCharges.processingFeeMode.key,
        insuranceCharges = result.insuranceCharges,
        rtoCharges = result.rtoCharges,
        documentationCharges = result.documentationCharges,
        otherCharges = result.otherCharges,
        monthlyEmi = result.monthlyEmi,
        totalInterest = result.totalInterest,
        totalRepayment = result.totalRepayment,
        totalPurchaseCost = result.totalPurchaseCost,
      )
    return dao.insert(entity)
  }

  suspend fun deleteCalculation(id: Long) {
    dao.deleteById(id)
  }

  suspend fun deleteAllCalculations() {
    dao.deleteAll()
  }
}
