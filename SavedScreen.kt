package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedCalculationEntity
import com.example.domain.format.IndianCurrencyFormatter
import com.example.domain.model.InterestMethod
import com.example.domain.model.LoanCategory
import com.example.ui.strings.LocalAppStrings
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedScreen(
  savedCalculations: List<SavedCalculationEntity>,
  onLoadCalculation: (SavedCalculationEntity) -> Unit,
  onAddToCompare: (SavedCalculationEntity) -> Unit,
  onExportSavedPdf: (SavedCalculationEntity) -> Unit,
  onDeleteCalculation: (Long) -> Unit,
  onDeleteAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  var showClearAllDialog by rememberSaveable { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    if (savedCalculations.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${strings.savedTitle} (${savedCalculations.size})",
            style = MaterialTheme.typography.titleMedium,
          )
          TextButton(
            onClick = { showClearAllDialog = true },
            modifier = Modifier.testTag("clear_all_saved_button"),
          ) {
            Icon(
              Icons.Filled.DeleteSweep,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(strings.deleteAll, color = MaterialTheme.colorScheme.error)
          }
        }
      }
    }

    if (savedCalculations.isEmpty()) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = MaterialTheme.shapes.large,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(top = 24.dp),
        ) {
          Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              Icons.Filled.BookmarkBorder,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(48.dp),
            )
            Text(
              text = strings.noSavedTitle,
              style = MaterialTheme.typography.titleLarge,
              textAlign = TextAlign.Center,
            )
            Text(
              text = strings.noSavedSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
      items(savedCalculations, key = { it.id }) { item ->
        val category = LoanCategory.fromKey(item.categoryKey)
        val method = InterestMethod.fromKey(item.interestMethodKey)
        val dateFormatted =
          SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date(item.createdAtMillis))

        Card(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = item.title,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Row(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small,
                  ) {
                    Text(
                      text = strings.categoryName(category),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                  Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              IconButton(
                onClick = { onDeleteCalculation(item.id) },
                modifier = Modifier.testTag("delete_saved_${item.id}"),
              ) {
                Icon(
                  Icons.Filled.Delete,
                  contentDescription = strings.delete,
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }

            HorizontalDivider()

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = strings.monthlyEmi,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = IndianCurrencyFormatter.formatRupees(item.monthlyEmi),
                  style = NumericMediumStyle,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Column {
                Text(
                  text = strings.loanPrincipal,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = IndianCurrencyFormatter.formatRupees(item.principalAmount),
                  style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = strings.interestRate,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text =
                    "${IndianCurrencyFormatter.formatPercent(item.annualInterestRate)} (${if (method == InterestMethod.REDUCING) "Red." else "Flat"})",
                  style = NumericSmallStyle,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text =
                  "${strings.downPayment}: ${IndianCurrencyFormatter.formatRupees(item.downPaymentAmount)} (${IndianCurrencyFormatter.formatPercent(item.downPaymentPercent)})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text =
                  "${strings.totalPurchaseCost}: ${IndianCurrencyFormatter.formatRupees(item.totalPurchaseCost)}",
                style = NumericSmallStyle,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { onLoadCalculation(item) },
                modifier = Modifier.weight(1f).testTag("load_saved_${item.id}"),
              ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.loadInCalculator, maxLines = 1)
              }
              OutlinedButton(
                onClick = { onAddToCompare(item) },
                modifier = Modifier.weight(1f).testTag("compare_saved_${item.id}"),
              ) {
                Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.addToCompare, maxLines = 1)
              }
              OutlinedButton(
                onClick = { onExportSavedPdf(item) },
                modifier = Modifier.testTag("pdf_saved_${item.id}"),
              ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = strings.exportPdf, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }

  if (showClearAllDialog) {
    AlertDialog(
      onDismissRequest = { showClearAllDialog = false },
      title = { Text(strings.deleteAll) },
      text = { Text(strings.savedTitle) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteAll()
            showClearAllDialog = false
          }
        ) {
          Text(strings.deleteAll)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearAllDialog = false }) {
          Text(strings.cancel)
        }
      },
    )
  }
}
