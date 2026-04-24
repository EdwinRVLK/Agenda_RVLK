package com.example.agenda_rvlk.viewmodel

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenda_rvlk.data.entity.ClientEntity
import com.example.agenda_rvlk.data.entity.EvidenceEntity
import com.example.agenda_rvlk.data.entity.ServiceEntity
import com.example.agenda_rvlk.repository.RvlkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class ServiceViewModel(private val repository: RvlkRepository) : ViewModel() {

    // 1. LISTA PARA EL DASHBOARD
    val activeServicesList: StateFlow<List<ServiceEntity>> = repository.activeServices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 2. PERSISTENCIA DE IMÁGENES
    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val fileName = "RVLK_IMG_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, fileName)
            val outputStream = FileOutputStream(file)

            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // 3. MOTOR DE IMÁGENES HÍBRIDO (CORREGIDO)
    private fun getBitmap(context: Context, pathOrUri: String): Bitmap? {
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            
            val cleanPath = pathOrUri.replace("file://", "")
            val file = File(cleanPath)
            val isLocalFile = file.exists() && file.isFile

            if (isLocalFile) {
                BitmapFactory.decodeFile(cleanPath, options)
            } else {
                context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.use { input ->
                    BitmapFactory.decodeStream(input, null, options)
                }
            }

            options.inSampleSize = calculateInSampleSize(options, 400, 400)
            options.inJustDecodeBounds = false

            if (isLocalFile) {
                BitmapFactory.decodeFile(cleanPath, options)
            } else {
                context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.use { input ->
                    BitmapFactory.decodeStream(input, null, options)
                }
            }
        } catch (e: Exception) {
            Log.e("RVLK_PDF", "Error cargando $pathOrUri", e)
            null
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    // 4. OPERACIONES DE BD
    fun addService(clientId: Int, deviceName: String, issue: String, expectedDelivery: Long, cost: Double, tasksJson: String, observations: String, recommendations: String) {
        val newService = ServiceEntity(clientId = clientId, deviceName = deviceName, issueDescription = issue, expectedDeliveryDate = expectedDelivery, totalCost = cost, tasksJson = tasksJson, initialObservations = observations, recommendations = recommendations)
        viewModelScope.launch { repository.insertService(newService) }
    }

    fun updateServiceReport(service: ServiceEntity, techNotes: String, recommendations: String) {
        viewModelScope.launch { repository.insertService(service.copy(technicalNotes = techNotes, recommendations = recommendations)) }
    }

    fun getHistoryForClient(clientId: Int): Flow<List<ServiceEntity>> = repository.getServicesForClient(clientId)
    fun getEvidencesForService(serviceId: Int): Flow<List<EvidenceEntity>> = repository.getEvidencesForService(serviceId)
    fun getServiceById(serviceId: Int): Flow<ServiceEntity?> = repository.getServiceById(serviceId)

    fun addEvidence(serviceId: Int, uri: String, description: String, type: String) {
        viewModelScope.launch { repository.insertEvidence(EvidenceEntity(serviceId = serviceId, imageUri = uri, description = description, type = type)) }
    }

    fun updateServiceStatus(service: ServiceEntity, newStatus: String) {
        viewModelScope.launch { repository.insertService(service.copy(status = newStatus)) }
    }

    fun deleteService(service: ServiceEntity) {
        viewModelScope.launch { repository.deleteService(service) }
    }

    // 5. AUXILIAR: TEXTO MULTILÍNEA
    private fun drawMultilineText(canvas: Canvas, text: String, x: Float, y: Float, paint: Paint, maxWidth: Float): Float {
        var currentY = y
        val words = text.split(" ")
        var line = ""
        for (word in words) {
            val testLine = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(testLine) > maxWidth) {
                canvas.drawText(line, x, currentY, paint)
                line = word
                currentY += paint.textSize + 5
            } else { line = testLine }
        }
        canvas.drawText(line, x, currentY, paint)
        return currentY + paint.textSize + 10
    }

    // 6. GENERADOR DE PDF (RESTAURADO Y COMPLETO)
    fun generateServicePDF(context: Context, service: ServiceEntity, client: ClientEntity, evidences: List<EvidenceEntity>) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        val paint = Paint()

        // --- ENCABEZADO ---
        paint.color = Color.parseColor("#1A73E8")
        canvas.drawRect(0f, 0f, 595f, 100f, paint)
        paint.color = Color.WHITE
        paint.textSize = 26f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("RVLK TECH", 40f, 50f, paint)
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("INFORME TÉCNICO PROFESIONAL", 40f, 75f, paint)
        canvas.drawText(SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()), 420f, 75f, paint)

        // --- INFO CLIENTE ---
        paint.color = Color.BLACK
        var y = 140f
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("CLIENTE:", 40f, y, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(client.name, 110f, y, paint)
        y += 25f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("EQUIPO:", 40f, y, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(service.deviceName, 110f, y, paint)

        // --- SECCIÓN 1: RECEPCIÓN ---
        y += 45f
        paint.color = Color.parseColor("#1A73E8")
        canvas.drawRect(40f, y, 160f, y + 20f, paint)
        paint.color = Color.WHITE
        canvas.drawText("RECEPCIÓN", 50f, y + 15f, paint)
        y += 40f
        paint.color = Color.BLACK
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Falla reportada:", 40f, y, paint)
        y += 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        y = drawMultilineText(canvas, service.issueDescription, 50f, y, paint, 500f)
        y += 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Estado de entrada:", 40f, y, paint)
        y += 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        y = drawMultilineText(canvas, service.initialObservations.ifBlank { "Sin observaciones." }, 50f, y, paint, 500f)

        // --- SECCIÓN 2: DIAGNÓSTICO ---
        y += 30f
        paint.color = Color.parseColor("#2E7D32")
        canvas.drawRect(40f, y, 160f, y + 20f, paint)
        paint.color = Color.WHITE
        canvas.drawText("DIAGNÓSTICO", 50f, y + 15f, paint)
        y += 40f
        paint.color = Color.BLACK
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Hallazgos técnicos:", 40f, y, paint)
        y += 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        y = drawMultilineText(canvas, service.technicalNotes.ifBlank { "Pendiente de diagnóstico." }, 50f, y, paint, 500f)
        y += 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Recomendaciones:", 40f, y, paint)
        y += 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        y = drawMultilineText(canvas, service.recommendations.ifBlank { "Ninguna." }, 50f, y, paint, 500f)

        // --- SECCIÓN 3: EVIDENCIAS ---
        if (evidences.isNotEmpty()) {
            y += 40f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("EVIDENCIAS FOTOGRÁFICAS:", 40f, y, paint)
            y += 20f
            var xPos = 40f
            val imgSize = 160f

            evidences.forEachIndexed { index, ev ->
                if (index > 0 && index % 3 == 0) {
                    xPos = 40f
                    y += imgSize + 35f
                }
                
                // Salto de página si es necesario
                if (y + imgSize > 780f) {
                    pdfDocument.finishPage(page)
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    y = 40f
                    xPos = 40f
                }

                val bitmap = getBitmap(context, ev.imageUri)
                if (bitmap != null) {
                    canvas.drawBitmap(bitmap, null, RectF(xPos, y, xPos + imgSize, y + imgSize), null)
                    paint.textSize = 8f
                    paint.color = Color.BLACK
                    canvas.drawText(ev.type, xPos + 5f, y + imgSize + 12f, paint)
                    paint.textSize = 13f
                } else {
                    paint.color = Color.LTGRAY
                    canvas.drawRect(xPos, y, xPos + imgSize, y + imgSize, paint)
                    paint.color = Color.RED
                    paint.textSize = 10f
                    canvas.drawText("ERROR IMAGEN", xPos + 20f, y + (imgSize / 2), paint)
                    paint.textSize = 13f
                    paint.color = Color.BLACK
                }
                xPos += imgSize + 15f
            }
        }

        paint.textSize = 8f
        paint.color = Color.GRAY
        canvas.drawText("Este reporte es propiedad de RVLK Tech - Xalapa, Veracruz.", 180f, 825f, paint)

        pdfDocument.finishPage(page)

        // --- COMPARTIR ---
        val file = File(context.cacheDir, "RVLK_Reporte_${service.id}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir Reporte"))
        } catch (e: Exception) { Log.e("PDF", "Error", e) }
    }
}