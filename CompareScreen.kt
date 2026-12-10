package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.format.IndianCurrencyFormatter
import com.example.domain.model.InterestMethod
import com.example.domain.model.LoanComparisonOffer
import com.example.domain.model.LoanComparisonResult
import com.example.ui.MainViewModel
import com.example.ui.components.FinancialInputField
import com.example.ui.components.SectionCard
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.strings.LocalAppStrings
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.theme.PositiveGreen

@Composable
fun CompareScreen(
  comparisonResults: List<LoanComparisonResult>,
  viewModel: MainViewModel,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val bestTotal = comparisonResults.minByOrNull { it.calculation.totalPurchaseCost }
  val worstTotal = comparisonResults.maxByOrNull { it.calculation.totalPurchaseCost }
  val lowestEmi = comparisonResults.minByOrNull { it.calculation.monthlyEmi }
  val lowestInterest = comparisonResults.minByOrNull { it.calculation.totalInterest }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top Actions
    item {
      Row(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = viewModel::addCompareOffer,
          enabled = comparisonResults.size < 4,
          modifier = Modifier.weight(1f).testTag("add_compare_offer_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.addOffer, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
          onClick = viewModel::importCurrentLoanToCompare,
          modifier = Modifier.weight(1f).testTag("import_current_compare_button"),
        ) {
          Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.importFromCalculator, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
    }

    // Winner & Savings Banner
    if (comparisonResults.size >= 2 && bestTotal != null && worstTotal != null) {
      val savings = (worstTotal.calculation.totalPurchaseCost - bestTotal.calculation.totalPurchaseCost).coerceAtLeast(0.0)
      item {
        Surface(
          color = PositiveGreen.copy(alpha = 0.13f),
          shape = MaterialTheme.shapes.medium,
          border = BorderStroke(1.dp, PositiveGreen.copy(alpha = 0.4f)),
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.Verified, contentDescription = null, tint = PositiveGreen)
              Text(
                text = "${strings.lowestTotalCostBadge}: ${bestTotal.offer.offerName}",
                style = MaterialTheme.typography.titleMedium,
                color = PositiveGreen,
              )
            }
            Text(
              text = "${strings.savingsVsHighest}: ${IndianCurrencyFormatter.formatRupees(savings)}",
              style = NumericMediumStyle,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      // Side-by-Side Comparison Matrix
      item {
        SectionCard(
          title = strings.sideBySideComparison,
          modifier = Modifier.widthIn(max = 720.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            comparisonResults.forEach { itemResult ->
              val isBestOverall = itemResult.offer.id == bestTotal.offer.id
              val isLowestEmi = itemResult.offer.id == lowestEmi?.offer?.id
              val isLowestInterest = itemResult.offer.id == lowestInterest?.offer?.id
              val calc = itemResult.calculation

              Card(
                modifier = Modifier.width(176.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isBestOverall) 6.dp else 3.dp),
                colors =
                  CardDefaults.cardColors(
                    containerColor =
                      if (isBestOverall) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                  ),
                border =
                  BorderStroke(
                    width = if (isBestOverall) 1.5.dp else 1.dp,
                    color =
                      if (isBestOverall) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outlineVariant,
                  ),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = itemResult.offer.offerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isLowestEmi) {
                      MiniBadge(strings.lowestEmiBadge)
                    } else if (isLowestInterest) {
                      MiniBadge(strings.lowestInterestBadge)
                    }
                  }
                  HorizontalDivider()
                  CompareMetricRow(strings.monthlyEmi, IndianCurrencyFormatter.formatRupees(calc.monthlyEmi), bold = true)
                  CompareMetricRow(strings.interestRate, "${IndianCurrencyFormatter.formatPercent(calc.annualInterestRate)} (${if (calc.interestMethod == InterestMethod.REDUCING) "Red." else "Flat"})")
                  CompareMetricRow(strings.loanPrincipal, IndianCurrencyFormatter.formatRupees(calc.principalAmount))
                  CompareMetricRow(strings.totalInterest, IndianCurrencyFormatter.formatRupees(calc.totalInterest))
                  CompareMetricRow(strings.processingFee, IndianCurrencyFormatter.formatRupees(calc.totalExtraCharges))
                  CompareMetricRow(strings.totalRepayment, IndianCurrencyFormatter.formatRupees(calc.totalRepayment))
                  CompareMetricRow(strings.totalPurchaseCost, IndianCurrencyFormatter.formatRupees(calc.totalPurchaseCost), bold = true)
                }
              }
            }
          }
        }
      }
    } else {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        ) {
          Text(
            text = strings.needAtLeastTwoOffers,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
          )
        }
      }
    }

    // Editable Offer Cards
    items(comparisonResults, key = { it.offer.id }) { itemResult ->
      EditableCompareOfferCard(
        offer = itemResult.offer,
        calculation = itemResult.calculation,
        canDelete = comparisonResults.size > 1,
        onUpdate = viewModel::updateCompareOffer,
        onDelete = { viewModel.removeCompareOffer(itemResult.offer.id) },
        modifier = Modifier.widthIn(max = 720.dp),
      )
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun MiniBadge(text: String) {
  Box(
    modifier =
      Modifier
        .clip(RoundedCornerShape(6.dp))
        .background(PositiveGreen.copy(alpha = 0.15f))
        .padding(horizontal = 6.dp, vertical = 2.dp)
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = PositiveGreen,
      maxLines = 1,
    )
  }
}

