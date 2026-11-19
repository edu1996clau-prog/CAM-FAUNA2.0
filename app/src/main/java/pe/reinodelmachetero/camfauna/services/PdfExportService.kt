package pe.reinodelmachetero.camfauna.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.reinodelmachetero.camfauna.R
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.model.FieldKind
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.MediaAttachment
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.model.SectionKey
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExportService {

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 34f
    private const val CONTENT_W = PAGE_W - MARGIN * 2f

    private val GREEN_DARK = Color.rgb(24, 61, 50)
    private val GREEN_SUBTLE = Color.rgb(218, 232, 222)
    private val BORDER_SAGE = Color.rgb(194, 209, 198)
    private val BG_LIGHT = Color.rgb(243, 247, 244)
    private val BG_PANEL = Color.rgb(249, 251, 249)
    private val BG_CALLOUT = Color.rgb(236, 243, 238)
    private val TEXT_DARK = Color.rgb(23, 37, 30)
    private val TEXT_MUTED = Color.rgb(78, 96, 86)

    suspend fun generateAndSavePdf(
        context: Context,
        records: List<FieldRecord>,
        allRecordsForMap: List<FieldRecord> = records,
        sectionFilter: SectionKey? = null,
        moduleFilter: ModuleType? = null,
        singleRecord: FieldRecord? = null
    ): SavedDocumentResult = withContext(Dispatchers.IO) {
        val sourceRecords = when {
            singleRecord != null -> listOf(singleRecord)
            moduleFilter != null -> records.filter { it.tipo == moduleFilter }
            sectionFilter != null -> {
                val allowed = FormDefs.SECTIONS[sectionFilter]?.items.orEmpty()
                records.filter { it.tipo in allowed }
            }
            else -> records
        }

        if (sourceRecords.isEmpty()) {
            throw IllegalStateException("No hay registros disponibles para incluir en el PDF.")
        }

        val ordered = sourceRecords.sortedBy { it.creado }
        val doc = PdfDocument()

        try {
            val logoBitmap = decodeResourceBitmap(context, R.drawable.logo_machetero, 256)
            val pacaranaBitmap = decodeResourceBitmap(context, R.drawable.pacarana_ref, 900)

            drawCoverPage(doc, ordered.size, logoBitmap, pacaranaBitmap)

            val mapSource = allRecordsForMap.ifEmpty { sourceRecords }
            val hasMap = SketchMapRenderer.extractCameraPoints(mapSource).cameras.isNotEmpty()

            ordered.forEachIndexed { idx, rec ->
                drawRecordPages(context, doc, rec, idx + 1, mapSource, hasMap)
            }

            val out = ByteArrayOutputStream()
            doc.writeTo(out)
            val pdfBytes = out.toByteArray()

            val slug = when {
                singleRecord != null -> {
                    val modSlug = FormDefs.MODULE_SLUGS[singleRecord.tipo] ?: singleRecord.tipo.key
                    "${modSlug}_${singleRecord.codigo.ifBlank { "ficha" }}"
                }
                moduleFilter != null -> FormDefs.MODULE_SLUGS[moduleFilter] ?: moduleFilter.key
                sectionFilter != null -> sectionFilter.key
                else -> "informe"
            }.replace(Regex("[^a-zA-Z0-9_-]"), "_")

            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val filename = "CAM-FAUNA_${slug}_$dateStr.pdf"

            DocumentStorageHelper.saveExportBytes(
                context = context,
                filename = filename,
                mimeType = "application/pdf",
                bytes = pdfBytes
            )
        } finally {
            doc.close()
        }
    }

    suspend fun generateSeparatePdfsByModule(
        context: Context,
        records: List<FieldRecord>
    ): List<SavedDocumentResult> {
        val populatedModules = FormDefs.MODULE_ORDER.filter { mod -> records.any { it.tipo == mod } }
        val results = mutableListOf<SavedDocumentResult>()
        for (mod in populatedModules) {
            val modRecords = records.filter { it.tipo == mod }
            val res = generateAndSavePdf(
                context = context,
                records = modRecords,
                allRecordsForMap = records,
                sectionFilter = FormDefs.MODULE_DEFS[mod]?.section,
                moduleFilter = mod
            )
            results.add(res)
        }
        return results
    }

    private fun drawCoverPage(
        doc: PdfDocument,
        recordCount: Int,
        logoBitmap: Bitmap?,
        pacaranaBitmap: Bitmap?
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        // Outer green frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        canvas.drawRoundRect(
            RectF(22f, 22f, PAGE_W - 22f, PAGE_H - 22f),
            7f,
            7f,
            framePaint
        )

        // Masthead banner
        val fillGreen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(MARGIN, 34f, PAGE_W - MARGIN, 110f), 6f, 6f, fillGreen)

        val mastheadSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_SUBTLE
            textSize = 8.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "CENTRO DE CONSERVACIÓN \"EL REINO DEL MACHETERO\" · PERÚ",
            MARGIN + 12f,
            52f,
            mastheadSubPaint
        )

        val mastheadTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("CAM-FAUNA", MARGIN + 12f, 78f, mastheadTitlePaint)

        val mastheadDescPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_SUBTLE
            textSize = 10f
        }
        canvas.drawText(
            "Informe Técnico de Registro y Seguimiento de Fauna Silvestre",
            MARGIN + 12f,
            96f,
            mastheadDescPaint
        )

        if (logoBitmap != null) {
            val whiteFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            val logoBox = RectF(PAGE_W - MARGIN - 72f, 40f, PAGE_W - MARGIN - 10f, 102f)
            canvas.drawRoundRect(logoBox, 6f, 6f, whiteFill)
            val dst = Rect(
                (logoBox.left + 3f).toInt(),
                (logoBox.top + 3f).toInt(),
                (logoBox.right - 3f).toInt(),
                (logoBox.bottom - 3f).toInt()
            )
            canvas.drawBitmap(logoBitmap, null, dst, null)
        }

        // Metadata strip
        val bgLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BG_LIGHT }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER_SAGE
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val metaRect = RectF(MARGIN, 118f, PAGE_W - MARGIN, 145f)
        canvas.drawRoundRect(metaRect, 4f, 4f, bgLightPaint)
        canvas.drawRoundRect(metaRect, 4f, 4f, borderPaint)

        val metaTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val dateFormatted = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-PE")).format(Date())
        canvas.drawText(
            "$recordCount registro(s)   |   Emisión: $dateFormatted",
            MARGIN + 12f,
            135f,
            metaTextPaint
        )

        // Presentation Panel
        val panelTop = 154f
        val textX = MARGIN + 16f
        val textMaxW = (CONTENT_W - 32f).toInt()

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 9.2f
        }
        val bulletPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 8.8f
        }
        val calloutPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            textSize = 8.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val p1 = makeLayout(
            "El Centro de Conservación \"El Reino del Machetero\", dedicado a la cría y conservación de la pacarana o machetero (Dinomys branickii) en el Perú, desarrolla acciones de protección de esta especie categorizada como vulnerable, incluyendo procesos de liberación y monitoreo posterior.",
            bodyPaint,
            textMaxW
        )
        val p2 = makeLayout(
            "El sistema CAM-FAUNA estandariza y sistematiza la recopilación de información técnica en campo y recinto mediante cuatro áreas operativas:",
            bodyPaint,
            textMaxW
        )
        val bullets = listOf(
            "• 1. Ubicación de cámaras trampa: instalación georreferenciada, mantenimiento y caracterización de hábitat.",
            "• 2. Registros de fauna: documentación fotográfica, audiovisual y conductual de detecciones en campo.",
            "• 3. Cámaras de seguridad: seguimiento de ejemplares en recinto y evaluación de sesiones de entrenamiento.",
            "• 4. Muestras y evidencias: registro de rastros biológicos, heces, madrigueras, huellas y señales asociadas."
        ).map { makeLayout(it, bulletPaint, textMaxW - 12) }

        val p3 = makeLayout(
            "Cada ficha técnica integra identificación, fecha, coordenadas geográficas en formato decimal y sexagesimal (DMS), observaciones de campo, evidencias adjuntas y croquis relativo de ubicación.",
            bodyPaint,
            textMaxW
        )
        val finLayout = makeLayout(
            "Finalidad: fortalecer la trazabilidad científica y operativa del monitoreo de fauna silvestre, respaldando el seguimiento sistemático del machetero u otras especies.",
            calloutPaint,
            textMaxW - 18
        )

        val finBoxH = finLayout.height + 16f
        val totalPanelH = 30f + p1.height + 8f + p2.height + 6f +
            bullets.sumOf { it.height + 4 } + 6f + p3.height + 10f + finBoxH + 14f

        val panelRect = RectF(MARGIN, panelTop, PAGE_W - MARGIN, panelTop + totalPanelH)
        val bgPanelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BG_PANEL }
        canvas.drawRoundRect(panelRect, 5f, 5f, bgPanelPaint)
        canvas.drawRoundRect(panelRect, 5f, 5f, borderPaint)
        canvas.drawRect(MARGIN, panelTop + 5f, MARGIN + 4.5f, panelTop + totalPanelH - 5f, fillGreen)

        var cy = panelTop + 20f
        val presPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            textSize = 10.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("PRESENTACIÓN", textX, cy, presPaint)
        canvas.drawLine(textX, cy + 4f, textX + 82f, cy + 4f, framePaint)
        cy += 14f

        drawStaticLayout(canvas, p1, textX, cy)
        cy += p1.height + 8f
        drawStaticLayout(canvas, p2, textX, cy)
        cy += p2.height + 6f
        bullets.forEach { b ->
            drawStaticLayout(canvas, b, textX + 8f, cy)
            cy += b.height + 4f
        }
        cy += 4f
        drawStaticLayout(canvas, p3, textX, cy)
        cy += p3.height + 10f

        val finRect = RectF(textX, cy, textX + textMaxW, cy + finBoxH)
        val calloutFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BG_CALLOUT }
        canvas.drawRoundRect(finRect, 4f, 4f, calloutFill)
        canvas.drawRoundRect(finRect, 4f, 4f, framePaint)
        drawStaticLayout(canvas, finLayout, textX + 9f, cy + 8f)

        val panelBottom = panelTop + totalPanelH

        // Reference image container
        if (pacaranaBitmap != null) {
            val imgTop = panelBottom + 12f
            val imgBottom = PAGE_H - 34f
            val containerH = imgBottom - imgTop
            if (containerH > 100f) {
                val containerRect = RectF(MARGIN, imgTop, PAGE_W - MARGIN, imgBottom)
                val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                canvas.drawRoundRect(containerRect, 5f, 5f, whitePaint)
                canvas.drawRoundRect(containerRect, 5f, 5f, borderPaint)

                canvas.drawRoundRect(
                    RectF(MARGIN, imgTop, PAGE_W - MARGIN, imgTop + 18f),
                    4f,
                    4f,
                    fillGreen
                )
                val figHeadPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 8f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                canvas.drawText(
                    "REGISTRO FOTOGRÁFICO DE REFERENCIA · ESPECIE OBJETIVO",
                    MARGIN + 10f,
                    imgTop + 12.5f,
                    figHeadPaint
                )

                val availW = CONTENT_W - 24f
                val availH = containerH - 42f
                val ratio = minOf(availW / pacaranaBitmap.width, availH / pacaranaBitmap.height)
                val drawW = pacaranaBitmap.width * ratio
                val drawH = pacaranaBitmap.height * ratio
                val imgX = MARGIN + (CONTENT_W - drawW) / 2f
                val imgY = imgTop + 22f + (availH - drawH) / 2f
                canvas.drawBitmap(
                    pacaranaBitmap,
                    null,
                    RectF(imgX, imgY, imgX + drawW, imgY + drawH),
                    null
                )

                val captionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = TEXT_MUTED
                    textSize = 8.2f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    "Figura 1. Registro de pacarana (Dinomys branickii) captado mediante cámara trampa en ambiente natural.",
                    PAGE_W / 2f,
                    imgBottom - 7f,
                    captionPaint
                )
            }
        }

        doc.finishPage(page)
    }

    private fun drawRecordPages(
        context: Context,
        doc: PdfDocument,
        rec: FieldRecord,
        recordIndex: Int,
        mapSource: List<FieldRecord>,
        hasMap: Boolean
    ) {
        val def = FormDefs.MODULE_DEFS[rec.tipo] ?: return
        var pageNum = doc.pages.size + 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var canvas = page.canvas
        var y = 32f
        val pageBottomLimit = PAGE_H - 36f

        fun newPage() {
            doc.finishPage(page)
            pageNum += 1
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            canvas = page.canvas
            y = 38f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageBottomLimit) {
                newPage()
            }
        }

        // Running header
        val runHeadPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 7.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("CENTRO DE CONSERVACIÓN \"EL REINO DEL MACHETERO\" · CAM-FAUNA", MARGIN, y, runHeadPaint)
        val rightHead = TextPaint(runHeadPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(
            "FICHA TÉCNICA N.° ${recordIndex.toString().padStart(2, '0')}",
            PAGE_W - MARGIN,
            y,
            rightHead
        )
        val greenLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            strokeWidth = 1f
        }
        canvas.drawLine(MARGIN, y + 4f, PAGE_W - MARGIN, y + 4f, greenLine)
        y += 12f

        // Module header banner
        val fillGreen = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GREEN_DARK }
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 27f), 4f, 4f, fillGreen)
        val bannerTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("$recordIndex. ${def.title}", MARGIN + 10f, y + 18f, bannerTitlePaint)
        y += 33f

        // Metadata line
        val dateStr = rec.fecha.ifBlank { rec.creado.take(10).ifBlank { "No indicada" } }
        val createdStr = rec.creado.replace("T", " ").take(16)
        val metaRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + 20f)
        val bgLight = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BG_LIGHT }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BORDER_SAGE
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        canvas.drawRoundRect(metaRect, 3.5f, 3.5f, bgLight)
        canvas.drawRoundRect(metaRect, 3.5f, 3.5f, borderPaint)
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GREEN_DARK
            textSize = 8.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaText = buildString {
            append("Código: ${rec.codigo.ifBlank { "Sin código" }}   |   Fecha: $dateStr")
            if (createdStr.isNotBlank()) append("   |   Registro: $createdStr")
        }
        canvas.drawText(metaText, MARGIN + 9f, y + 13.5f, metaPaint)
        y += 27f

        // Field items
        data class PdfFieldItem(val label: String, val value: String, val isWide: Boolean)

        val items = def.fields
            .filter { it.type != FieldKind.IMAGE && it.type != FieldKind.MEDIA }
            .mapNotNull { f ->
                val raw = rec.fields[f.id].orEmpty()
                if (raw.isBlank()) return@mapNotNull null
                val formatted = when (f.id) {
                    "lat" -> FormDefs.formatCoordinate(raw, "lat")?.let { "${it.decimal}\n${it.dms}" } ?: raw
                    "lon" -> FormDefs.formatCoordinate(raw, "lon")?.let { "${it.decimal}\n${it.dms}" } ?: raw
                    else -> raw
                }
                PdfFieldItem(f.label, formatted, f.type == FieldKind.TEXTAREA)
            }

        val colGap = 11f
        val colW = (CONTENT_W - colGap) / 2f
        val boxHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 7.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val boxValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 8.7f
        }
        val whiteFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

        var colIdx = 0
        var rowStartY = y
        var rowMaxH = 0f

        fun flushRow() {
            if (colIdx > 0) {
                y = rowStartY + rowMaxH + 7f
                colIdx = 0
                rowMaxH = 0f
            }
        }

        items.forEach { item ->
            if (item.isWide) {
                flushRow()
                val layout = makeLayout(item.value, boxValuePaint, (CONTENT_W - 16f).toInt())
                val boxH = maxOf(34f, 20f + layout.height + 6f)
                ensureSpace(boxH + 8f)

                val rect = RectF(MARGIN, y, PAGE_W - MARGIN, y + boxH)
                canvas.drawRoundRect(rect, 3.5f, 3.5f, whiteFill)
                canvas.drawRoundRect(rect, 3.5f, 3.5f, borderPaint)
                canvas.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 14.5f), 3f, 3f, fillGreen)
                canvas.drawText(item.label, MARGIN + 8f, y + 10.5f, boxHeaderPaint)
                drawStaticLayout(canvas, layout, MARGIN + 8f, y + 18f)
                y += boxH + 7f
            } else {
                val layout = makeLayout(item.value, boxValuePaint, (colW - 14f).toInt())
                val boxH = maxOf(32f, 20f + layout.height + 6f)
                if (colIdx == 0) {
                    ensureSpace(boxH + 8f)
                    rowStartY = y
                    rowMaxH = boxH
                } else {
                    if (boxH > rowMaxH) rowMaxH = boxH
                    if (rowStartY + rowMaxH > pageBottomLimit) {
                        y = rowStartY + rowMaxH + 7f
                        ensureSpace(boxH + 8f)
                        rowStartY = y
                        rowMaxH = boxH
                        colIdx = 0
                    }
                }
                val xPos = if (colIdx == 0) MARGIN else MARGIN + colW + colGap
                val rect = RectF(xPos, rowStartY, xPos + colW, rowStartY + boxH)
                canvas.drawRoundRect(rect, 3.5f, 3.5f, whiteFill)
                canvas.drawRoundRect(rect, 3.5f, 3.5f, borderPaint)
                canvas.drawRoundRect(RectF(xPos, rowStartY, xPos + colW, rowStartY + 14.5f), 3f, 3f, fillGreen)
                canvas.drawText(item.label, xPos + 7f, rowStartY + 10.5f, boxHeaderPaint)
                drawStaticLayout(canvas, layout, xPos + 7f, rowStartY + 18f)

                if (colIdx == 1) {
                    y = rowStartY + rowMaxH + 7f
                    colIdx = 0
                    rowMaxH = 0f
                } else {
                    colIdx = 1
                }
            }
        }
        flushRow()

        // Visual cards: attached images + croquis
        val showCroquis = (rec.tipo == ModuleType.INSTALACION || rec.tipo == ModuleType.CAUTIVERIO_CAM) && hasMap
        val imageCards = mutableListOf<Pair<String, Bitmap>>()
        val videoNotes = mutableListOf<MediaAttachment>()

        rec.attachments.forEach { att ->
            if (att.mimeType.startsWith("image/") && att.localUri.isNotBlank()) {
                val bmp = decodeFileBitmap(att.localUri, 800)
                if (bmp != null) {
                    imageCards.add(att.name to bmp)
                } else {
                    videoNotes.add(att)
                }
            } else {
                videoNotes.add(att)
            }
        }

        val visualItems = mutableListOf<Triple<String, String, Bitmap>>()
        imageCards.forEachIndexed { idx, (name, bmp) ->
            visualItems.add(
                Triple(
                    if (idx == 0) "Fotografía adjunta" else "Fotografía ${idx + 1}",
                    name,
                    bmp
                )
            )
        }
        if (showCroquis) {
            SketchMapRenderer.renderSketchMapBitmap(mapSource, highlightId = rec.id)?.let { bmp ->
                visualItems.add(
                    Triple(
                        "Croquis relativo de cámaras",
                        "Ubicación relativa según coordenadas registradas",
                        bmp
                    )
                )
            }
        }

        if (visualItems.isNotEmpty()) {
            val boxW = colW
            val boxH = boxW * (460f / 900f)
            val cardTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = GREEN_DARK
                textSize = 8.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val captionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = TEXT_MUTED
                textSize = 7.2f
            }
            val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(248, 251, 248) }

            visualItems.chunked(2).forEach { pair ->
                val totalH = 15f + boxH + 14f
                ensureSpace(totalH + 6f)
                pair.forEachIndexed { slot, (title, caption, bmp) ->
                    val xPos = if (slot == 0) MARGIN else MARGIN + colW + colGap
                    canvas.drawText(title, xPos, y + 10f, cardTitlePaint)
                    val frameY = y + 14f
                    val frameRect = RectF(xPos, frameY, xPos + boxW, frameY + boxH)
                    canvas.drawRoundRect(frameRect, 3.5f, 3.5f, cardBg)
                    canvas.drawRoundRect(frameRect, 3.5f, 3.5f, borderPaint)

                    val innerW = boxW - 4f
                    val innerH = boxH - 4f
                    val ratio = minOf(innerW / bmp.width, innerH / bmp.height)
                    val drawW = bmp.width * ratio
                    val drawH = bmp.height * ratio
                    val dx = xPos + (boxW - drawW) / 2f
                    val dy = frameY + (boxH - drawH) / 2f
                    canvas.drawBitmap(bmp, null, RectF(dx, dy, dx + drawW, dy + drawH), null)

                    val capShort = if (caption.length > 44) caption.take(41) + "…" else caption
                    canvas.drawText(capShort, xPos, frameY + boxH + 10f, captionPaint)
                }
                y += totalH + 6f
            }
        }

        videoNotes.forEach { att ->
            ensureSpace(28f)
            val pillRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + 22f)
            canvas.drawRoundRect(pillRect, 3.5f, 3.5f, bgLight)
            canvas.drawRoundRect(pillRect, 3.5f, 3.5f, borderPaint)
            val sizeLabel = att.sizeBytes?.let {
                String.format(Locale.US, " · %.2f MB", it / (1024.0 * 1024.0))
            }.orEmpty()
            val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = TEXT_DARK
                textSize = 8.4f
            }
            canvas.drawText(
                "Archivo adjunto: ${att.name}$sizeLabel (${att.mimeType})",
                MARGIN + 8f,
                y + 14.5f,
                notePaint
            )
            y += 28f
        }

        doc.finishPage(page)
    }

    private fun makeLayout(text: String, paint: TextPaint, widthPx: Int): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, widthPx.coerceAtLeast(40))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(1.5f, 1.05f)
            .build()
    }

    private fun drawStaticLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun decodeResourceBitmap(context: Context, resId: Int, maxDim: Int): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, opts)
            var sample = 1
            while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeFileBitmap(path: String, maxDim: Int): Bitmap? {
        return try {
            val f = File(path)
            if (!f.exists()) return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            var sample = 1
            while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(path, decodeOpts)
        } catch (_: Exception) {
            null
        }
    }
}
