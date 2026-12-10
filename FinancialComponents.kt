package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.format.IndianCurrencyFormatter
import com.example.ui.theme.DownPaymentAccent
import com.example.ui.theme.ExtraChargesAccent
import com.example.ui.theme.InterestAccent
import com.example.ui.theme.NumericHeroStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.theme.PrincipalAccent

@Composable
fun HeroEmiCard(
  monthlyEmi: Double,
  principal: Double,
  totalInterest: Double,
  totalRepayment: Double,
  totalPurchaseCost: Double,
  upfrontCashNeeded: Double,
  emiLabel: String,
  principalLabel: String,
  interestLabel: String,
  repaymentLabel: String,
  purchaseCostLabel: String,
  upfrontLabel: String,
  subtitleBadge: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 3.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = emiLabel,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = subtitleBadge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Text(
        text = IndianCurrencyFormatter.formatRupees(monthlyEmi),
        style = NumericHeroStyle,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("hero_monthly_emi_text"),
      )

      // Clean proportional bar: Principal vs Interest
      val total = (principal + totalInterest).coerceAtLeast(1.0)
      val principalFraction = (principal / total).toFloat().coerceIn(0f, 1f)
      val interestFraction = (totalInterest / total).toFloat().coerceIn(0f, 1f)
      val trackColor = MaterialTheme.colorScheme.surfaceVariant

      Canvas(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
      ) {
        drawRoundRect(
          color = trackColor,
          size = size,
          cornerRadius = CornerRadius(8f, 8f),
        )
        val pWidth = size.width * principalFraction
        if (pWidth > 0f) {
          drawRect(
            color = PrincipalAccent,
            topLeft = Offset.Zero,
            size = Size(pWidth, size.height),
          )
        }
        val iWidth = size.width * interestFraction
        if (iWidth > 0f) {
          drawRect(
            color = InterestAccent,
            topLeft = Offset(pWidth, 0f),
            size = Size(iWidth, size.height),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        HeroMetricCell(
          label = principalLabel,
          value = IndianCurrencyFormatter.formatRupees(principal),
          dotColor = PrincipalAccent,
          modifier = Modifier.weight(1f),
        )
        HeroMetricCell(
          label = interestLabel,
          value = IndianCurrencyFormatter.formatRupees(totalInterest),
          dotColor = InterestAccent,
          modifier = Modifier.weight(1f),
        )
      }

      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = repaymentLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = IndianCurrencyFormatter.formatRupees(totalRepayment),
              style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Box(
            modifier =
              Modifier
                .width(1.dp)
                .height(28.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = purchaseCostLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = IndianCurrencyFormatter.formatRupees(totalPurchaseCost),
              style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Box(
            modifier =
              Modifier
                .width(1.dp)
                .height(28.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = upfrontLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = IndianCurrencyFormatter.formatRupees(upfrontCashNeeded),
              style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
              color = DownPaymentAccent,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroMetricCell(
  label: String,
  value: String,
  dotColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(dotColor)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = value,
      style = NumericMediumStyle,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun CostBreakdownDonutCard(
  title: String,
  downPayment: Double,
  principal: Double,
  interest: Double,
  charges: Double,
  downPaymentLabel: String,
  principalLabel: String,
  interestLabel: String,
  chargesLabel: String,
  modifier: Modifier = Modifier,
) {
  val total = (downPayment + principal + interest + charges).coerceAtLeast(1.0)
  val slices =
    listOf(
      Triple(principalLabel, principal, PrincipalAccent),
      Triple(interestLabel, interest, InterestAccent),
      Triple(downPaymentLabel, downPayment, DownPaymentAccent),
      Triple(chargesLabel, charges, ExtraChargesAccent),
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    shadowElevation = 6.dp,
    border = cardBevelBorder(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = MaterialTheme.shapes.small,
        ) {
          Text(
            text = IndianCurrencyFormatter.formatRupees(total),
            style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier.size(112.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.size(108.dp)) {
            val strokeWidth = 21.dp.toPx()
            val depthOffset = 5.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth - depthOffset)

            // Soft 3D drop shadow beneath the extruded ring
            drawArc(
              color = Color.Black.copy(alpha = 0.14f),
              startAngle = 0f,
              sweepAngle = 360f,
              useCenter = false,
              topLeft = Offset(inset, inset + depthOffset * 1.45f),
              size = arcSize,
              style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
            )

            // Extruded 3D bottom rim layer
            var shadowStart = -90f
            slices.forEach { (_, amount, color) ->
              val sweep = ((amount / total) * 360.0).toFloat()
              if (sweep > 1.0f) {
                val shaded = lerp(color, Color.Black, 0.36f)
                drawArc(
                  color = shaded,
                  startAngle = shadowStart,
                  sweepAngle = (sweep - 1.2f).coerceAtLeast(0.5f),
                  useCenter = false,
                  topLeft = Offset(inset, inset + depthOffset),
                  size = arcSize,
                  style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
                shadowStart += sweep
              }
            }

            // Main sculpted top 3D face
            var startAngle = -90f
            slices.forEach { (_, amount, color) ->
              val sweep = ((amount / total) * 360.0).toFloat()
              if (sweep > 1.0f) {
                val topFaceColor = lerp(color, Color.White, 0.08f)
                drawArc(
                  color = topFaceColor,
                  startAngle = startAngle,
                  sweepAngle = (sweep - 1.2f).coerceAtLeast(0.5f),
                  useCenter = false,
                  topLeft = Offset(inset, inset),
                  size = arcSize,
                  style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
                startAngle += sweep
              }
            }

            // Subtle specular rim highlight on top half
            drawArc(
              color = Color.White.copy(alpha = 0.24f),
              startAngle = -155f,
              sweepAngle = 130f,
              useCenter = false,
              topLeft = Offset(inset + strokeWidth * 0.24f, inset + strokeWidth * 0.24f),
              size =
                Size(
                  arcSize.width - strokeWidth * 0.48f,
                  arcSize.height - strokeWidth * 0.48f,
                ),
              style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
          }
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text = "₹",
              style = NumericMediumStyle.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          slices.forEach { (label, amount, color) ->
            val pct = (amount / total) * 100.0
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                  )
                  Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = IndianCurrencyFormatter.formatPercent(pct, 1),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = IndianCurrencyFormatter.formatRupees(amount),
                style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun SectionCard(
  title: String,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    shadowElevation = 5.dp,
    border = cardBevelBorder(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        if (trailing != null) trailing()
      }
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
      )
      content()
    }
  }
}

@Composable
private fun cardBevelBorder(): BorderStroke {
  val topHighlight = lerp(MaterialTheme.colorScheme.outlineVariant, Color.White, 0.45f)
  val bottomEdge = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
  return BorderStroke(
    width = 1.dp,
    brush = Brush.verticalGradient(listOf(topHighlight, bottomEdge)),
  )
}

@Composable
fun FinancialInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  inputModifier: Modifier = Modifier,
  prefixText: String? = null,
  suffixText: String? = null,
  placeholderText: String? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
  isError: Boolean = false,
  errorText: String? = null,
  testTag: String = "",
) {
  Column(modifier = modifier) {
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      label = {
        Text(
          text = label,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      placeholder = placeholderText?.let { { Text(text = it, style = NumericMediumStyle) } },
      prefix = prefixText?.let { { Text(text = it, style = NumericMediumStyle) } },
      suffix = suffixText?.let { { Text(text = it, style = NumericSmallStyle) } },
      trailingIcon = trailingIcon,
      singleLine = true,
      isError = isError,
      textStyle = NumericMediumStyle.copy(color = MaterialTheme.colorScheme.onSurface),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
      shape = MaterialTheme.shapes.small,
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outline,
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.14f),
        ),
      modifier =
        inputModifier
          .fillMaxWidth()
          .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    )
    if (isError && !errorText.isNullOrBlank()) {
      Text(
        text = errorText,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
      )
    }
  }
}

@Composable
fun <T> SegmentedOptionRow(
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  tagPrefix: String = "seg",
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val raisedPillBrush =
    Brush.verticalGradient(
      colors = listOf(lerp(primaryColor, Color.White, 0.14f), primaryColor)
    )

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(13.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .border(
          1.dp,
          Brush.verticalGradient(
            listOf(
              MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
              Color.White.copy(alpha = 0.25f),
            )
          ),
          RoundedCornerShape(13.dp),
        )
        .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    options.forEach { (item, label) ->
      val isSelected = item == selected
      Surface(
        onClick = { onSelect(item) },
        modifier =
          Modifier
            .weight(1f)
            .height(44.dp)
            .testTag("${tagPrefix}_$label"),
        shape = RoundedCornerShape(9.dp),
        color = if (isSelected) primaryColor else Color.Transparent,
        shadowElevation = if (isSelected) 3.dp else 0.dp,
        border =
          if (isSelected) {
            BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
          } else {
            null
          },
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .then(
                if (isSelected) Modifier.background(raisedPillBrush)
                else Modifier
              ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color =
              if (isSelected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp),
          )
        }
      }
    }
  }
}