@Composable
private fun CompareMetricRow(label: String, value: String, bold: Boolean = false) {
  Column {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = value,
      style = if (bold) NumericSmallStyle.copy(fontWeight = FontWeight.Bold) else NumericSmallStyle,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun EditableCompareOfferCard(
  offer: LoanComparisonOffer,
  calculation: com.example.domain.model.LoanCalculationResult,
  canDelete: Boolean,
  onUpdate: (LoanComparisonOffer) -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  var expanded by rememberSaveable(offer.id) { mutableStateOf(false) }

  var nameText by rememberSaveable(offer.id, offer.offerName) { mutableStateOf(offer.offerName) }
  var priceText by rememberSaveable(offer.id, offer.vehiclePrice) {
    mutableStateOf(IndianCurrencyFormatter.formatInputNumber(offer.vehiclePrice, false))
  }
  var downText by rememberSaveable(offer.id, offer.downPaymentAmount) {
    mutableStateOf(IndianCurrencyFormatter.formatInputNumber(offer.downPaymentAmount, false))
  }
  var rateText by rememberSaveable(offer.id, offer.annualInterestRate) {
    mutableStateOf(IndianCurrencyFormatter.formatInputNumber(offer.annualInterestRate))
  }
  var yearsText by rememberSaveable(offer.id, offer.tenureYears) {
    mutableStateOf(offer.tenureYears.toString())
  }
  var monthsText by rememberSaveable(offer.id, offer.tenureMonths) {
    mutableStateOf(offer.tenureMonths.toString())
  }
  var feeText by rememberSaveable(offer.id, offer.processingFeeAmount) {
    mutableStateOf(IndianCurrencyFormatter.formatInputNumber(offer.processingFeeAmount, false))
  }

  fun pushUpdate(
    newName: String = nameText,
    newPrice: String = priceText,
    newDown: String = downText,
    newRate: String = rateText,
    newYears: String = yearsText,
    newMonths: String = monthsText,
    newFee: String = feeText,
    newMethod: InterestMethod = offer.interestMethod,
  ) {
    val p = (newPrice.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val d = (newDown.toDoubleOrNull() ?: 0.0).coerceIn(0.0, p)
    onUpdate(
      offer.copy(
        offerName = newName.ifBlank { "Offer" },
        vehiclePrice = p,
        downPaymentAmount = d,
        annualInterestRate = (newRate.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 200.0),
        tenureYears = (newYears.toIntOrNull() ?: 0).coerceIn(0, 50),
        tenureMonths = (newMonths.toIntOrNull() ?: 0).coerceIn(0, 600),
        processingFeeAmount = (newFee.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        interestMethod = newMethod,
      )
    )
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(text = offer.offerName, style = MaterialTheme.typography.titleMedium)
          Text(
            text =
              "${strings.monthlyEmi}: ${IndianCurrencyFormatter.formatRupees(calculation.monthlyEmi)} • ${IndianCurrencyFormatter.formatPercent(calculation.annualInterestRate)}",
            style = NumericSmallStyle,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Row {
          IconButton(onClick = { expanded = !expanded }) {
            Icon(
              imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.Edit,
              contentDescription = strings.offerName,
            )
          }
          if (canDelete) {
            IconButton(onClick = onDelete) {
              Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = strings.removeOffer,
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = nameText,
            onValueChange = {
              nameText = it
              pushUpdate(newName = it)
            },
            label = { Text(strings.offerName) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FinancialInputField(
              value = priceText,
              onValueChange = {
                val clean = it.filter { ch -> ch.isDigit() || ch == '.' }
                priceText = clean
                pushUpdate(newPrice = clean)
              },
              label = strings.vehicleOrAssetPrice,
              prefixText = "₹ ",
              modifier = Modifier.weight(1f),
            )
            FinancialInputField(
              value = downText,
              onValueChange = {
                val clean = it.filter { ch -> ch.isDigit() || ch == '.' }
                downText = clean
                pushUpdate(newDown = clean)
              },
              label = strings.downPaymentAmount,
              prefixText = "₹ ",
              modifier = Modifier.weight(1f),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FinancialInputField(
              value = rateText,
              onValueChange = {
                val clean = it.filter { ch -> ch.isDigit() || ch == '.' }
                rateText = clean
                pushUpdate(newRate = clean)
              },
              label = strings.annualRate,
              suffixText = "%",
              modifier = Modifier.weight(1f),
            )
            FinancialInputField(
              value = feeText,
              onValueChange = {
                val clean = it.filter { ch -> ch.isDigit() || ch == '.' }
                feeText = clean
                pushUpdate(newFee = clean)
              },
              label = strings.processingFee,
              prefixText = "₹ ",
              modifier = Modifier.weight(1f),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FinancialInputField(
              value = yearsText,
              onValueChange = {
                val clean = it.filter { ch -> ch.isDigit() }.take(2)
                yearsText = clean
                pushUpdate(newYears = clean)
              },
              label = strings.years,
              modifier = Modifier.weight(1f),
            )
            FinancialInputField(
              value = monthsText,
              onValueChange = {
                val clean = it.filter { ch -> ch.isDigit() }.take(3)
                monthsText = clean
                pushUpdate(newMonths = clean)
              },
              label = strings.months,
              modifier = Modifier.weight(1f),
            )
          }
          SegmentedOptionRow(
            options =
              listOf(
                InterestMethod.REDUCING to strings.reducingBalance,
                InterestMethod.FLAT to strings.flatInterest,
              ),
            selected = offer.interestMethod,
            onSelect = { method -> pushUpdate(newMethod = method) },
          )
        }
      }
    }
  }
}
