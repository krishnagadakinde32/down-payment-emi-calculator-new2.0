package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.format.IndianCurrencyFormatter
import com.example.domain.model.InterestMethod
import com.example.domain.model.LoanCalculationResult
import com.example.domain.model.LoanCategory
import com.example.domain.model.ProcessingFeeMode
import com.example.domain.model.RateInputMode
import com.example.ui.CalculatorFieldState
import com.example.ui.MainViewModel
import com.example.ui.ValidationErrors
import com.example.ui.components.CostBreakdownDonutCard
import com.example.ui.components.FinancialInputField
import com.example.ui.components.HeroEmiCard
import com.example.ui.components.SectionCard
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.strings.LocalAppStrings
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun CalculatorScreen(
  fields: CalculatorFieldState,
  result: LoanCalculationResult,
  errors: ValidationErrors,
  viewModel: MainViewModel,
  onSaveClicked: (String) -> Unit,
  onShareText: () -> Unit,
  onExportPdf: () -> Unit,
  onPrintPdf: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val rateFocusRequester = remember { FocusRequester() }
  val rateBringIntoViewRequester = remember { BringIntoViewRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  val coroutineScope = rememberCoroutineScope()
  var showExtraCharges by rememberSaveable { mutableStateOf(true) }
  var showSaveDialog by rememberSaveable { mutableStateOf(false) }
  var saveTitleText by rememberSaveable { mutableStateOf("") }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Loan Categories Carousel
    item {
      Column(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.loanCategory,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(
            onClick = { viewModel.selectCategory(fields.category, applyPreset = true) },
            modifier = Modifier.testTag("apply_preset_button"),
          ) {
            Text(text = strings.applyPreset, style = MaterialTheme.typography.labelMedium)
          }
        }
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(LoanCategory.entries) { category ->
            val selected = category == fields.category
            FilterChip(
              selected = selected,
              onClick = { viewModel.selectCategory(category, applyPreset = true) },
              label = { Text(text = strings.categoryName(category)) },
              leadingIcon = {
                Icon(
                  imageVector = categoryIcon(category),
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
              modifier = Modifier.testTag("category_chip_${category.key}"),
            )
          }
        }
      }
    }

    // Hero EMI Summary Card
    item {
      val methodBadge =
        if (result.interestMethod == InterestMethod.REDUCING) strings.reducingBalance
        else strings.flatInterest
      HeroEmiCard(
        monthlyEmi = result.monthlyEmi,
        principal = result.principalAmount,
        totalInterest = result.totalInterest,
        totalRepayment = result.totalRepayment,
        totalPurchaseCost = result.totalPurchaseCost,
        upfrontCashNeeded = result.upfrontCashRequired,
        emiLabel = strings.monthlyEmi,
        principalLabel = strings.loanPrincipal,
        interestLabel = strings.totalInterest,
        repaymentLabel = strings.totalRepayment,
        purchaseCostLabel = strings.totalPurchaseCost,
        upfrontLabel = strings.upfrontCashNeeded,
        subtitleBadge =
          "$methodBadge • ${IndianCurrencyFormatter.formatPercent(result.annualInterestRate)}",
        modifier = Modifier.widthIn(max = 720.dp),
      )
    }

    // Quick Action Row (Save, PDF, Print, Share, Reset)
    item {
      Row(
        modifier =
          Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = {
            saveTitleText = "${strings.categoryName(fields.category)} - ${IndianCurrencyFormatter.formatRupees(result.principalAmount)}"
            showSaveDialog = true
          },
          enabled = !errors.hasAnyError,
          modifier = Modifier.testTag("save_calculation_button"),
        ) {
          Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.saveCalculation)
        }
        OutlinedButton(
          onClick = onExportPdf,
          enabled = !errors.hasAnyError,
          modifier = Modifier.testTag("export_pdf_button"),
        ) {
          Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.exportPdf)
        }
        OutlinedButton(
          onClick = onPrintPdf,
          enabled = !errors.hasAnyError,
          modifier = Modifier.testTag("print_pdf_button"),
        ) {
          Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.printReport)
        }
        OutlinedButton(
          onClick = onShareText,
          enabled = !errors.hasAnyError,
          modifier = Modifier.testTag("share_report_button"),
        ) {
          Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.shareReport)
        }
        OutlinedButton(
          onClick = { viewModel.resetCalculator() },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("reset_calculator_button"),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.reset)
        }
      }
    }

    // Asset Price & Down Payment Card
    item {
      SectionCard(
        title = "${strings.vehicleOrAssetPrice} & ${strings.downPayment}",
        modifier = Modifier.widthIn(max = 720.dp),
        trailing = {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = MaterialTheme.shapes.small,
          ) {
            Text(
              text = "${strings.loanPrincipal}: ${IndianCurrencyFormatter.formatRupees(result.principalAmount)}",
              style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        },
      ) {
        FinancialInputField(
          value = fields.vehiclePriceText,
          onValueChange = viewModel::updateVehiclePrice,
          label = strings.vehicleOrAssetPrice,
          prefixText = "₹ ",
          isError = errors.priceError,
          errorText = if (errors.priceError) strings.errInvalidPrice else null,
          testTag = "vehicle_price_input",
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FinancialInputField(
            value = fields.downPaymentAmountText,
            onValueChange = viewModel::updateDownPaymentAmount,
            label = strings.downPaymentAmount,
            prefixText = "₹ ",
            isError = errors.downPaymentExceedsPrice,
            errorText =
              if (errors.downPaymentExceedsPrice) strings.errDownPaymentExceedsPrice else null,
            modifier = Modifier.weight(1.3f),
            testTag = "down_payment_amount_input",
          )
          FinancialInputField(
            value = fields.downPaymentPercentText,
            onValueChange = viewModel::updateDownPaymentPercent,
            label = strings.downPaymentPercent,
            suffixText = "%",
            modifier = Modifier.weight(0.9f),
            testTag = "down_payment_percent_input",
          )
        }

        val sliderPercent = result.downPaymentPercent.toFloat().coerceIn(0f, 90f)
        Slider(
          value = sliderPercent,
          onValueChange = { pct ->
            viewModel.updateDownPaymentPercent(String.format(Locale.US, "%.0f", pct))
          },
          valueRange = 0f..90f,
          colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.testTag("down_payment_slider"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(0, 10, 20, 30, 50).forEach { pct ->
            FilterChip(
              selected = kotlin.math.abs(result.downPaymentPercent - pct) < 0.5,
              onClick = { viewModel.updateDownPaymentPercent(pct.toString()) },
              label = { Text("$pct%") },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // Interest Rate & Method Card
    item {
      SectionCard(
        title = strings.interestRate,
        modifier = Modifier.widthIn(max = 720.dp),
        trailing = {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = MaterialTheme.shapes.small,
          ) {
            val equivText =
              if (fields.rateInputMode == RateInputMode.ANNUAL) {
                "= ${IndianCurrencyFormatter.formatPercent(result.monthlyInterestRate)} / mo"
              } else {
                "= ${IndianCurrencyFormatter.formatPercent(result.annualInterestRate)} / yr"
              }
            Text(
              text = equivText,
              style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        },
      ) {
        SegmentedOptionRow(
          options =
            listOf(
              RateInputMode.ANNUAL to strings.annualRate,
              RateInputMode.MONTHLY to strings.monthlyRate,
            ),
          selected = fields.rateInputMode,
          onSelect = viewModel::setRateInputMode,
          tagPrefix = "rate_mode",
        )

        val quickRates =
          if (fields.rateInputMode == RateInputMode.ANNUAL) {
            listOf(0.0, 8.0, 10.0, 12.0, 14.0, 18.0, 21.0)
          } else {
            listOf(0.0, 0.5, 1.0, 1.25, 1.5, 2.0, 3.0)
          }
        val enteredRate = fields.rateText.toDoubleOrNull()
        val matchesPreset =
          enteredRate != null && quickRates.any { kotlin.math.abs(enteredRate - it) < 0.005 }
        val isManualActive = fields.isManualRateSelected || !matchesPreset

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          FilterChip(
            selected = isManualActive,
            onClick = {
              viewModel.enableManualRateMode()
              coroutineScope.launch {
                rateBringIntoViewRequester.bringIntoView()
                runCatching { rateFocusRequester.requestFocus() }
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
            modifier = Modifier.testTag("manual_rate_chip"),
          )
          quickRates.forEach { pct ->
            val labelText = IndianCurrencyFormatter.formatPercent(pct)
            val isChipSelected =
              !isManualActive && enteredRate != null && kotlin.math.abs(enteredRate - pct) < 0.005
            FilterChip(
              selected = isChipSelected,
              onClick = {
                if (fields.rateInputMode == RateInputMode.ANNUAL) {
                  viewModel.selectPresetAnnualRate(pct)
                } else {
                  viewModel.selectPresetMonthlyRate(pct)
                }
              },
              label = { Text(labelText) },
              modifier =
                Modifier.testTag(
                  if (pct == 0.0) "zero_interest_chip"
                  else "preset_rate_chip_${IndianCurrencyFormatter.formatInputNumber(pct)}"
                ),
            )
          }
        }

        FinancialInputField(
          value = fields.rateText,
          onValueChange = viewModel::updateRate,
          label = strings.manualInterestRate,
          placeholderText = if (fields.rateInputMode == RateInputMode.ANNUAL) "e.g. 14" else "e.g. 1.2",
          inputModifier =
            Modifier
              .bringIntoViewRequester(rateBringIntoViewRequester)
              .focusRequester(rateFocusRequester),
          suffixText =
            if (fields.rateInputMode == RateInputMode.ANNUAL) "% p.a." else "% p.m.",
          trailingIcon =
            if (fields.rateText.isNotEmpty()) {
              {
                IconButton(
                  onClick = {
                    viewModel.updateRate("")
                    coroutineScope.launch {
                      rateBringIntoViewRequester.bringIntoView()
                      runCatching { rateFocusRequester.requestFocus() }
                      keyboardController?.show()
                    }
                  },
                  modifier = Modifier.testTag("clear_interest_rate_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Clear,
                    contentDescription = strings.reset,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            } else null,
          isError = errors.rateError,
          errorText = if (errors.rateError) strings.errInvalidRate else null,
          testTag = "interest_rate_input",
        )

        Text(
          text = strings.manualRateHint,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (result.annualInterestRate == 0.0) {
          Text(
            text = strings.zeroInterestHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }

        Text(
          text = strings.interestMethod,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SegmentedOptionRow(
          options =
            listOf(
              InterestMethod.REDUCING to strings.reducingBalance,
              InterestMethod.FLAT to strings.flatInterest,
            ),
          selected = fields.interestMethod,
          onSelect = viewModel::setInterestMethod,
          tagPrefix = "interest_method",
        )

        if (fields.interestMethod == InterestMethod.FLAT && result.principalAmount > 0 && result.annualInterestRate > 0) {
          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.effectiveApr,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Text(
                text = IndianCurrencyFormatter.formatPercent(result.effectiveReducingApr),
                style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
          }
        }
      }
    }

    // Loan Tenure Card (Years, Months, Days)
    item {
      SectionCard(
        title = strings.loanTenure,
        modifier = Modifier.widthIn(max = 720.dp),
        trailing = {
          Text(
            text = "${String.format(Locale.US, "%.1f", result.totalMonthsExact)} ${strings.months} • ${result.totalTenureDays} ${strings.days}",
            style = NumericSmallStyle,
            color = MaterialTheme.colorScheme.primary,
          )
        },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FinancialInputField(
            value = fields.tenureYearsText,
            onValueChange = viewModel::updateTenureYears,
            label = strings.years,
            isError = errors.tenureZeroError,
            modifier = Modifier.weight(1f),
            testTag = "tenure_years_input",
          )
          FinancialInputField(
            value = fields.tenureMonthsText,
            onValueChange = viewModel::updateTenureMonths,
            label = strings.months,
            isError = errors.tenureZeroError,
            modifier = Modifier.weight(1f),
            testTag = "tenure_months_input",
          )
          FinancialInputField(
            value = fields.tenureDaysText,
            onValueChange = viewModel::updateTenureDays,
            label = strings.days,
            isError = errors.tenureZeroError,
            modifier = Modifier.weight(1f),
            testTag = "tenure_days_input",
          )
        }
        if (errors.tenureZeroError) {
          Text(
            text = strings.errZeroTenure,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    }

    // Processing Fees & Extra Charges Card
    item {
      SectionCard(
        title = strings.extraChargesAndFees,
        modifier = Modifier.widthIn(max = 720.dp),
        trailing = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = IndianCurrencyFormatter.formatRupees(result.totalExtraCharges),
              style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
            )
            TextButton(onClick = { showExtraCharges = !showExtraCharges }) {
              Icon(
                imageVector =
                  if (showExtraCharges) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = strings.extraChargesAndFees,
              )
            }
          }
        },
      ) {
        AnimatedVisibility(visible = showExtraCharges) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Bottom,
            ) {
              FinancialInputField(
                value = fields.processingFeeText,
                onValueChange = viewModel::updateProcessingFee,
                label = strings.processingFee,
                prefixText =
                  if (fields.processingFeeMode == ProcessingFeeMode.RUPEES) "₹ " else null,
                suffixText =
                  if (fields.processingFeeMode == ProcessingFeeMode.PERCENT) "%" else null,
                modifier = Modifier.weight(1.4f),
                testTag = "processing_fee_input",
              )
              SegmentedOptionRow(
                options =
                  listOf(
                    ProcessingFeeMode.RUPEES to strings.rupeesSymbol,
                    ProcessingFeeMode.PERCENT to strings.percentSymbol,
                  ),
                selected = fields.processingFeeMode,
                onSelect = viewModel::setProcessingFeeMode,
                modifier = Modifier.weight(1f).padding(bottom = 2.dp),
                tagPrefix = "proc_fee_mode",
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FinancialInputField(
                value = fields.insuranceText,
                onValueChange = viewModel::updateInsurance,
                label = strings.insuranceCharges,
                prefixText = "₹ ",
                modifier = Modifier.weight(1f),
                testTag = "insurance_charges_input",
              )
              FinancialInputField(
                value = fields.rtoText,
                onValueChange = viewModel::updateRto,
                label = strings.rtoCharges,
                prefixText = "₹ ",
                modifier = Modifier.weight(1f),
                testTag = "rto_charges_input",
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FinancialInputField(
                value = fields.documentationText,
                onValueChange = viewModel::updateDocumentation,
                label = strings.documentationCharges,
                prefixText = "₹ ",
                modifier = Modifier.weight(1f),
                testTag = "documentation_charges_input",
              )
              FinancialInputField(
                value = fields.otherText,
                onValueChange = viewModel::updateOtherCharges,
                label = strings.otherCharges,
                prefixText = "₹ ",
                modifier = Modifier.weight(1f),
                testTag = "other_charges_input",
              )
            }

            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = MaterialTheme.shapes.small,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = strings.totalPurchaseCost,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = IndianCurrencyFormatter.formatRupees(result.totalPurchaseCost),
                  style = NumericMediumStyle,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }

    // Visual Donut Cost Breakdown
    item {
      CostBreakdownDonutCard(
        title = strings.breakdownChartTitle,
        downPayment = result.downPaymentAmount,
        principal = result.principalAmount,
        interest = result.totalInterest,
        charges = result.totalExtraCharges,
        downPaymentLabel = strings.downPaymentLabel,
        principalLabel = strings.principalLabel,
        interestLabel = strings.interestLabel,
        chargesLabel = strings.chargesLabel,
        modifier = Modifier.widthIn(max = 720.dp),
      )
    }

    item { Spacer(Modifier.height(12.dp)) }
  }

  if (showSaveDialog) {
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text(strings.saveDialogTitle) },
      text = {
        OutlinedTextField(
          value = saveTitleText,
          onValueChange = { saveTitleText = it },
          label = { Text(strings.calculationTitleHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("save_title_input"),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onSaveClicked(saveTitleText)
            showSaveDialog = false
          },
          modifier = Modifier.testTag("confirm_save_button"),
        ) {
          Text(strings.save)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSaveDialog = false }) {
          Text(strings.cancel)
        }
      },
    )
  }
}

fun categoryIcon(category: LoanCategory): ImageVector =
  when (category) {
    LoanCategory.BIKE -> Icons.Filled.TwoWheeler
    LoanCategory.CAR -> Icons.Filled.DirectionsCar
    LoanCategory.HOME -> Icons.Filled.Home
    LoanCategory.PERSONAL -> Icons.Filled.AccountBalance
    LoanCategory.BUSINESS -> Icons.Filled.BusinessCenter
    LoanCategory.EDUCATION -> Icons.Filled.School
    LoanCategory.CUSTOM -> Icons.Filled.Tune
  }
