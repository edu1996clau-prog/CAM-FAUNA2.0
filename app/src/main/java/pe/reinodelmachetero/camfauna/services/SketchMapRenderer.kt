package pe.reinodelmachetero.camfauna.services

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.ModuleType
import java.util.Locale

data class PlottedCamera(
    val record: FieldRecord,
    val code: String,
    val lat: Double,
    val lon: Double,
    val x: Float,
    val y: Float,
    val isCaptivity: Boolean
)

data class CameraLayout(
    val cameras: List<PlottedCamera>,
    val minLat: Double,
    val maxLat: Double,
    val minLon: Double,
    val maxLon: Double
)

object SketchMapRenderer {

    fun extractCameraPoints(records: List<FieldRecord>): CameraLayout {
        val valid = records.mapNotNull { rec ->
            if (rec.tipo != ModuleType.INSTALACION && rec.tipo != ModuleType.CAUTIVERIO_CAM) {
                return@mapNotNull null
            }
            val lat = rec.lat.trim().toDoubleOrNull()
            val lon = rec.lon.trim().toDoubleOrNull()
            if (lat == null || lon == null || !lat.isFinite() || !lon.isFinite()) {
                return@mapNotNull null
            }
            Triple(rec, lat, lon)
        }

        if (valid.isEmpty()) {
            return CameraLayout(emptyList(), 0.0, 0.0, 0.0, 0.0)
        }

        val minLat = valid.minOf { it.second }
        val maxLat = valid.maxOf { it.second }
        val minLon = valid.minOf { it.third }
        val maxLon = valid.maxOf { it.third }

        val cameras = valid.mapIndexed { idx, (rec, lat, lon) ->
            val normX = if (maxLon == minLon) 0.5f else ((lon - minLon) / (maxLon - minLon)).toFloat()
            val normY = if (maxLat == minLat) 0.5f else ((maxLat - lat) / (maxLat - minLat)).toFloat()
            PlottedCamera(
                record = rec,
                code = rec.codigo.ifBlank { "CT-${idx + 1}" },
                lat = lat,
                lon = lon,
                x = normX,
                y = normY,
                isCaptivity = rec.tipo == ModuleType.CAUTIVERIO_CAM
            )
        }

        return CameraLayout(cameras, minLat, maxLat, minLon, maxLon)
    }

    fun renderSketchMapBitmap(
        records: List<FieldRecord>,
        highlightId: String? = null,
        width: Int = 900,
        height: Int = 460
    ): Bitmap? {
        val layout = extractCameraPoints(records)
        if (layout.cameras.isEmpty()) return null

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Topographic paper background
        canvas.drawColor(Color.parseColor("#F4F8F4"))

        val padX = 72f * (width / 900f)
        val padY = 56f * (height / 460f)
        val plotW = width - padX * 2f
        val plotH = height - padY * 2f - 22f * (height / 460f)

        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DCE7DE")
            strokeWidth = 1.2f
            style = Paint.Style.STROKE
        }
        for (i in 0..4) {
            val gx = padX + (plotW * i) / 4f
            val gy = padY + (plotH * i) / 4f
            canvas.drawLine(gx, padY, gx, padY + plotH, gridPaint)
            canvas.drawLine(padX, gy, padX + plotW, gy, gridPaint)
        }

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9BB7A3")
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }
        canvas.drawRect(padX, padY, padX + plotW, padY + plotH, framePaint)

        // Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#183D32")
            textSize = 23f * (width / 900f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("CROQUIS RELATIVO DE CÁMARAS TRAMPA", padX, 34f * (height / 460f), titlePaint)

        // North compass arrow
        val nx = width - 40f * (width / 900f)
        val ny = 34f * (height / 460f)
        val northTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#183D32")
            textSize = 18f * (width / 900f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("N", nx, ny - 10f, northTextPaint)
        val arrowPath = Path().apply {
            moveTo(nx, ny - 6f)
            lineTo(nx - 7f, ny + 10f)
            lineTo(nx, ny + 5f)
            lineTo(nx + 7f, ny + 10f)
            close()
        }
        val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#183D32")
            style = Paint.Style.FILL
        }
        canvas.drawPath(arrowPath, arrowPaint)

        // Connecting transect path
        val sorted = layout.cameras.sortedBy { it.x }
        if (sorted.size >= 2) {
            val transectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#8CB098")
                strokeWidth = 2.5f
                style = Paint.Style.STROKE
                pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
            }
            val path = Path()
            sorted.forEachIndexed { i, cam ->
                val cx = padX + cam.x * plotW
                val cy = padY + cam.y * plotH
                if (i == 0) path.moveTo(cx, cy) else path.lineTo(cx, cy)
            }
            canvas.drawPath(path, transectPaint)
        }

        // Camera markers
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#17241E")
            textSize = 17f * (width / 900f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = 3f
            style = Paint.Style.STROKE
        }
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(51, 24, 61, 50)
            style = Paint.Style.FILL
        }

        layout.cameras.forEach { cam ->
            val cx = padX + cam.x * plotW
            val cy = padY + cam.y * plotH
            val isHighlighted = highlightId != null && cam.record.id == highlightId
            val markerColor = if (cam.isCaptivity) Color.parseColor("#B66B25") else Color.parseColor("#1F6F4C")

            if (isHighlighted) {
                canvas.drawCircle(cx, cy, 20f, haloPaint)
            }
            val radius = if (isHighlighted) 12f else 10f
            val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = markerColor
                style = Paint.Style.FILL
            }
            canvas.drawCircle(cx, cy, radius, markerPaint)
            canvas.drawCircle(cx, cy, radius, borderPaint)

            val textW = labelPaint.measureText(cam.code)
            val labelX = minOf(cx + 14f, padX + plotW - textW - 12f)
            val labelY = maxOf(cy - 14f, padY + 22f)
            canvas.drawRoundRect(
                RectF(labelX - 5f, labelY - 17f, labelX + textW + 5f, labelY + 5f),
                4f,
                4f,
                pillBgPaint
            )
            canvas.drawText(cam.code, labelX, labelY, labelPaint)
        }

        val boundsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5C52")
            textSize = 14f * (width / 900f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val boundsStr = String.format(
            Locale.US,
            "Lat: %.5f° a %.5f°   |   Lon: %.5f° a %.5f°",
            layout.minLat,
            layout.maxLat,
            layout.minLon,
            layout.maxLon
        )
        canvas.drawText(boundsStr, padX, height - 28f, boundsPaint)

        val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#627368")
            textSize = 13.5f * (width / 900f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(
            "${layout.cameras.size} cámara(s) · Verde: silvestre · Ámbar: cautiverio · Esquema relativo",
            padX,
            height - 8f,
            legendPaint
        )

        return bitmap
    }
}
