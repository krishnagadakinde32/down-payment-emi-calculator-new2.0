package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.format.IndianCurrencyFormatter
import com.example.domain.model.LoanCalculationResult
import com.example.ui.components.SegmentedOptionRow
import com.example.ui.strings.LocalAppStrings
import com.example.ui.theme.InterestAccent
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.theme.PrincipalAccent

enum class ScheduleViewMode {
  MONTHLY,
  YEARLY,
}

@Composable
fun ScheduleScreen(
  result: LoanCalculationResult,
  onExportPdf: () -> Unit,
  onExportCsv: () -> Unit,
  onPrintPdf: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  var viewMode by rememberSaveable { mutableStateOf(ScheduleViewMode.MONTHLY) }
  val hScroll = rememberScrollState()

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Export Action Row
    Row(
      modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = onExportPdf,
        enabled = result.amortizationSchedule.isNotEmpty(),
        modifier = Modifier.weight(1f).testTag("schedule_export_pdf_button"),
      ) {
        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(strings.exportPdf, maxLines = 1)
      }
      OutlinedButton(
        onClick = onExportCsv,
        enabled = result.amortizationSchedule.isNotEmpty(),
        modifier = Modifier.weight(1f).testTag("schedule_export_csv_button"),
      ) {
        Icon(Icons.Filled.TableView, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(strings.exportCsv, maxLines = 1)
      }
      OutlinedButton(
        onClick = onPrintPdf,
        enabled = result.amortizationSchedule.isNotEmpty(),
        modifier = Modifier.weight(1f).testTag("schedule_print_pdf_button"),
      ) {
        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(strings.printReport, maxLines = 1)
      }
    }

    SegmentedOptionRow(
      options =
        listOf(
          ScheduleViewMode.MONTHLY to strings.monthlyView,
          ScheduleViewMode.YEARLY to strings.yearlyView,
        ),
      selected = viewMode,
      onSelect = { viewMode = it },
      modifier = Modifier.widthIn(max = 840.dp),
      tagPrefix = "schedule_mode",
    )

    if (result.amortizationSchedule.isEmpty()) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            Icons.Filled.CalendarMonth,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
          )
          Text(
            text = strings.noScheduleAvailable,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      Surface(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          // Table Header
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .horizontalScroll(hScroll)
                .padding(horizontal = 10.dp, vertical = 10.dp),
          ) {
            HeaderCell(
              text = if (viewMode == ScheduleViewMode.MONTHLY) strings.colMonth else strings.colYear,
              width = 58.dp,
              align = TextAlign.Start,
            )
            HeaderCell(strings.colOpening, 102.dp)
            HeaderCell(strings.colEmi, 92.dp)
            HeaderCell(strings.colPrincipal, 96.dp)
            HeaderCell(strings.colInterest, 96.dp)
            HeaderCell(strings.colBalance, 106.dp)
          }

          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
          ) {
            if (viewMode == ScheduleViewMode.MONTHLY) {
              itemsIndexed(result.amortizationSchedule) { index, row ->
                val bg =
                  if (index % 2 == 1) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                  else Color.Transparent
                Row(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .background(bg)
                      .horizontalScroll(hScroll)
                      .padding(horizontal = 10.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  DataCell(
                    text = row.periodLabel,
                    width = 58.dp,
                    align = TextAlign.Start,
                    color = MaterialTheme.colorScheme.onSurface,
                    bold = true,
                  )
                  DataCell(IndianCurrencyFormatter.formatRupees(row.openingPrincipal), 102.dp)
                  DataCell(IndianCurrencyFormatter.formatRupees(row.emi), 92.dp, bold = true)
                  DataCell(
                    IndianCurrencyFormatter.formatRupees(row.principalPaid),
                    96.dp,
                    color = PrincipalAccent,
                  )
                  DataCell(
                    IndianCurrencyFormatter.formatRupees(row.interestPaid),
                    96.dp,
                    color = InterestAccent,
                  )
                  DataCell(IndianCurrencyFormatter.formatRupees(row.remainingBalance), 106.dp)
                }
                HorizontalDivider(
                  thickness = 0.6.dp,
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                )
              }
            } else {
              itemsIndexed(result.yearlySummary) { index, yearRow ->
                val bg =
                  if (index % 2 == 1) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                  else Color.Transparent
                Row(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .background(bg)
                      .horizontalScroll(hScroll)
                      .padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  DataCell(
                    text = "Y${yearRow.yearNumber}",
                    width = 58.dp,
                    align = TextAlign.Start,
                    color = MaterialTheme.colorScheme.onSurface,
                    bold = true,
                  )
                  DataCell(IndianCurrencyFormatter.formatRupees(yearRow.openingPrincipal), 102.dp)
                  DataCell(IndianCurrencyFormatter.formatRupees(yearRow.totalEmiPaid), 92.dp, bold = true)
                  DataCell(
                    IndianCurrencyFormatter.formatRupees(yearRow.totalPrincipalPaid),
                    96.dp,
                    color = PrincipalAccent,
                  )
                  DataCell(
                    IndianCurrencyFormatter.formatRupees(yearRow.totalInterestPaid),
                    96.dp,
                    color = InterestAccent,
                  )
                  DataCell(IndianCurrencyFormatter.formatRupees(yearRow.closingBalance), 106.dp)
                }
                HorizontalDivider(
                  thickness = 0.6.dp,
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HeaderCell(
  text: String,
  width: Dp,
  align: TextAlign = TextAlign.End,
) {
  Box(modifier = Modifier.width(width).padding(horizontal = 4.dp)) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onPrimary,
      textAlign = align,
      maxLines = 1,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun DataCell(
  text: String,
  width: Dp,
  align: TextAlign = TextAlign.End,
  color: Color = MaterialTheme.colorScheme.onSurface,
  bold: Boolean = false,
) {
  Box(modifier = Modifier.width(width).padding(horizontal = 4.dp)) {
    Text(
      text = text,
      style = if (bold) NumericSmallStyle.copy(fontWeight = FontWeight.Bold) else NumericSmallStyle,
      color = color,
      textAlign = align,
      maxLines = 1,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}
