package pe.reinodelmachetero.camfauna.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.services.SketchMapRenderer
import pe.reinodelmachetero.camfauna.ui.theme.JetBrainsMonoFamily
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import java.util.Locale
import kotlin.math.hypot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CameraSketchMap(
    records: List<FieldRecord>,
    onSelectRecord: (FieldRecord) -> Unit,
    onExportPng: (String?) -> Unit
) {
    val palette = LocalCamFaunaPalette.current
    val layout = remember(records) { SketchMapRenderer.extractCameraPoints(records) }
    var selectedId by remember(layout) { mutableStateOf<String?>(null) }

    val selectedCam = layout.cameras.firstOrNull { it.record.id == selectedId } ?: layout.cameras.firstOrNull()

    if (layout.cameras.isEmpty()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = palette.primaryAccent
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Croquis relativo sin puntos todavía",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Registra al menos una cámara trampa o cámara en recinto con coordenadas de latitud y longitud para trazar el esquema relativo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val textMeasurer = rememberTextMeasurer()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Croquis relativo de cámaras trampa",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Representación proporcional según coordenadas WGS84 registradas (no sustituye cartografía oficial).",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { onExportPng(selectedCam?.record?.id) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.borderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surfaceSubtle,
                        contentColor = palette.primaryAccent
                    ),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("download_croquis_png_button")
                ) {
                    Icon(
                        imageVector = AppIcons.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PNG", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.mapPaper,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f)
                        .pointerInput(layout) {
                            detectTapGestures { tap ->
                                val padX = size.width * (56f / 680f)
                                val padY = size.height * (36f / 340f)
                                val plotW = size.width - padX * 2f
                                val plotH = size.height - padY * 2f - size.height * (14f / 340f)
                                val closest = layout.cameras.minByOrNull { cam ->
                                    val cx = padX + cam.x * plotW
                                    val cy = padY + cam.y * plotH
                                    hypot(tap.x - cx, tap.y - cy)
                                }
                                if (closest != null) {
                                    val cx = padX + closest.x * plotW
                                    val cy = padY + closest.y * plotH
                                    if (hypot(tap.x - cx, tap.y - cy) <= 44.dp.toPx()) {
                                        selectedId = closest.record.id
                                    }
                                }
                            }
                        }
                ) {
                    val padX = size.width * (56f / 680f)
                    val padY = size.height * (36f / 340f)
                    val plotW = size.width - padX * 2f
                    val plotH = size.height - padY * 2f - size.height * (14f / 340f)

                    // Grid lines
                    for (i in 0..4) {
                        val step = i / 4f
                        val gx = padX + step * plotW
                        val gy = padY + step * plotH
                        drawLine(palette.mapGrid, Offset(gx, padY), Offset(gx, padY + plotH), strokeWidth = 1.dp.toPx())
                        drawLine(palette.mapGrid, Offset(padX, gy), Offset(padX + plotW, gy), strokeWidth = 1.dp.toPx())
                    }

                    // Plot border
                    drawRect(
                        color = palette.mapFrame,
                        topLeft = Offset(padX, padY),
                        size = Size(plotW, plotH),
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    // North indicator
                    val nx = size.width - 20.dp.toPx()
                    val ny = 18.dp.toPx()
                    val northMeasured = textMeasurer.measure(
                        "N",
                        TextStyle(
                            color = palette.primaryAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    drawText(
                        northMeasured,
                        topLeft = Offset(nx - northMeasured.size.width / 2f, 2.dp.toPx())
                    )
                    val arrow = Path().apply {
                        moveTo(nx, ny)
                        lineTo(nx - 4.5.dp.toPx(), ny + 10.dp.toPx())
                        lineTo(nx, ny + 7.dp.toPx())
                        lineTo(nx + 4.5.dp.toPx(), ny + 10.dp.toPx())
                        close()
                    }
                    drawPath(arrow, color = palette.primaryAccent)

                    // Dashed transect path
                    val sorted = layout.cameras.sortedBy { it.x }
                    if (sorted.size >= 2) {
                        val path = Path()
                        sorted.forEachIndexed { idx, cam ->
                            val cx = padX + cam.x * plotW
                            val cy = padY + cam.y * plotH
                            if (idx == 0) path.moveTo(cx, cy) else path.lineTo(cx, cy)
                        }
                        drawPath(
                            path = path,
                            color = palette.mapTransect,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                            )
                        )
                    }

                    // Camera points
                    layout.cameras.forEach { cam ->
                        val cx = padX + cam.x * plotW
                        val cy = padY + cam.y * plotH
                        val isSelected = selectedCam?.record?.id == cam.record.id
                        val markerColor = if (cam.isCaptivity) palette.captivityCamera else palette.wildCamera

                        if (isSelected) {
                            drawCircle(
                                color = palette.mapSelectionHalo.copy(alpha = 0.22f),
                                radius = 14.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                        }
                        val radius = if (isSelected) 7.5.dp.toPx() else 6.dp.toPx()
                        drawCircle(color = markerColor, radius = radius, center = Offset(cx, cy))
                        drawCircle(
                            color = palette.mapPaper,
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        val labelMeasured = textMeasurer.measure(
                            cam.code,
                            TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = palette.textPrimary
                            )
                        )
                        val lx = minOf(cx + 9.dp.toPx(), padX + plotW - labelMeasured.size.width - 4.dp.toPx())
                        val ly = maxOf(cy - 16.dp.toPx(), padY + 2.dp.toPx())
                        drawText(labelMeasured, topLeft = Offset(lx, ly))
                    }

                    // Coordinate bounds caption
                    val boundsStr = String.format(
                        Locale.US,
                        "Lat: %.4f°..%.4f° · Lon: %.4f°..%.4f°",
                        layout.minLat,
                        layout.maxLat,
                        layout.minLon,
                        layout.maxLon
                    )
                    val boundsMeasured = textMeasurer.measure(
                        boundsStr,
                        TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.5.sp,
                            color = palette.textSecondary
                        )
                    )
                    drawText(
                        boundsMeasured,
                        topLeft = Offset(padX, size.height - boundsMeasured.size.height - 3.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LegendDot(color = palette.wildCamera, label = "Cámara trampa silvestre")
                LegendDot(color = palette.captivityCamera, label = "Cámara en recinto / cautiverio")
                Text(
                    text = "${layout.cameras.size} punto(s)",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
            }

            if (selectedCam != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surfaceSubtle,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = AppIcons.Explore,
                                contentDescription = null,
                                tint = palette.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedCam.code,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val latFmt = FormDefs.formatCoordinate(selectedCam.lat.toString(), "lat")?.decimal.orEmpty()
                            val lonFmt = FormDefs.formatCoordinate(selectedCam.lon.toString(), "lon")?.decimal.orEmpty()
                            Text(
                                text = "$latFmt / $lonFmt",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            text = "Abrir ficha",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.primaryAccent,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clickable { onSelectRecord(selectedCam.record) }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("sketch_open_record_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val palette = LocalCamFaunaPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
    }
}
