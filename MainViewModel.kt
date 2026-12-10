package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesDataSource
import com.example.data.local.SavedCalculationEntity
import com.example.data.repository.LoanRepository
import com.example.domain.calculator.EmiCalculatorEngine
import com.example.domain.format.IndianCurrencyFormatter
import com.example.domain.model.AppLanguage
import com.example.domain.model.ExtraCharges
import com.example.domain.model.InterestMethod
import com.example.domain.model.LoanCalculationResult
import com.example.domain.model.LoanCategory
import com.example.domain.model.LoanComparisonOffer
import com.example.domain.model.LoanComparisonResult
import com.example.domain.model.LoanInput
import com.example.domain.model.ProcessingFeeMode
import com.example.domain.model.RateInputMode
import com.example.domain.model.TenureInputMode
import com.example.domain.model.ThemeMode
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorFieldState(
  val category: LoanCategory = LoanCategory.CAR,
  val vehiclePriceText: String = "1000000",
  val downPaymentAmountText: String = "200000",
  val downPaymentPercentText: String = "20",
  val rateText: String = "14",
  val rateInputMode: RateInputMode = RateInputMode.ANNUAL,
  val isManualRateSelected: Boolean = false,
  val interestMethod: InterestMethod = InterestMethod.REDUCING,
  val tenureYearsText: String = "5",
  val tenureMonthsText: String = "0",
  val tenureDaysText: String = "0",
  val processingFeeText: String = "1",
  val processingFeeMode: ProcessingFeeMode = ProcessingFeeMode.PERCENT,
  val insuranceText: String = "0",
  val rtoText: String = "0",
  val documentationText: String = "0",
  val otherText: String = "0",
)

data class ValidationErrors(
  val priceError: Boolean = false,
  val downPaymentExceedsPrice: Boolean = false,
  val negativeFieldError: Boolean = false,
  val rateError: Boolean = false,
  val tenureZeroError: Boolean = false,
) {
  val hasAnyError: Boolean
    get() =
      priceError ||
        downPaymentExceedsPrice ||
        negativeFieldError ||
        rateError ||
        tenureZeroError
}

data class DownPaymentToolState(
  val assetPriceText: String = "1000000",
  val downPaymentAmountText: String = "200000",
  val downPaymentPercentText: String = "20",
  val upfrontChargesText: String = "35000",
)

data class InterestToolState(
  val principalText: String = "500000",
  val rateText: String = "14",
  val rateInputMode: RateInputMode = RateInputMode.ANNUAL,
  val isManualRateSelected: Boolean = false,
  val tenureYearsText: String = "3",
  val tenureMonthsText: String = "0",
  val isZeroInterest: Boolean = false,
)

data class TenureToolState(
  val mode: TenureInputMode = TenureInputMode.YEARS_MONTHS,
  val principalText: String = "500000",
  val annualRateText: String = "14",
  val yearsText: String = "3",
  val monthsText: String = "6",
  val daysText: String = "0",
  val targetEmiText: String = "15000",
)

