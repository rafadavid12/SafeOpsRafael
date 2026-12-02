package com.example.safeopsrafael.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import com.example.safeopsrafael.domain.model.Incidence
import java.io.File
import java.io.FileOutputStream

object PdfUtils {

    fun generateInspectionPdf(
        context: Context,
        scorePercentage: Float,
        incidences: List<Incidence>
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Tamaño A4
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        // Título Principal
        paint.color = Color.BLACK
        paint.textSize = 20f
        paint.isFakeBoldText = true
        canvas.drawText("REPORTE OFICIAL DE INSPECCIÓN DE SEGURIDAD", 40f, 50f, paint)

        paint.textSize = 12f
        paint.isFakeBoldText = false
        canvas.drawText("SafeOpsRafael - Sistema de Gestión de Normativas STPS", 40f, 75f, paint)

        // Línea divisoria
        paint.strokeWidth = 2f
        canvas.drawLine(40f, 90f, 555f, 90f, paint)

        // Puntuación
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("Puntuación Global de Cumplimiento: ${String.format("%.1f", scorePercentage)}%", 40f, 120f, paint)

        // Lista de Incidencias
        paint.textSize = 14f
        canvas.drawText("Historial de Incidencias Registradas:", 40f, 160f, paint)

        paint.textSize = 10f
        paint.isFakeBoldText = false
        var yPosition = 190f

        if (incidences.isEmpty()) {
            canvas.drawText("Sin hallazgos ni incidencias reportadas.", 40f, yPosition, paint)
        } else {
            incidences.forEachIndexed { index, item ->
                if (yPosition > 780f) return@forEachIndexed // Límite de página
                val line = "${index + 1}. [${item.normativeCode}] ${item.itemTitle} - Estado: ${item.status}"
                canvas.drawText(line, 40f, yPosition, paint)
                yPosition += 20f
                canvas.drawText("   Observación: ${item.description}", 40f, yPosition, paint)
                yPosition += 25f
            }
        }

        pdfDocument.finishPage(page)

        // Guardar archivo en almacenamiento público del dispositivo
        val file = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "Reporte_Inspeccion_${System.currentTimeMillis()}.pdf"
        )

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(context, "PDF generado con éxito: ${file.name}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error al generar PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }
}