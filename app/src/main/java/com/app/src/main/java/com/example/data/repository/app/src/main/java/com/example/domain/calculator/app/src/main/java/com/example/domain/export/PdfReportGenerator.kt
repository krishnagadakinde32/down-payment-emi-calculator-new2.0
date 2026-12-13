package com.example.domain.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.domain.format.IndianCurrencyFormatter
import com.example.domain.model.InterestMethod
import com.example.domain.model.LoanCalculationResult
import com.example.domain.model.LoanInput
import com.example.ui.strings.AppStrings
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

  private const val PAGE_WIDTH = 595
  private const val PAGE_HEIGHT = 842
  private const val MARGIN = 36f

  fun generatePdfFile(
    context: Context,
    title: String,
    input: LoanInput,
    result: LoanCalculationResult,
    strings: AppStrings,
  ): File {
    val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val file = File(reportsDir, "EMI_Report_$timestamp.pdf")

    val document = PdfDocument()
    val dateText = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

    val primaryBlue = Color.rgb(15, 76, 129)
    val darkText = Color.rgb(14, 23, 38)
    val mutedText = Color.rgb(71, 85, 105)
    val lightBg = Color.rgb(241, 245, 249)
    val borderGray = Color.rgb(203, 213, 225)

    val headerPaint = Paint().apply { color = primaryBlue }
    val cardBgPaint = Paint().apply { color = lightBg }
    val borderPaint =
      Paint().apply {
        color = borderGray
        strokeWidth = 1f
        style = Paint.Style.STROKE
      }
    val whiteTitlePaint =
      Paint().apply {
        color = Color.WHITE
        textSize = 18f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
    val whiteSubPaint =
      Paint().apply {
        color = Color.rgb(219, 234, 254)
        textSize = 10f
        isAntiAlias = true
      }
    val sectionTitlePaint =
      Paint().apply {
        color = primaryBlue
        textSize = 13f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
    val labelPaint =
      Paint().apply {
        color = mutedText
        textSize = 10f
        isAntiAlias = true
      }
    val valuePaint =
      Paint().apply {
        color = darkText
        textSize = 11f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
    val heroAmountPaint =
      Paint().apply {
        color = primaryBlue
        textSize = 20f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
    val tableHeaderPaint =
      Paint().apply {
        color = Color.WHITE
        textSize = 9f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
    val tableCellPaint =
      Paint().apply {
        color = darkText
        textSize = 9f
        isAntiAlias = true
      }

    var pageNumber = 1
    var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
    var page = document.startPage(pageInfo)
    var canvas = page.canvas

    // Header Banner
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 84f, headerPaint)
    canvas.drawText(strings.appTitle, MARGIN, 36f, whiteTitlePaint)
    val subtitle =
      "${strings.categoryName(input.category)}  •  $title  •  $dateText"
    canvas.drawText(subtitle, MARGIN, 58f, whiteSubPaint)

    var y = 106f

    // Hero Summary Box
    canvas.drawRoundRect(
      MARGIN,
      y,
      PAGE_WIDTH - MARGIN,
      y + 84f,
      10f,
      10f,
      cardBgPaint,
    )
    canvas.drawRoundRect(
      MARGIN,
      y,
      PAGE_WIDTH - MARGIN,
      y + 84f,
      10f,
      10f,
      borderPaint,
    )
    canvas.drawText(strings.monthlyEmi.uppercase(Locale.getDefault()), MARGIN + 14f, y + 22f, labelPaint)
    canvas.drawText(IndianCurrencyFormatter.formatRupees(result.monthlyEmi), MARGIN + 14f, y + 50f, heroAmountPaint)
    val methodLabel =
      if (result.interestMethod == InterestMethod.REDUCING) strings.reducingBalance else strings.flatInterest
    canvas.drawText(
      "$methodLabel  •  ${IndianCurrencyFormatter.formatPercent(result.annualInterestRate)} p.a.",
      MARGIN + 14f,
      y + 70f,
      labelPaint,
    )

    val col2X = PAGE_WIDTH / 2f + 10f
    canvas.drawText(strings.totalPurchaseCost, col2X, y + 22f, labelPaint)
    canvas.drawText(IndianCurrencyFormatter.formatRupees(result.totalPurchaseCost), col2X, y + 40f, valuePaint)
    canvas.drawText(strings.upfrontCashNeeded, col2X, y + 58f, labelPaint)
    canvas.drawText(IndianCurrencyFormatter.formatRupees(result.upfrontCashRequired), col2X, y + 74f, valuePaint)

    y += 104f

    // Loan & Cost Breakdown Grid
    canvas.drawText(strings.breakdownChartTitle, MARGIN, y, sectionTitlePaint)
    y += 14f

    val rows =
      listOf(
        strings.vehicleOrAssetPrice to IndianCurrencyFormatter.formatRupees(result.vehiclePrice),
        strings.downPayment to
          "${IndianCurrencyFormatter.formatRupees(result.downPaymentAmount)} (${IndianCurrencyFormatter.formatPercent(result.downPaymentPercent)})",
        strings.loanPrincipal to IndianCurrencyFormatter.formatRupees(result.principalAmount),
        strings.loanTenure to
          "${input.tenureYears}Y ${input.tenureMonths}M ${input.tenureDays}D (${String.format(Locale.US, "%.1f", result.totalMonthsExact)} mos)",
        strings.totalInterest to IndianCurrencyFormatter.formatRupees(result.totalInterest),
        strings.totalRepayment to IndianCurrencyFormatter.formatRupees(result.totalRepayment),
        strings.processingFee to IndianCurrencyFormatter.formatRupees(result.processingFeeAmount),
        strings.insuranceCharges to IndianCurrencyFormatter.formatRupees(result.insuranceCharges),
        strings.rtoCharges to IndianCurrencyFormatter.formatRupees(result.rtoCharges),
        strings.documentationCharges to IndianCurrencyFormatter.formatRupees(result.documentationCharges),
        strings.otherCharges to IndianCurrencyFormatter.formatRupees(result.otherCharges),
        strings.totalExtraCharges to IndianCurrencyFormatter.formatRupees(result.totalExtraCharges),
      )

    val leftWidth = (PAGE_WIDTH - 2 * MARGIN - 16f) / 2f
    rows.chunked(2).forEach { pair ->
      val left = pair[0]
      canvas.drawText(left.first, MARGIN, y + 12f, labelPaint)
      canvas.drawText(left.second, MARGIN + leftWidth - 8f, y + 12f, valuePaint.apply { textAlign = Paint.Align.RIGHT })
      valuePaint.textAlign = Paint.Align.LEFT

      if (pair.size > 1) {
        val right = pair[1]
        val rightStart = MARGIN + leftWidth + 16f
        canvas.drawText(right.first, rightStart, y + 12f, labelPaint)
        canvas.drawText(right.second, PAGE_WIDTH - MARGIN, y + 12f, valuePaint.apply { textAlign = Paint.Align.RIGHT })
        valuePaint.textAlign = Paint.Align.LEFT
      }
      canvas.drawLine(MARGIN, y + 18f, PAGE_WIDTH - MARGIN, y + 18f, borderPaint)
      y += 22f
    }

    y += 16f

    // Amortization Schedule Table
    if (result.amortizationSchedule.isNotEmpty()) {
      canvas.drawText(strings.scheduleTitle, MARGIN, y, sectionTitlePaint)
      y += 12f

      drawTableHeader(canvas, y, headerPaint, tableHeaderPaint, strings)
      y += 22f

      val colXs = floatArrayOf(MARGIN + 8f, MARGIN + 65f, MARGIN + 150f, MARGIN + 235f, MARGIN + 330f, PAGE_WIDTH - MARGIN - 8f)
      val altBg = Paint().apply { color = Color.rgb(248, 250, 252) }

      result.amortizationSchedule.forEachIndexed { index, row ->
        if (y > PAGE_HEIGHT - 56f) {
          drawFooter(canvas, pageNumber, labelPaint)
          document.finishPage(page)
          pageNumber++
          pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
          page = document.startPage(pageInfo)
          canvas = page.canvas
          y = MARGIN
          drawTableHeader(canvas, y, headerPaint, tableHeaderPaint, strings)
          y += 22f
        }

        if (index % 2 == 1) {
          canvas.drawRect(MARGIN, y - 12f, PAGE_WIDTH - MARGIN, y + 6f, altBg)
        }

        tableCellPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(row.periodLabel, colXs[0], y, tableCellPaint)

        tableCellPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(IndianCurrencyFormatter.formatRupees(row.openingPrincipal), colXs[1] + 55f, y, tableCellPaint)
        canvas.drawText(IndianCurrencyFormatter.formatRupees(row.emi), colXs[2] + 55f, y, tableCellPaint)
        canvas.drawText(IndianCurrencyFormatter.formatRupees(row.principalPaid), colXs[3] + 55f, y, tableCellPaint)
        canvas.drawText(IndianCurrencyFormatter.formatRupees(row.interestPaid), colXs[4] + 55f, y, tableCellPaint)
        canvas.drawText(IndianCurrencyFormatter.formatRupees(row.remainingBalance), colXs[5], y, tableCellPaint)

        y += 18f
      }
    }

    drawFooter(canvas, pageNumber, labelPaint)
    document.finishPage(page)

    FileOutputStream(file).use { out -> document.writeTo(out) }
    document.close()
    return file
  }

  private fun drawTableHeader(
    canvas: Canvas,
    y: Float,
    bgPaint: Paint,
    textPaint: Paint,
    strings: AppStrings,
  ) {
    canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 20f, bgPaint)
    val textY = y + 13f
    textPaint.textAlign = Paint.Align.LEFT
    canvas.drawText(strings.colMonth, MARGIN + 8f, textY, textPaint)
    textPaint.textAlign = Paint.Align.RIGHT
    canvas.drawText(strings.colOpening, MARGIN + 120f, textY, textPaint)
    canvas.drawText(strings.colEmi, MARGIN + 205f, textY, textPaint)
    canvas.drawText(strings.colPrincipal, MARGIN + 290f, textY, textPaint)
    canvas.drawText(strings.colInterest, MARGIN + 385f, textY, textPaint)
    canvas.drawText(strings.colBalance, PAGE_WIDTH - MARGIN - 8f, textY, textPaint)
  }

  private fun drawFooter(canvas: Canvas, pageNumber: Int, paint: Paint) {
    paint.textAlign = Paint.Align.CENTER
    canvas.drawText("Page $pageNumber", PAGE_WIDTH / 2f, PAGE_HEIGHT - 18f, paint)
    paint.textAlign = Paint.Align.LEFT
  }

  fun generateCsvFile(
    context: Context,
    result: LoanCalculationResult,
    strings: AppStrings,
  ): File {
    val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val file = File(reportsDir, "Amortization_Schedule_$timestamp.csv")

    val sb = StringBuilder()
    sb.appendLine("${strings.colMonth},${strings.colOpening},${strings.colEmi},${strings.colPrincipal},${strings.colInterest},${strings.colBalance}")
    result.amortizationSchedule.forEach { row ->
      sb.appendLine(
        "${row.periodLabel},${String.format(Locale.US, "%.2f", row.openingPrincipal)},${String.format(Locale.US, "%.2f", row.emi)},${String.format(Locale.US, "%.2f", row.principalPaid)},${String.format(Locale.US, "%.2f", row.interestPaid)},${String.format(Locale.US, "%.2f", row.remainingBalance)}"
      )
    }
    file.writeText(sb.toString())
    return file
  }

  fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
    val uri: Uri =
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
  }

  fun shareTextReport(
    context: Context,
    input: LoanInput,
    result: LoanCalculationResult,
    strings: AppStrings,
  ) {
    val methodText =
      if (result.interestMethod == InterestMethod.REDUCING) strings.reducingBalance else strings.flatInterest
    val summary = buildString {
      appendLine(strings.appTitle)
      appendLine("--------------------------")
      appendLine("${strings.loanCategory}: ${strings.categoryName(input.category)}")
      appendLine("${strings.vehicleOrAssetPrice}: ${IndianCurrencyFormatter.formatRupees(result.vehiclePrice)}")
      appendLine("${strings.downPayment}: ${IndianCurrencyFormatter.formatRupees(result.downPaymentAmount)} (${IndianCurrencyFormatter.formatPercent(result.downPaymentPercent)})")
      appendLine("${strings.loanPrincipal}: ${IndianCurrencyFormatter.formatRupees(result.principalAmount)}")
      appendLine("${strings.interestRate}: ${IndianCurrencyFormatter.formatPercent(result.annualInterestRate)} ($methodText)")
      appendLine("${strings.loanTenure}: ${input.tenureYears}Y ${input.tenureMonths}M ${input.tenureDays}D")
      appendLine("${strings.monthlyEmi}: ${IndianCurrencyFormatter.formatRupees(result.monthlyEmi)}")
      appendLine("${strings.totalInterest}: ${IndianCurrencyFormatter.formatRupees(result.totalInterest)}")
      appendLine("${strings.totalRepayment}: ${IndianCurrencyFormatter.formatRupees(result.totalRepayment)}")
      appendLine("${strings.totalExtraCharges}: ${IndianCurrencyFormatter.formatRupees(result.totalExtraCharges)}")
      appendLine("${strings.totalPurchaseCost}: ${IndianCurrencyFormatter.formatRupees(result.totalPurchaseCost)}")
    }
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
      }
    context.startActivity(Intent.createChooser(intent, strings.shareReport))
  }

  fun printPdfFile(context: Context, pdfFile: File, jobName: String) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val adapter =
      object : PrintDocumentAdapter() {
        override fun onLayout(
          oldAttributes: PrintAttributes?,
          newAttributes: PrintAttributes?,
          cancellationSignal: CancellationSignal?,
          callback: LayoutResultCallback,
          extras: Bundle?,
        ) {
          if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
          }
          val info =
            PrintDocumentInfo.Builder(pdfFile.name)
              .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
              .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
              .build()
          callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
          pages: Array<out PageRange>?,
          destination: ParcelFileDescriptor?,
          cancellationSignal: CancellationSignal?,
          callback: WriteResultCallback,
        ) {
          try {
            val fd = destination?.fileDescriptor
            if (fd == null) {
              callback.onWriteFailed("Print output file descriptor unavailable")
              return
            }
            FileInputStream(pdfFile).use { input ->
              FileOutputStream(fd).use { output ->
                input.copyTo(output)
              }
            }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
          } catch (e: Exception) {
            callback.onWriteFailed(e.message)
          }
        }
      }
    printManager.print(jobName, adapter, PrintAttributes.Builder().build())
  }
}
