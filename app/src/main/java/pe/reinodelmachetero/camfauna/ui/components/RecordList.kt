package pe.reinodelmachetero.camfauna.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.MediaAttachment
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.ui.theme.JetBrainsMonoFamily
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordList(
    records: List<FieldRecord>,
    totalRecordCount: Int,
    searchQuery: String,
    moduleFilter: ModuleType?,
    onSearchChange: (String) -> Unit,
    onModuleFilterChange: (ModuleType?) -> Unit,
    onEdit: (FieldRecord) -> Unit,
    onDelete: (FieldRecord) -> Unit,
    onDownloadRecordPdf: (FieldRecord) -> Unit,
    onCreateFirst: (() -> Unit)? = null
) {
    val palette = LocalCamFaunaPalette.current
    var previewMedia by remember { mutableStateOf<MediaAttachment?>(null) }
    var filterExpanded by remember { mutableStateOf(false) }

    val q = searchQuery.trim().lowercase()
    val filtered = remember(records, q, moduleFilter) {
        records.filter { rec ->
            if (moduleFilter != null && rec.tipo != moduleFilter) return@filter false
            if (q.isEmpty()) return@filter true
            rec.tipo.key.lowercase().contains(q) ||
                rec.creado.lowercase().contains(q) ||
                rec.fields.values.any { it.lowercase().contains(q) }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.surface,
        unfocusedContainerColor = palette.surface,
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = palette.borderStrong,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Search + filter bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = palette.textMuted
                )
            },
            placeholder = {
                Text("Buscar por código, especie, individuo o nota…", color = palette.textMuted)
            },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("record_search_input")
        )

        ExposedDropdownMenuBox(
            expanded = filterExpanded,
            onExpandedChange = { filterExpanded = it }
        ) {
            val selectedLabel = if (moduleFilter == null) {
                "Todos los módulos ($totalRecordCount)"
            } else {
                val count = records.count { it.tipo == moduleFilter }
                "${FormDefs.MODULE_DEFS[moduleFilter]?.title.orEmpty()} ($count)"
            }
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filterExpanded) },
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    .testTag("record_module_filter")
            )
            ExposedDropdownMenu(
                expanded = filterExpanded,
                onDismissRequest = { filterExpanded = false },
                containerColor = palette.surface
            ) {
                DropdownMenuItem(
                    text = { Text("Todos los módulos ($totalRecordCount)", color = palette.textPrimary) },
                    onClick = {
                        onModuleFilterChange(null)
                        filterExpanded = false
                    }
                )
                FormDefs.MODULE_ORDER.forEach { mod ->
                    val count = records.count { it.tipo == mod }
                    val title = FormDefs.MODULE_DEFS[mod]?.title ?: mod.key
                    DropdownMenuItem(
                        text = { Text("$title ($count)", color = palette.textPrimary) },
                        onClick = {
                            onModuleFilterChange(mod)
                            filterExpanded = false
                        }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (records.isEmpty()) "Aún no hay registros guardados"
                        else "Sin coincidencias para tu búsqueda",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (records.isEmpty()) {
                            "Selecciona cualquiera de las 4 secciones de campo para registrar instalaciones, fauna, seguimiento o muestras."
                        } else {
                            "Prueba limpiando los filtros o escribiendo otro código de cámara, especie o individuo."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (records.isEmpty() && onCreateFirst != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onCreateFirst,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = palette.onPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("create_first_record_button")
                        ) {
                            Text("Crear primer registro", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column {
                    filtered.forEachIndexed { idx, rec ->
                        val def = FormDefs.MODULE_DEFS[rec.tipo]
                        val latFmt = FormDefs.formatCoordinate(rec.lat, "lat")
                        val lonFmt = FormDefs.formatCoordinate(rec.lon, "lon")

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = rec.codigo.ifBlank { "SIN CÓDIGO" }.uppercase(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = palette.primaryAccent
                                )
                                Text(
                                    text = def?.title ?: rec.tipo.key,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (rec.fecha.isNotBlank()) {
                                    Text(
                                        text = "${rec.fecha}${if (rec.hora.isNotBlank()) " ${rec.hora}" else ""}",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 12.sp,
                                        color = palette.textSecondary
                                    )
                                }
                                if (rec.especie.isNotBlank()) {
                                    Text(
                                        text = "Especie: ${rec.especie}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                                if (rec.edad.isNotBlank()) {
                                    Text(
                                        text = "Edad aprox.: ${rec.edad}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                                if (rec.individuo.isNotBlank()) {
                                    Text(
                                        text = "Individuo: ${rec.individuo}",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 12.sp,
                                        color = palette.textSecondary
                                    )
                                }
                                if (latFmt != null && lonFmt != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = palette.primaryAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${latFmt.decimal}, ${lonFmt.decimal}",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 12.sp,
                                            color = palette.primaryAccent
                                        )
                                    }
                                }
                            }

                            if (rec.notas.isNotBlank()) {
                                Text(
                                    text = rec.notas,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (rec.attachments.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rec.attachments.forEach { att ->
                                        val isVideo = att.mimeType.startsWith("video/")
                                        Surface(
                                            onClick = { previewMedia = att },
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.surfaceSubtle,
                                            border = BorderStroke(1.dp, palette.border)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isVideo) AppIcons.Movie else AppIcons.Image,
                                                    contentDescription = null,
                                                    tint = palette.primaryAccent,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = att.name,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.primaryAccent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onDownloadRecordPdf(rec) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.borderStrong),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = palette.surface,
                                        contentColor = palette.primaryAccent
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .testTag("record_pdf_button_${rec.id}")
                                ) {
                                    Icon(AppIcons.FileDownload, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("PDF", style = MaterialTheme.typography.labelMedium)
                                }

                                OutlinedButton(
                                    onClick = { onEdit(rec) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.borderStrong),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = palette.surface,
                                        contentColor = palette.primaryAccent
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .testTag("record_edit_button_${rec.id}")
                                ) {
                                    Icon(Icons.Filled.Edit, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Editar", style = MaterialTheme.typography.labelMedium)
                                }

                                OutlinedButton(
                                    onClick = { onDelete(rec) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.dangerBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = palette.dangerContainer,
                                        contentColor = palette.danger
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .testTag("record_delete_button_${rec.id}")
                                ) {
                                    Icon(Icons.Filled.Delete, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Eliminar", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        if (idx < filtered.lastIndex) {
                            HorizontalDivider(color = palette.border)
                        }
                    }
                }
            }
        }
    }

    previewMedia?.let { item ->
        MediaPreviewDialog(attachment = item, onDismiss = { previewMedia = null })
    }
}
