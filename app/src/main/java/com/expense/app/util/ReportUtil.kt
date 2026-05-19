package com.expense.app.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.expense.app.database.entity.Expense
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ReportUtil {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val monthFormat = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("es", "ES"))
    private val monthNames = arrayOf(
        "ENERO", "FEBRERO", "MARZO", "ABRIL", "MAYO", "JUNIO",
        "JULIO", "AGOSTO", "SEPTIEMBRE", "OCTUBRE", "NOVIEMBRE", "DICIEMBRE"
    )

    fun generateCsv(context: Context, expenses: List<Expense>, currency: AppCurrency): Uri {
        val file = File(context.cacheDir, "reporte_gastos.csv")
        FileWriter(file).use { writer ->
            writer.write("Fecha,Tipo,Categor\u00EDa,Monto,Cuenta,Nota\n")
            for (expense in expenses) {
                val date = dateFormat.format(Date(expense.dateMillis))
                val type = if (expense.isExpense) "Gasto" else "Ingreso"
                val amount = currency.format(expense.amount).replace("\"", "\"\"")
                val category = getCategoryDisplayName(expense.category).replace("\"", "\"\"")
                val account = if (expense.accountType == "PRIMARY") "Principal" else "Secundaria"
                val note = expense.note.replace("\"", "\"\"")
                writer.write("\"$date\",\"$type\",\"$category\",\"$amount\",\"$account\",\"$note\"\n")
            }
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun generatePdf(context: Context, expenses: List<Expense>, currency: AppCurrency): Uri {
        val file = File(context.cacheDir, "reporte_gastos.pdf")
        val document = PdfDocument()

        // Determine month from latest expense
        val cal = Calendar.getInstance()
        if (expenses.isNotEmpty()) {
            cal.timeInMillis = expenses.maxOf { it.dateMillis }
        }
        val monthIdx = cal.get(Calendar.MONTH)
        val year = cal.get(Calendar.YEAR)

        // Summary
        val totalExpenses = expenses.filter { it.isExpense }.sumOf { it.amount }
        val totalIncome = expenses.filter { !it.isExpense }.sumOf { it.amount }
        val balance = totalIncome - totalExpenses

        // Paints
        val titlePaint = Paint().apply {
            textSize = 24f; isFakeBoldText = true; color = 0xFF2D2D2D.toInt()
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint().apply {
            textSize = 16f; isFakeBoldText = true; color = 0xFF444444.toInt()
            textAlign = Paint.Align.CENTER
        }
        val metaPaint = Paint().apply {
            textSize = 9f; color = 0xFF888888.toInt()
            textAlign = Paint.Align.RIGHT
        }
        val sectionPaint = Paint().apply {
            textSize = 13f; isFakeBoldText = true; color = 0xFF2D2D2D.toInt()
        }
        val sumLabelPaint = Paint().apply {
            textSize = 11f; color = 0xFF444444.toInt()
        }
        val sumValuePaint = Paint().apply {
            textSize = 11f; color = 0xFF2D2D2D.toInt(); textAlign = Paint.Align.RIGHT
        }
        val headerPaint = Paint().apply {
            textSize = 11f; isFakeBoldText = true; color = 0xFFFFFFFF.toInt()
        }
        val headerBgPaint = Paint().apply { color = 0xFF444444.toInt() }
        val rowEvenBg = Paint().apply { color = 0xFFF4F4F4.toInt() }
        val cellPaint = Paint().apply {
            textSize = 10f; color = 0xFF333333.toInt()
        }
        val cellAmountPaint = Paint().apply {
            textSize = 10f; color = 0xFF333333.toInt(); textAlign = Paint.Align.RIGHT
        }
        val linePaint = Paint().apply {
            color = 0xFFDDDDDD.toInt(); strokeWidth = 0.5f
        }
        val thickLinePaint = Paint().apply {
            color = 0xFFCCCCCC.toInt(); strokeWidth = 1.5f
        }
        val footerPaint = Paint().apply {
            textSize = 8f; color = 0xFFAAAAAA.toInt(); textAlign = Paint.Align.CENTER
        }
        val posBalancePaint = Paint().apply { color = 0xFF2E7D32.toInt(); textSize = 11f; isFakeBoldText = true; textAlign = Paint.Align.RIGHT }
        val negBalancePaint = Paint().apply { color = 0xFFC62828.toInt(); textSize = 11f; isFakeBoldText = true; textAlign = Paint.Align.RIGHT }
        val amountPosPaint = Paint().apply { textSize = 10f; color = 0xFF2E7D32.toInt(); textAlign = Paint.Align.RIGHT }
        val amountNegPaint = Paint().apply { textSize = 10f; color = 0xFF333333.toInt(); textAlign = Paint.Align.RIGHT }

        val pageWidth = 595f
        val pageHeight = 842f
        val margin = 45f
        val colX = floatArrayOf(
            margin,
            margin + 75f,
            margin + 130f,
            pageWidth - margin - 90f,
            pageWidth - margin
        )

        var currentPage = 0
        var expenseIndex = 0
        val itemsPerPage = 38

        while (expenseIndex < expenses.size || currentPage == 0) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth.toInt(), pageHeight.toInt(), currentPage + 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            currentPage++
            var y = 45f

            // HEADER
            canvas.drawText("CONTROL DE GASTOS", pageWidth / 2, y, titlePaint)
            y += 28f
            canvas.drawText("REPORTE DE GASTOS - ${monthNames[monthIdx]} $year", pageWidth / 2, y, subtitlePaint)
            y += 8f
            canvas.drawLine(margin + 60f, y, pageWidth - margin - 60f, y, thickLinePaint)
            y += 6f
            canvas.drawText(monthFormat.format(Date()), pageWidth - margin, y, metaPaint)
            y += 18f

            // SUMMARY
            canvas.drawText("RESUMEN", margin, y, sectionPaint)
            y += 6f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 14f

            val sumValX = pageWidth - margin
            val sumMargin = margin + 10f
            canvas.drawText("Total Gastos:", sumMargin, y, sumLabelPaint)
            canvas.drawText(currency.format(totalExpenses), sumValX, y, sumValuePaint)
            y += 16f
            canvas.drawText("Total Ingresos:", sumMargin, y, sumLabelPaint)
            amountPosPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(currency.format(totalIncome), sumValX, y, amountPosPaint)
            y += 16f
            canvas.drawText("Balance:", sumMargin, y, sumLabelPaint)
            val balPaint = if (balance >= 0) posBalancePaint else negBalancePaint
            canvas.drawText(currency.format(balance), sumValX, y, balPaint)
            y += 20f

            // DETAIL TABLE
            canvas.drawText("DETALLE DE MOVIMIENTOS", margin, y, sectionPaint)
            y += 6f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 14f

            // Table header background
            val headerTop = y - 4f
            canvas.drawRect(margin, headerTop, pageWidth - margin, headerTop + 20f, headerBgPaint)

            val headers = arrayOf("Fecha", "Tipo", "Categor\u00EDa", "Monto", "Cuenta")
            for (i in 0 until 3) {
                canvas.drawText(headers[i], colX[i], y + 5f, headerPaint)
            }
            headerPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(headers[3], colX[3], y + 5f, headerPaint)
            headerPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(headers[4], colX[4] - 80f, y + 5f, headerPaint)
            y += 22f

            // Table rows
            val itemsOnThisPage = minOf(itemsPerPage, expenses.size - expenseIndex)
            val endIdx = expenseIndex + itemsOnThisPage

            for (i in expenseIndex until endIdx) {
                val exp = expenses[i]
                val rowTop = y - 2f

                if (i % 2 == 0) {
                    canvas.drawRect(margin, rowTop, pageWidth - margin, rowTop + 18f, rowEvenBg)
                }

                val date = dateFormat.format(Date(exp.dateMillis))
                canvas.drawText(date, colX[0], y + 4f, cellPaint)
                canvas.drawText(if (exp.isExpense) "Gasto" else "Ingreso", colX[1], y + 4f, cellPaint)
                canvas.drawText(getCategoryDisplayName(exp.category), colX[2], y + 4f, cellPaint)

                val amtPaint = if (exp.isExpense) amountNegPaint else amountPosPaint
                canvas.drawText(currency.format(exp.amount), colX[3], y + 4f, amtPaint)

                canvas.drawText(if (exp.accountType == "PRIMARY") "Principal" else "Secundaria", colX[4] - 80f, y + 4f, cellPaint)
                y += 18f
            }

            expenseIndex = endIdx

            // Footer
            y = maxOf(y + 20f, pageHeight - 22f)
            canvas.drawLine(margin, pageHeight - 35f, pageWidth - margin, pageHeight - 35f, linePaint)
            canvas.drawText("Control de Gastos  \u00a9 $year   |   P\u00e1gina $currentPage", pageWidth / 2, pageHeight - 18f, footerPaint)

            document.finishPage(page)
        }

        document.writeTo(file.outputStream())
        document.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun getCategoryDisplayName(categoryId: String): String {
        return when (categoryId) {
            "ingreso" -> "Ingreso"
            "mercado" -> "Mercado"
            "ropa" -> "Ropa"
            "zapatos" -> "Zapatos"
            "salidas" -> "Salidas"
            "luz" -> "Luz"
            "agua" -> "Agua"
            "renta" -> "Renta"
            "internet" -> "Internet"
            "movil" -> "M\u00F3vil"
            "familia" -> "Familia"
            "estudios" -> "Estudios"
            "varios" -> "Varios"
            else -> categoryId
        }
    }
}
