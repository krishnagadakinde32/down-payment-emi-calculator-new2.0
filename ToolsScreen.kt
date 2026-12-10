package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.calculator.EmiCalculatorEngine
import com.example.domain.format.IndianCurrencyFormatter
import com.example.domain.model.ExtraCharges
import com.example.domain.model.InterestMethod
import com.example.domain.model.LoanInput
import com.example.domain.model.RateInputMode
import com.example.domain.model.TenureInputMode
import com.example.ui.MainViewModel
import com.example.ui.components.FinancialInputField
import com.example.ui.components.SectionCard
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.formatMonthsDuration
import com.example.ui.strings.LocalAppStrings
import com.example.ui.theme.NumericHeroStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.theme.PositiveGreen
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.launch

enum class ToolTab {
  DOWN_PAYMENT,
  INTEREST_RATE,
  LOAN_TENURE,
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ToolsScreen(
  dpState: com.example.ui.DownPaymentToolState,
  interestState: com.example.ui.InterestToolState,
  tenureState: com.example.ui.TenureToolState,
  viewModel: MainViewModel,
  onAppliedToCalculator: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  var selectedTool by rememberSaveable { mutableStateOf(ToolTab.DOWN_PAYMENT) }
  val keyboardController = LocalSoftwareKeyboardController.current
  val coroutineScope = rememberCoroutineScope()

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      SegmentedOptionRow(
        options =
          listOf(
            ToolTab.DOWN_PAYMENT to strings.toolDownPayment,
            ToolTab.INTEREST_RATE to strings.toolInterestRate,
            ToolTab.LOAN_TENURE to strings.toolLoanTenure,
          ),
        selected = selectedTool,
        onSelect = { selectedTool = it },
        modifier = Modifier.widthIn(max = 720.dp),
        tagPrefix = "tool_tab",
      )
    }