class MainViewModel(
  private val loanRepository: LoanRepository,
  private val preferencesRepository: PreferencesDataSource,
) : ViewModel() {

  val themeMode: StateFlow<ThemeMode> =
    preferencesRepository.themeMode.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ThemeMode.SYSTEM,
    )

  val language: StateFlow<AppLanguage> =
    preferencesRepository.language.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = AppLanguage.ENGLISH,
    )

  val savedCalculations: StateFlow<List<SavedCalculationEntity>> =
    loanRepository.savedCalculations.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _fields = MutableStateFlow(CalculatorFieldState())
  val fields: StateFlow<CalculatorFieldState> = _fields.asStateFlow()

  private val _validationErrors = MutableStateFlow(ValidationErrors())
  val validationErrors: StateFlow<ValidationErrors> = _validationErrors.asStateFlow()

  private val _loanInput = MutableStateFlow(buildLoanInput(CalculatorFieldState()))
  val loanInput: StateFlow<LoanInput> = _loanInput.asStateFlow()

  private val _calculationResult =
    MutableStateFlow(EmiCalculatorEngine.calculate(_loanInput.value))
  val calculationResult: StateFlow<LoanCalculationResult> = _calculationResult.asStateFlow()

  private val _downPaymentTool = MutableStateFlow(DownPaymentToolState())
  val downPaymentTool: StateFlow<DownPaymentToolState> = _downPaymentTool.asStateFlow()

  private val _interestTool = MutableStateFlow(InterestToolState())
  val interestTool: StateFlow<InterestToolState> = _interestTool.asStateFlow()

  private val _tenureTool = MutableStateFlow(TenureToolState())
  val tenureTool: StateFlow<TenureToolState> = _tenureTool.asStateFlow()

  private val _compareOffers =
    MutableStateFlow(
      listOf(
        LoanComparisonOffer(
          id = "offer_1",
          offerName = "Bank Offer A",
          category = LoanCategory.CAR,
          vehiclePrice = 1000000.0,
          downPaymentAmount = 200000.0,
          annualInterestRate = 9.5,
          interestMethod = InterestMethod.REDUCING,
          tenureYears = 5,
          tenureMonths = 0,
          processingFeeAmount = 5000.0,
        ),
        LoanComparisonOffer(
          id = "offer_2",
          offerName = "Dealer Offer B",
          category = LoanCategory.CAR,
          vehiclePrice = 1000000.0,
          downPaymentAmount = 200000.0,
          annualInterestRate = 8.5,
          interestMethod = InterestMethod.FLAT,
          tenureYears = 5,
          tenureMonths = 0,
          processingFeeAmount = 10000.0,
        ),
      )
    )

  val comparisonResults: StateFlow<List<LoanComparisonResult>> =
    _compareOffers
      .combine(MutableStateFlow(Unit)) { offers, _ ->
        offers.map { offer ->
          val calc =
            EmiCalculatorEngine.calculate(
              LoanInput(
                category = offer.category,
                vehiclePrice = offer.vehiclePrice,
                downPaymentAmount = offer.downPaymentAmount,
                annualInterestRate = offer.annualInterestRate,
                interestMethod = offer.interestMethod,
                tenureYears = offer.tenureYears,
                tenureMonths = offer.tenureMonths,
                tenureDays = 0,
                extraCharges =
                  ExtraCharges(
                    processingFeeValue = offer.processingFeeAmount,
                    processingFeeMode = ProcessingFeeMode.RUPEES,
                  ),
              )
            )
          LoanComparisonResult(offer = offer, calculation = calc)
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  private fun sanitizeDecimalInput(raw: String): String {
    val filtered = raw.filter { it.isDigit() || it == '.' }
    val dotIndex = filtered.indexOf('.')
    return if (dotIndex == -1) {
      filtered.take(12)
    } else {
      val before = filtered.substring(0, dotIndex + 1)
      val after = filtered.substring(dotIndex + 1).replace(".", "").take(2)
      (before + after).take(14)
    }
  }

  private fun sanitizeRateInput(raw: String): String {
    val filtered = raw.filter { it.isDigit() || it == '.' }
    val dotIndex = filtered.indexOf('.')
    return if (dotIndex == -1) {
      filtered.take(6)
    } else {
      val before = filtered.substring(0, dotIndex + 1)
      val after = filtered.substring(dotIndex + 1).replace(".", "").take(4)
      (before + after).take(10)
    }
  }

  private fun sanitizeIntInput(raw: String, maxLen: Int = 4): String =
    raw.filter { it.isDigit() }.take(maxLen)

  private fun recomputeFromFields(updated: CalculatorFieldState) {
    _fields.value = updated
    val price = updated.vehiclePriceText.toDoubleOrNull()
    val downAmt = updated.downPaymentAmountText.toDoubleOrNull()
    val rawRate = updated.rateText.toDoubleOrNull()
    val annualRate =
      when {
        rawRate == null -> null
        updated.rateInputMode == RateInputMode.MONTHLY -> rawRate * 12.0
        else -> rawRate
      }
    val years = updated.tenureYearsText.toIntOrNull() ?: 0
    val months = updated.tenureMonthsText.toIntOrNull() ?: 0
    val days = updated.tenureDaysText.toIntOrNull() ?: 0

    val insurance = updated.insuranceText.toDoubleOrNull() ?: 0.0
    val rto = updated.rtoText.toDoubleOrNull() ?: 0.0
    val docs = updated.documentationText.toDoubleOrNull() ?: 0.0
    val other = updated.otherText.toDoubleOrNull() ?: 0.0
    val procFee = updated.processingFeeText.toDoubleOrNull() ?: 0.0

    val errors =
      ValidationErrors(
        priceError = price == null || price <= 0.0,
        downPaymentExceedsPrice = price != null && downAmt != null && downAmt > price,
        negativeFieldError =
          (downAmt ?: 0.0) < 0.0 ||
            insurance < 0.0 ||
            rto < 0.0 ||
            docs < 0.0 ||
            other < 0.0 ||
            procFee < 0.0,
        rateError =
          updated.rateText.isNotEmpty() &&
            (annualRate == null || annualRate < 0.0 || annualRate > 200.0),
        tenureZeroError = (years * 12 * 30 + months * 30 + days) <= 0,
      )
    _validationErrors.value = errors

    val input = buildLoanInput(updated)
    _loanInput.value = input
    _calculationResult.value = EmiCalculatorEngine.calculate(input)
  }

  private fun buildLoanInput(state: CalculatorFieldState): LoanInput {
    val price = (state.vehiclePriceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val downAmt = (state.downPaymentAmountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, price)
    val rawRate = (state.rateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val annualRate =
      if (state.rateInputMode == RateInputMode.MONTHLY) (rawRate * 12.0) else rawRate

    return LoanInput(
      category = state.category,
      vehiclePrice = price,
      downPaymentAmount = downAmt,
      annualInterestRate = annualRate.coerceIn(0.0, 200.0),
      rateInputMode = state.rateInputMode,
      interestMethod = state.interestMethod,
      tenureYears = (state.tenureYearsText.toIntOrNull() ?: 0).coerceIn(0, 50),
      tenureMonths = (state.tenureMonthsText.toIntOrNull() ?: 0).coerceIn(0, 600),
      tenureDays = (state.tenureDaysText.toIntOrNull() ?: 0).coerceIn(0, 36500),
      extraCharges =
        ExtraCharges(
          processingFeeValue = (state.processingFeeText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
          processingFeeMode = state.processingFeeMode,
          insuranceCharges = (state.insuranceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
          rtoCharges = (state.rtoText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
          documentationCharges =
            (state.documentationText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
          otherCharges = (state.otherText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        ),
    )
  }

  fun selectCategory(category: LoanCategory, applyPreset: Boolean = false) {
    if (!applyPreset) {
      recomputeFromFields(_fields.value.copy(category = category))
      return
    }
    val preset = EmiCalculatorEngine.getPreset(category)
    val downAmt =
      EmiCalculatorEngine.calculateDownPaymentFromPercent(
        preset.vehiclePrice,
        preset.downPaymentPercent,
      )
    val rateDisplay =
      if (_fields.value.rateInputMode == RateInputMode.MONTHLY) {
        IndianCurrencyFormatter.formatInputNumber(preset.annualInterestRate / 12.0, maxDecimals = 4)
      } else {
        IndianCurrencyFormatter.formatInputNumber(preset.annualInterestRate, maxDecimals = 4)
      }
    recomputeFromFields(
      _fields.value.copy(
        category = category,
        vehiclePriceText = IndianCurrencyFormatter.formatInputNumber(preset.vehiclePrice, false),
        downPaymentAmountText = IndianCurrencyFormatter.formatInputNumber(downAmt, false),
        downPaymentPercentText = IndianCurrencyFormatter.formatInputNumber(preset.downPaymentPercent),
        rateText = rateDisplay,
        isManualRateSelected = false,
        tenureYearsText = preset.tenureYears.toString(),
        tenureMonthsText = preset.tenureMonths.toString(),
        tenureDaysText = "0",
        processingFeeText = IndianCurrencyFormatter.formatInputNumber(preset.processingFeePercent),
        processingFeeMode = ProcessingFeeMode.PERCENT,
        insuranceText = IndianCurrencyFormatter.formatInputNumber(preset.insuranceCharges, false),
        rtoText = IndianCurrencyFormatter.formatInputNumber(preset.rtoCharges, false),
        documentationText =
          IndianCurrencyFormatter.formatInputNumber(preset.documentationCharges, false),
        otherText = "0",
      )
    )
  }

  fun updateVehiclePrice(raw: String) {
    val clean = sanitizeDecimalInput(raw)
    val newPrice = clean.toDoubleOrNull() ?: 0.0
    val currentPct = (_fields.value.downPaymentPercentText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val newDownAmt = EmiCalculatorEngine.calculateDownPaymentFromPercent(newPrice, currentPct)
    recomputeFromFields(
      _fields.value.copy(
        vehiclePriceText = clean,
        downPaymentAmountText =
          if (clean.isEmpty()) "0" else IndianCurrencyFormatter.formatInputNumber(newDownAmt, false),
      )
    )
  }

  fun updateDownPaymentAmount(raw: String) {
    val clean = sanitizeDecimalInput(raw)
    val price = _fields.value.vehiclePriceText.toDoubleOrNull() ?: 0.0
    val amt = clean.toDoubleOrNull() ?: 0.0
    val pct = EmiCalculatorEngine.calculatePercentFromDownPayment(price, amt)
    recomputeFromFields(
      _fields.value.copy(
        downPaymentAmountText = clean,
        downPaymentPercentText = IndianCurrencyFormatter.formatInputNumber(pct),
      )
    )
  }

  fun updateDownPaymentPercent(raw: String) {
    val clean = sanitizeDecimalInput(raw)
    val pct = (clean.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val price = _fields.value.vehiclePriceText.toDoubleOrNull() ?: 0.0
    val amt = EmiCalculatorEngine.calculateDownPaymentFromPercent(price, pct)
    recomputeFromFields(
      _fields.value.copy(
        downPaymentPercentText = clean,
        downPaymentAmountText = IndianCurrencyFormatter.formatInputNumber(amt, false),
      )
    )
  }

  fun updateRate(raw: String) {
    recomputeFromFields(
      _fields.value.copy(
        rateText = sanitizeRateInput(raw),
        isManualRateSelected = true,
      )
    )
  }

  fun selectPresetAnnualRate(annualRate: Double) {
    val displayRate =
      if (_fields.value.rateInputMode == RateInputMode.MONTHLY) {
        IndianCurrencyFormatter.formatInputNumber(annualRate / 12.0, maxDecimals = 4)
      } else {
        IndianCurrencyFormatter.formatInputNumber(annualRate, maxDecimals = 4)
      }
    recomputeFromFields(
      _fields.value.copy(
        rateText = displayRate,
        isManualRateSelected = false,
      )
    )
  }

  fun selectPresetMonthlyRate(monthlyRate: Double) {
    val displayRate =
      if (_fields.value.rateInputMode == RateInputMode.MONTHLY) {
        IndianCurrencyFormatter.formatInputNumber(monthlyRate, maxDecimals = 4)
      } else {
        IndianCurrencyFormatter.formatInputNumber(monthlyRate * 12.0, maxDecimals = 4)
      }
    recomputeFromFields(
      _fields.value.copy(
        rateText = displayRate,
        isManualRateSelected = false,
      )
    )
  }

  fun enableManualRateMode() {
    _fields.update { it.copy(isManualRateSelected = true) }
  }

  fun setRateInputMode(mode: RateInputMode) {
    val current = _fields.value
    if (current.rateInputMode == mode) return
    val newRateText =
      if (current.rateText.isBlank()) {
        ""
      } else {
        val oldRate = current.rateText.toDoubleOrNull() ?: 0.0
        val converted =
          when (mode) {
            RateInputMode.MONTHLY -> oldRate / 12.0
            RateInputMode.ANNUAL -> oldRate * 12.0
          }
        IndianCurrencyFormatter.formatInputNumber(converted, maxDecimals = 4)
      }
    recomputeFromFields(
      current.copy(
        rateInputMode = mode,
        rateText = newRateText,
      )
    )
  }

  fun setInterestMethod(method: InterestMethod) {
    recomputeFromFields(_fields.value.copy(interestMethod = method))
  }

  fun updateTenureYears(raw: String) {
    recomputeFromFields(_fields.value.copy(tenureYearsText = sanitizeIntInput(raw, 2)))
  }

  fun updateTenureMonths(raw: String) {
    recomputeFromFields(_fields.value.copy(tenureMonthsText = sanitizeIntInput(raw, 3)))
  }

  fun updateTenureDays(raw: String) {
    recomputeFromFields(_fields.value.copy(tenureDaysText = sanitizeIntInput(raw, 4)))
  }

  fun updateProcessingFee(raw: String) {
    recomputeFromFields(_fields.value.copy(processingFeeText = sanitizeDecimalInput(raw)))
  }

  fun setProcessingFeeMode(mode: ProcessingFeeMode) {
    recomputeFromFields(_fields.value.copy(processingFeeMode = mode))
  }

  fun updateInsurance(raw: String) {
    recomputeFromFields(_fields.value.copy(insuranceText = sanitizeDecimalInput(raw)))
  }

  fun updateRto(raw: String) {
    recomputeFromFields(_fields.value.copy(rtoText = sanitizeDecimalInput(raw)))
  }

  fun updateDocumentation(raw: String) {
    recomputeFromFields(_fields.value.copy(documentationText = sanitizeDecimalInput(raw)))
  }

  fun updateOtherCharges(raw: String) {
    recomputeFromFields(_fields.value.copy(otherText = sanitizeDecimalInput(raw)))
  }

  fun resetCalculator() {
    recomputeFromFields(CalculatorFieldState())
  }

  // --- Tools: Down Payment Calculator ---
  fun updateDpToolPrice(raw: String) {
    val clean = sanitizeDecimalInput(raw)
    val price = clean.toDoubleOrNull() ?: 0.0
    val pct = (_downPaymentTool.value.downPaymentPercentText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val amt = EmiCalculatorEngine.calculateDownPaymentFromPercent(price, pct)
    _downPaymentTool.update {
      it.copy(
        assetPriceText = clean,
        downPaymentAmountText = IndianCurrencyFormatter.formatInputNumber(amt, false),
      )
    }
  }

  fun updateDpToolAmount(raw: String) {
    val clean = sanitizeDecimalInput(raw)
    val price = _downPaymentTool.value.assetPriceText.toDoubleOrNull() ?: 0.0
    val amt = clean.toDoubleOrNull() ?: 0.0
    val pct = EmiCalculatorEngine.calculatePercentFromDownPayment(price, amt)
    _downPaymentTool.update {
      it.copy(
        downPaymentAmountText = clean,
        downPaymentPercentText = IndianCurrencyFormatter.formatInputNumber(pct),
      )
    }
  }

  fun updateDpToolPercent(raw: String) {
    val clean = sanitizeDecimalInput(raw)
    val price = _downPaymentTool.value.assetPriceText.toDoubleOrNull() ?: 0.0
    val pct = (clean.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val amt = EmiCalculatorEngine.calculateDownPaymentFromPercent(price, pct)
    _downPaymentTool.update {
      it.copy(
        downPaymentPercentText = clean,
        downPaymentAmountText = IndianCurrencyFormatter.formatInputNumber(amt, false),
      )
    }
  }

  fun updateDpToolCharges(raw: String) {
    _downPaymentTool.update { it.copy(upfrontChargesText = sanitizeDecimalInput(raw)) }
  }

  fun applyDpToolToCalculator() {
    val tool = _downPaymentTool.value
    val price = (tool.assetPriceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val down = (tool.downPaymentAmountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, price)
    val pct = EmiCalculatorEngine.calculatePercentFromDownPayment(price, down)
    recomputeFromFields(
      _fields.value.copy(
        vehiclePriceText = IndianCurrencyFormatter.formatInputNumber(price, false),
        downPaymentAmountText = IndianCurrencyFormatter.formatInputNumber(down, false),
        downPaymentPercentText = IndianCurrencyFormatter.formatInputNumber(pct),
      )
    )
  }

  // --- Tools: Interest Rate Calculator ---
  fun updateInterestToolPrincipal(raw: String) {
    _interestTool.update { it.copy(principalText = sanitizeDecimalInput(raw)) }
  }

  fun updateInterestToolRate(raw: String) {
    _interestTool.update {
      it.copy(
        rateText = sanitizeRateInput(raw),
        isZeroInterest = false,
        isManualRateSelected = true,
      )
    }
  }

  fun selectInterestToolPresetAnnualRate(annualRate: Double) {
    val cur = _interestTool.value
    val displayRate =
      if (cur.rateInputMode == RateInputMode.MONTHLY) {
        IndianCurrencyFormatter.formatInputNumber(annualRate / 12.0, maxDecimals = 4)
      } else {
        IndianCurrencyFormatter.formatInputNumber(annualRate, maxDecimals = 4)
      }
    _interestTool.update {
      it.copy(
        rateText = displayRate,
        isZeroInterest = annualRate == 0.0,
        isManualRateSelected = false,
      )
    }
  }

  fun selectInterestToolPresetMonthlyRate(monthlyRate: Double) {
    val cur = _interestTool.value
    val displayRate =
      if (cur.rateInputMode == RateInputMode.MONTHLY) {
        IndianCurrencyFormatter.formatInputNumber(monthlyRate, maxDecimals = 4)
      } else {
        IndianCurrencyFormatter.formatInputNumber(monthlyRate * 12.0, maxDecimals = 4)
      }
    _interestTool.update {
      it.copy(
        rateText = displayRate,
        isZeroInterest = monthlyRate == 0.0,
        isManualRateSelected = false,
      )
    }
  }

  fun enableInterestToolManualRate() {
    _interestTool.update { it.copy(isManualRateSelected = true, isZeroInterest = false) }
  }

  fun setInterestToolMode(mode: RateInputMode) {
    val cur = _interestTool.value
    if (cur.rateInputMode == mode) return
    val newRateText =
      if (cur.rateText.isBlank()) {
        ""
      } else {
        val old = cur.rateText.toDoubleOrNull() ?: 0.0
        val converted = if (mode == RateInputMode.MONTHLY) old / 12.0 else old * 12.0
        IndianCurrencyFormatter.formatInputNumber(converted, maxDecimals = 4)
      }
    _interestTool.update {
      it.copy(
        rateInputMode = mode,
        rateText = newRateText,
      )
    }
  }

  fun toggleInterestToolZeroRate(enabled: Boolean) {
    _interestTool.update { cur ->
      val restoredRate =
        if (cur.rateInputMode == RateInputMode.MONTHLY) {
          IndianCurrencyFormatter.formatInputNumber(14.0 / 12.0, maxDecimals = 4)
        } else {
          "14"
        }
      cur.copy(
        isZeroInterest = enabled,
        isManualRateSelected = false,
        rateText = if (enabled) "0" else restoredRate,
      )
    }
  }

  fun updateInterestToolYears(raw: String) {
    _interestTool.update { it.copy(tenureYearsText = sanitizeIntInput(raw, 2)) }
  }

  fun updateInterestToolMonths(raw: String) {
    _interestTool.update { it.copy(tenureMonthsText = sanitizeIntInput(raw, 3)) }
  }

  fun applyInterestToolToCalculator() {
    val tool = _interestTool.value
    val principal = (tool.principalText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val rateDisplay =
      if (tool.isZeroInterest) "0" else tool.rateText.ifBlank { "0" }
    recomputeFromFields(
      _fields.value.copy(
        vehiclePriceText = IndianCurrencyFormatter.formatInputNumber(principal, false),
        downPaymentAmountText = "0",
        downPaymentPercentText = "0",
        rateText = rateDisplay,
        rateInputMode = tool.rateInputMode,
        isManualRateSelected = tool.isManualRateSelected,
        tenureYearsText = tool.tenureYearsText.ifBlank { "0" },
        tenureMonthsText = tool.tenureMonthsText.ifBlank { "0" },
        tenureDaysText = "0",
      )
    )
  }

  // --- Tools: Tenure Calculator ---
  fun setTenureToolMode(mode: TenureInputMode) {
    _tenureTool.update {
      when (mode) {
        TenureInputMode.YEARS -> it.copy(mode = mode, monthsText = "0", daysText = "0")
        TenureInputMode.MONTHS -> it.copy(mode = mode, yearsText = "0", daysText = "0")
        TenureInputMode.DAYS -> it.copy(mode = mode, yearsText = "0", monthsText = "0")
        TenureInputMode.YEARS_MONTHS -> it.copy(mode = mode, daysText = "0")
        TenureInputMode.CUSTOM -> it.copy(mode = mode)
      }
    }
  }

  fun updateTenureToolPrincipal(raw: String) {
    _tenureTool.update { it.copy(principalText = sanitizeDecimalInput(raw)) }
  }

  fun updateTenureToolRate(raw: String) {
    _tenureTool.update { it.copy(annualRateText = sanitizeDecimalInput(raw)) }
  }

  fun updateTenureToolYears(raw: String) {
    _tenureTool.update { it.copy(yearsText = sanitizeIntInput(raw, 2)) }
  }

  fun updateTenureToolMonths(raw: String) {
    _tenureTool.update { it.copy(monthsText = sanitizeIntInput(raw, 3)) }
  }

  fun updateTenureToolDays(raw: String) {
    _tenureTool.update { it.copy(daysText = sanitizeIntInput(raw, 4)) }
  }

  fun updateTenureToolTargetEmi(raw: String) {
    _tenureTool.update { it.copy(targetEmiText = sanitizeDecimalInput(raw)) }
  }

  fun applyTenureToolToCalculator() {
    val t = _tenureTool.value
    recomputeFromFields(
      _fields.value.copy(
        tenureYearsText = t.yearsText.ifBlank { "0" },
        tenureMonthsText = t.monthsText.ifBlank { "0" },
        tenureDaysText = t.daysText.ifBlank { "0" },
      )
    )
  }

  // --- Compare Offers ---
  fun addCompareOffer() {
    _compareOffers.update { list ->
      if (list.size >= 4) return@update list
      val index = list.size + 1
      val letter = ('A'.code + list.size).toChar()
      list +
        LoanComparisonOffer(
          id = "offer_${System.currentTimeMillis()}_$index",
          offerName = "Offer $letter",
          category = _loanInput.value.category,
          vehiclePrice = _loanInput.value.vehiclePrice,
          downPaymentAmount = _loanInput.value.downPaymentAmount,
          annualInterestRate = _loanInput.value.annualInterestRate,
          interestMethod = _loanInput.value.interestMethod,
          tenureYears = _loanInput.value.tenureYears,
          tenureMonths = _loanInput.value.tenureMonths,
          processingFeeAmount = _calculationResult.value.processingFeeAmount,
        )
    }
  }

  fun importCurrentLoanToCompare() {
    val input = _loanInput.value
    val result = _calculationResult.value
    val letter = ('A'.code + _compareOffers.value.size).toChar()
    val newOffer =
      LoanComparisonOffer(
        id = "offer_${System.currentTimeMillis()}",
        offerName = "Current (${input.category.name.lowercase().replaceFirstChar { it.uppercase() }} $letter)",
        category = input.category,
        vehiclePrice = input.vehiclePrice,
        downPaymentAmount = input.downPaymentAmount,
        annualInterestRate = input.annualInterestRate,
        interestMethod = input.interestMethod,
        tenureYears = input.tenureYears,
        tenureMonths = input.tenureMonths + (input.tenureDays / 30),
        processingFeeAmount = result.totalExtraCharges,
      )
    _compareOffers.update { list ->
      if (list.size >= 4) list.dropLast(1) + newOffer else list + newOffer
    }
  }

  fun addSavedCalculationToCompare(saved: SavedCalculationEntity) {
    val newOffer =
      LoanComparisonOffer(
        id = "saved_${saved.id}_${System.currentTimeMillis()}",
        offerName = saved.title.take(18),
        category = LoanCategory.fromKey(saved.categoryKey),
        vehiclePrice = saved.vehiclePrice,
        downPaymentAmount = saved.downPaymentAmount,
        annualInterestRate = saved.annualInterestRate,
        interestMethod = InterestMethod.fromKey(saved.interestMethodKey),
        tenureYears = saved.tenureYears,
        tenureMonths = saved.tenureMonths + (saved.tenureDays / 30),
        processingFeeAmount =
          saved.insuranceCharges +
            saved.rtoCharges +
            saved.documentationCharges +
            saved.otherCharges,
      )
    _compareOffers.update { list ->
      if (list.size >= 4) list.dropLast(1) + newOffer else list + newOffer
    }
  }

  fun updateCompareOffer(updated: LoanComparisonOffer) {
    _compareOffers.update { list -> list.map { if (it.id == updated.id) updated else it } }
  }

  fun removeCompareOffer(offerId: String) {
    _compareOffers.update { list ->
      if (list.size <= 1) list else list.filterNot { it.id == offerId }
    }
  }

  // --- Saved Calculations ---
  fun saveCurrentCalculation(title: String) {
    val safeTitle =
      title.trim().ifEmpty {
        "${_loanInput.value.category.name.lowercase().replaceFirstChar { it.uppercase() }} Loan"
      }
    viewModelScope.launch {
      loanRepository.saveCalculation(
        title = safeTitle,
        input = _loanInput.value,
        result = _calculationResult.value,
      )
    }
  }

  fun loadSavedCalculation(entity: SavedCalculationEntity) {
    val input = entity.toLoanInput()
    val pct =
      EmiCalculatorEngine.calculatePercentFromDownPayment(
        input.vehiclePrice,
        input.downPaymentAmount,
      )
    recomputeFromFields(
      CalculatorFieldState(
        category = input.category,
        vehiclePriceText = IndianCurrencyFormatter.formatInputNumber(input.vehiclePrice, false),
        downPaymentAmountText =
          IndianCurrencyFormatter.formatInputNumber(input.downPaymentAmount, false),
        downPaymentPercentText = IndianCurrencyFormatter.formatInputNumber(pct),
        rateText =
          IndianCurrencyFormatter.formatInputNumber(input.annualInterestRate, maxDecimals = 4),
        rateInputMode = RateInputMode.ANNUAL,
        interestMethod = input.interestMethod,
        tenureYearsText = input.tenureYears.toString(),
        tenureMonthsText = input.tenureMonths.toString(),
        tenureDaysText = input.tenureDays.toString(),
        processingFeeText =
          IndianCurrencyFormatter.formatInputNumber(input.extraCharges.processingFeeValue),
        processingFeeMode = input.extraCharges.processingFeeMode,
        insuranceText =
          IndianCurrencyFormatter.formatInputNumber(input.extraCharges.insuranceCharges, false),
        rtoText = IndianCurrencyFormatter.formatInputNumber(input.extraCharges.rtoCharges, false),
        documentationText =
          IndianCurrencyFormatter.formatInputNumber(
            input.extraCharges.documentationCharges,
            false,
          ),
        otherText = IndianCurrencyFormatter.formatInputNumber(input.extraCharges.otherCharges, false),
      )
    )
  }

  fun deleteSavedCalculation(id: Long) {
    viewModelScope.launch { loanRepository.deleteCalculation(id) }
  }

  fun deleteAllSavedCalculations() {
    viewModelScope.launch { loanRepository.deleteAllCalculations() }
  }

  // --- Preferences ---
  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { preferencesRepository.setLanguage(language) }
  }

  fun toggleLanguageQuick() {
    val next = if (language.value == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
    setLanguage(next)
  }

  class Factory(
    private val loanRepository: LoanRepository,
    private val preferencesRepository: PreferencesDataSource,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MainViewModel(loanRepository, preferencesRepository) as T
    }
  }
}

fun formatMonthsDuration(exactMonths: Double): String {
  val totalDays = (exactMonths * 30.0).roundToInt().coerceAtLeast(0)
  val years = totalDays / 360
  val remAfterYears = totalDays % 360
  val months = floor(remAfterYears / 30.0).toInt()
  val days = remAfterYears % 30
  val parts = mutableListOf<String>()
  if (years > 0) parts.add("${years}Y")
  if (months > 0) parts.add("${months}M")
  if (days > 0 || parts.isEmpty()) parts.add("${days}D")
  return parts.joinToString(" ")
}