    when (selectedTool) {
      ToolTab.DOWN_PAYMENT -> {
        item {
          val price = (dpState.assetPriceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
          val down = (dpState.downPaymentAmountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, price)
          val pct = EmiCalculatorEngine.calculatePercentFromDownPayment(price, down)
          val remainingLoan = (price - down).coerceAtLeast(0.0)
          val charges = (dpState.upfrontChargesText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
          val upfrontCash = down + charges

          Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = MaterialTheme.shapes.large,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = strings.remainingLoanAmount,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = IndianCurrencyFormatter.formatRupees(remainingLoan),
                  style = NumericHeroStyle,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.testTag("dp_tool_remaining_loan"),
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column {
                    Text(
                      text = strings.downPayment,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                    Text(
                      text =
                        "${IndianCurrencyFormatter.formatRupees(down)} (${IndianCurrencyFormatter.formatPercent(pct)})",
                      style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                  Column(horizontalAlignment = Alignment.End) {
                    Text(
                      text = strings.upfrontCashNeeded,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                    Text(
                      text = IndianCurrencyFormatter.formatRupees(upfrontCash),
                      style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                }
              }
            }

            SectionCard(title = strings.toolDownPayment) {
              FinancialInputField(
                value = dpState.assetPriceText,
                onValueChange = viewModel::updateDpToolPrice,
                label = strings.vehicleOrAssetPrice,
                prefixText = "₹ ",
                testTag = "dp_tool_price_input",
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                FinancialInputField(
                  value = dpState.downPaymentAmountText,
                  onValueChange = viewModel::updateDpToolAmount,
                  label = strings.downPaymentAmount,
                  prefixText = "₹ ",
                  modifier = Modifier.weight(1.3f),
                  testTag = "dp_tool_amount_input",
                )
                FinancialInputField(
                  value = dpState.downPaymentPercentText,
                  onValueChange = viewModel::updateDpToolPercent,
                  label = strings.downPaymentPercent,
                  suffixText = "%",
                  modifier = Modifier.weight(0.9f),
                  testTag = "dp_tool_percent_input",
                )
              }

              Text(
                text = strings.quickPercentages,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                listOf(10, 15, 20, 25, 30, 50).forEach { quickPct ->
                  FilterChip(
                    selected = abs(pct - quickPct) < 0.5,
                    onClick = { viewModel.updateDpToolPercent(quickPct.toString()) },
                    label = { Text("$quickPct%") },
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              FinancialInputField(
                value = dpState.upfrontChargesText,
                onValueChange = viewModel::updateDpToolCharges,
                label = strings.extraChargesAndFees,
                prefixText = "₹ ",
                testTag = "dp_tool_charges_input",
              )

              Button(
                onClick = {
                  viewModel.applyDpToolToCalculator()
                  onAppliedToCalculator()
                },
                modifier = Modifier.fillMaxWidth().testTag("dp_apply_to_calc_button"),
              ) {
                Text(strings.applyToCalculator)
              }
            }
          }
        }
      }

      ToolTab.INTEREST_RATE -> {
        item {
          val principal = (interestState.principalText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
          val rawRate = (interestState.rateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
          val annualRate =
            if (interestState.isZeroInterest) 0.0
            else if (interestState.rateInputMode == RateInputMode.MONTHLY) rawRate * 12.0
            else rawRate
          val years = (interestState.tenureYearsText.toIntOrNull() ?: 0).coerceAtLeast(0)
          val months = (interestState.tenureMonthsText.toIntOrNull() ?: 0).coerceAtLeast(0)
          val totalMonths = (years * 12 + months).coerceAtLeast(1).toDouble()

          val (reducingResult, flatResult) =
            EmiCalculatorEngine.quickCalculateFlatAndReducing(
              principal = principal,
              annualRate = annualRate,
              exactMonths = totalMonths,
            )
          val interestSaved = (flatResult.totalInterest - reducingResult.totalInterest).coerceAtLeast(0.0)

          Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            SectionCard(title = strings.toolInterestRate) {
              FinancialInputField(
                value = interestState.principalText,
                onValueChange = viewModel::updateInterestToolPrincipal,
                label = strings.loanPrincipal,
                prefixText = "₹ ",
                testTag = "int_tool_principal_input",
              )

              SegmentedOptionRow(
                options =
                  listOf(
                    RateInputMode.ANNUAL to strings.annualRate,
                    RateInputMode.MONTHLY to strings.monthlyRate,
                  ),
                selected = interestState.rateInputMode,
                onSelect = viewModel::setInterestToolMode,
                tagPrefix = "int_tool_mode",
              )

              val toolRateFocusRequester = remember { FocusRequester() }
              val toolRateBringIntoView = remember { BringIntoViewRequester() }
              val quickToolRates =
                if (interestState.rateInputMode == RateInputMode.ANNUAL) {
                  listOf(8.0, 10.0, 12.0, 14.0, 18.0, 21.0)
                } else {
                  listOf(0.5, 1.0, 1.25, 1.5, 2.0, 3.0)
                }
              val enteredToolRate = interestState.rateText.toDoubleOrNull()
              val toolMatchesPreset =
                interestState.isZeroInterest ||
                  (enteredToolRate != null && quickToolRates.any { abs(enteredToolRate - it) < 0.005 })
              val isToolManualActive =
                !interestState.isZeroInterest && (interestState.isManualRateSelected || !toolMatchesPreset)

              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                FilterChip(
                  selected = isToolManualActive,
                  onClick = {
                    viewModel.enableInterestToolManualRate()
                    coroutineScope.launch {
                      toolRateBringIntoView.bringIntoView()
                      runCatching { toolRateFocusRequester.requestFocus() }
                      keyboardController?.show()
                    }
                  },
                  label = { Text(strings.manualRateOption) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Filled.Edit,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  },
                  modifier = Modifier.testTag("int_tool_manual_rate_chip"),
                )
                quickToolRates.forEach { pct ->
                  val chipLabel = IndianCurrencyFormatter.formatPercent(pct)
                  val chipSelected =
                    !isToolManualActive &&
                      !interestState.isZeroInterest &&
                      enteredToolRate != null &&
                      abs(enteredToolRate - pct) < 0.005
                  FilterChip(
                    selected = chipSelected,
                    onClick = {
                      if (interestState.rateInputMode == RateInputMode.ANNUAL) {
                        viewModel.selectInterestToolPresetAnnualRate(pct)
                      } else {
                        viewModel.selectInterestToolPresetMonthlyRate(pct)
                      }
                    },
                    label = { Text(chipLabel) },
                    modifier =
                      Modifier.testTag(
                        "int_tool_preset_rate_${IndianCurrencyFormatter.formatInputNumber(pct)}"
                      ),
                  )
                }
              }

              FinancialInputField(
                value = interestState.rateText,
                onValueChange = viewModel::updateInterestToolRate,
                label = strings.manualInterestRate,
                placeholderText =
                  if (interestState.rateInputMode == RateInputMode.ANNUAL) "e.g. 14" else "e.g. 1.2",
                inputModifier =
                  Modifier
                    .bringIntoViewRequester(toolRateBringIntoView)
                    .focusRequester(toolRateFocusRequester),
                suffixText =
                  if (interestState.rateInputMode == RateInputMode.ANNUAL) "% p.a." else "% p.m.",
                trailingIcon =
                  if (interestState.rateText.isNotEmpty()) {
                    {
                      IconButton(
                        onClick = {
                          viewModel.updateInterestToolRate("")
                          coroutineScope.launch {
                            toolRateBringIntoView.bringIntoView()
                            runCatching { toolRateFocusRequester.requestFocus() }
                            keyboardController?.show()
                          }
                        },
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Clear,
                          contentDescription = strings.reset,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                  } else null,
                testTag = "int_tool_rate_input",
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = strings.zeroInterestLoanToggle,
                  style = MaterialTheme.typography.bodyMedium,
                )
                Switch(
                  checked = interestState.isZeroInterest,
                  onCheckedChange = viewModel::toggleInterestToolZeroRate,
                  modifier = Modifier.testTag("int_tool_zero_switch"),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                FinancialInputField(
                  value = interestState.tenureYearsText,
                  onValueChange = viewModel::updateInterestToolYears,
                  label = strings.years,
                  modifier = Modifier.weight(1f),
                  testTag = "int_tool_years_input",
                )
                FinancialInputField(
                  value = interestState.tenureMonthsText,
                  onValueChange = viewModel::updateInterestToolMonths,
                  label = strings.months,
                  modifier = Modifier.weight(1f),
                  testTag = "int_tool_months_input",
                )
              }
            }

            SectionCard(title = strings.compareReducingVsFlat) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                MethodComparisonCard(
                  title = strings.reducingBalance,
                  emi = reducingResult.monthlyEmi,
                  interest = reducingResult.totalInterest,
                  totalRepayment = reducingResult.totalRepayment,
                  aprLabel = "${strings.effectiveApr}: ${IndianCurrencyFormatter.formatPercent(reducingResult.effectiveReducingApr)}",
                  highlighted = true,
                  emiLabel = strings.monthlyEmi,
                  interestLabel = strings.totalInterest,
                  totalLabel = strings.totalRepayment,
                  modifier = Modifier.weight(1f),
                )
                MethodComparisonCard(
                  title = strings.flatInterest,
                  emi = flatResult.monthlyEmi,
                  interest = flatResult.totalInterest,
                  totalRepayment = flatResult.totalRepayment,
                  aprLabel = "${strings.effectiveApr}: ${IndianCurrencyFormatter.formatPercent(flatResult.effectiveReducingApr)}",
                  highlighted = false,
                  emiLabel = strings.monthlyEmi,
                  interestLabel = strings.totalInterest,
                  totalLabel = strings.totalRepayment,
                  modifier = Modifier.weight(1f),
                )
              }

              Surface(
                color = PositiveGreen.copy(alpha = 0.14f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = strings.interestSavedWithReducing,
                    style = MaterialTheme.typography.titleSmall,
                    color = PositiveGreen,
                  )
                  Text(
                    text = IndianCurrencyFormatter.formatRupees(interestSaved),
                    style = NumericMediumStyle,
                    color = PositiveGreen,
                  )
                }
              }

              Button(
                onClick = {
                  viewModel.applyInterestToolToCalculator()
                  onAppliedToCalculator()
                },
                modifier = Modifier.fillMaxWidth().testTag("int_apply_to_calc_button"),
              ) {
                Text(strings.applyToCalculator)
              }
            }
          }
        }
      }

      ToolTab.LOAN_TENURE -> {
        item {
          val principal = (tenureState.principalText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
          val rate = (tenureState.annualRateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
          val yrs = (tenureState.yearsText.toIntOrNull() ?: 0).coerceAtLeast(0)
          val mos = (tenureState.monthsText.toIntOrNull() ?: 0).coerceAtLeast(0)
          val days = (tenureState.daysText.toIntOrNull() ?: 0).coerceAtLeast(0)

          val forwardCalc =
            EmiCalculatorEngine.calculate(
              LoanInput(
                vehiclePrice = principal,
                downPaymentAmount = 0.0,
                annualInterestRate = rate,
                interestMethod = InterestMethod.REDUCING,
                tenureYears = yrs,
                tenureMonths = mos,
                tenureDays = days,
                extraCharges = ExtraCharges(processingFeeValue = 0.0),
              )
            )

          val targetEmi = (tenureState.targetEmiText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
          val requiredMonths =
            EmiCalculatorEngine.calculateRequiredMonthsForTargetEmi(
              principal = principal,
              annualInterestRate = rate,
              targetEmi = targetEmi,
            )

          Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            SectionCard(title = strings.toolLoanTenure) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                listOf(
                  TenureInputMode.YEARS to strings.tenureModeYears,
                  TenureInputMode.MONTHS to strings.tenureModeMonths,
                  TenureInputMode.DAYS to strings.tenureModeDays,
                  TenureInputMode.YEARS_MONTHS to strings.tenureModeYearsMonths,
                  TenureInputMode.CUSTOM to strings.tenureModeCustom,
                ).forEach { (mode, label) ->
                  FilterChip(
                    selected = tenureState.mode == mode,
                    onClick = { viewModel.setTenureToolMode(mode) },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                FinancialInputField(
                  value = tenureState.principalText,
                  onValueChange = viewModel::updateTenureToolPrincipal,
                  label = strings.loanPrincipal,
                  prefixText = "₹ ",
                  modifier = Modifier.weight(1.2f),
                  testTag = "tenure_tool_principal",
                )
                FinancialInputField(
                  value = tenureState.annualRateText,
                  onValueChange = viewModel::updateTenureToolRate,
                  label = strings.annualRate,
                  suffixText = "%",
                  modifier = Modifier.weight(0.8f),
                  testTag = "tenure_tool_rate",
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (tenureState.mode in listOf(TenureInputMode.YEARS, TenureInputMode.YEARS_MONTHS, TenureInputMode.CUSTOM)) {
                  FinancialInputField(
                    value = tenureState.yearsText,
                    onValueChange = viewModel::updateTenureToolYears,
                    label = strings.years,
                    modifier = Modifier.weight(1f),
                    testTag = "tenure_tool_years",
                  )
                }
                if (tenureState.mode in listOf(TenureInputMode.MONTHS, TenureInputMode.YEARS_MONTHS, TenureInputMode.CUSTOM)) {
                  FinancialInputField(
                    value = tenureState.monthsText,
                    onValueChange = viewModel::updateTenureToolMonths,
                    label = strings.months,
                    modifier = Modifier.weight(1f),
                    testTag = "tenure_tool_months",
                  )
                }
                if (tenureState.mode in listOf(TenureInputMode.DAYS, TenureInputMode.CUSTOM)) {
                  FinancialInputField(
                    value = tenureState.daysText,
                    onValueChange = viewModel::updateTenureToolDays,
                    label = strings.days,
                    modifier = Modifier.weight(1f),
                    testTag = "tenure_tool_days",
                  )
                }
              }

              HorizontalDivider()

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column {
                  Text(strings.totalMonthsLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(
                    text = String.format(Locale.US, "%.2f", forwardCalc.totalMonthsExact),
                    style = NumericMediumStyle,
                  )
                }
                Column {
                  Text(strings.totalDaysLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(
                    text = "${forwardCalc.totalTenureDays}",
                    style = NumericMediumStyle,
                  )
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(strings.monthlyEmi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(
                    text = IndianCurrencyFormatter.formatRupees(forwardCalc.monthlyEmi),
                    style = NumericMediumStyle,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }

              Button(
                onClick = {
                  viewModel.applyTenureToolToCalculator()
                  onAppliedToCalculator()
                },
                modifier = Modifier.fillMaxWidth().testTag("tenure_apply_to_calc_button"),
              ) {
                Text(strings.applyToCalculator)
              }
            }

            // Reverse Tenure Calculator
            SectionCard(title = strings.reverseTenureTitle) {
              FinancialInputField(
                value = tenureState.targetEmiText,
                onValueChange = viewModel::updateTenureToolTargetEmi,
                label = strings.targetMonthlyEmi,
                prefixText = "₹ ",
                testTag = "tenure_tool_target_emi",
              )

              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = strings.estimatedRequiredTenure,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (requiredMonths != null) {
                    Text(
                      text = "${formatMonthsDuration(requiredMonths)} (${String.format(Locale.US, "%.1f", requiredMonths)} ${strings.months})",
                      style = NumericMediumStyle,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  } else {
                    Text(
                      text = strings.targetEmiTooLow,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun MethodComparisonCard(
  title: String,
  emi: Double,
  interest: Double,
  totalRepayment: Double,
  aprLabel: String,
  highlighted: Boolean,
  emiLabel: String,
  interestLabel: String,
  totalLabel: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 6.dp else 3.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (highlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
      ),
    border =
      BorderStroke(
        width = if (highlighted) 1.5.dp else 1.dp,
        color =
          if (highlighted) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(text = emiLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(text = IndianCurrencyFormatter.formatRupees(emi), style = NumericMediumStyle)
      Text(text = interestLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(text = IndianCurrencyFormatter.formatRupees(interest), style = NumericSmallStyle)
      Text(text = totalLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(text = IndianCurrencyFormatter.formatRupees(totalRepayment), style = NumericSmallStyle)
      Text(text = aprLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
