package pe.reinodelmachetero.camfauna.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.model.FieldKind
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.MediaAttachment
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.model.SectionKey
import pe.reinodelmachetero.camfauna.ui.components.ExportBottomCard
import pe.reinodelmachetero.camfauna.ui.components.GpsCoordinateField
import pe.reinodelmachetero.camfauna.ui.components.MediaCaptureField
import pe.reinodelmachetero.camfauna.ui.theme.JetBrainsMonoFamily
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import pe.reinodelmachetero.camfauna.ui.viewmodel.PdfScopeOption
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ModuleFormScreen(
    sectionKey: SectionKey,
    activeModule: ModuleType,
    editingRecord: FieldRecord?,
    allRecords: List<FieldRecord>,
    pdfScope: PdfScopeOption,
    exportingPdf: Boolean,
    exportingExcel: Boolean,
    onSelectModule: (ModuleType) -> Unit,
    onBackHome: () -> Unit,
    onSave: (FieldRecord, Boolean, () -> Unit) -> Unit,
    onCancelEdit: () -> Unit,
    onImportUris: suspend (List<Uri>) -> List<MediaAttachment>,
    onImportCapturedPhoto: suspend (File, String) -> MediaAttachment,
    onSelectPdfScope: (PdfScopeOption) -> Unit,
    onExportPdf: (PdfScopeOption) -> Unit,
    onExportExcel: () -> Unit
) {
    BackHandler { onBackHome() }

    val palette = LocalCamFaunaPalette.current
    val section = FormDefs.SECTIONS[sectionKey] ?: return
    val modDef = FormDefs.MODULE_DEFS[activeModule] ?: return

    val fieldValues = remember { mutableStateMapOf<String, String>() }
    var attachments by remember { mutableStateOf<List<MediaAttachment>>(emptyList()) }
    var formError by remember { mutableStateOf<String?>(null) }

    fun resetValues(editing: FieldRecord?) {
        fieldValues.clear()
        modDef.fields.forEach { f ->
            if (f.type != FieldKind.IMAGE && f.type != FieldKind.MEDIA) {
                fieldValues[f.id] = editing?.fields?.get(f.id).orEmpty()
            }
        }
        attachments = editing?.attachments ?: emptyList()
        formError = null
    }

    LaunchedEffect(activeModule, editingRecord?.id) {
        resetValues(editingRecord)
    }

    val hasLatField = modDef.fields.any { it.id == "lat" }
    val latFieldDef = modDef.fields.firstOrNull { it.id == "lat" }
    val lonFieldDef = modDef.fields.firstOrNull { it.id == "lon" }
    val altFieldDef = modDef.fields.firstOrNull { it.id == "altitud" }
    val hasAltitudeField = altFieldDef != null

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.surface,
        unfocusedContainerColor = palette.surface,
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = palette.borderStrong,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Section header card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = section.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }

        // Sub-module tabs if section has multiple forms
        if (section.items.size > 1) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                section.items.forEach { modKey ->
                    val def = FormDefs.MODULE_DEFS[modKey] ?: return@forEach
                    val isActive = modKey == activeModule
                    if (isActive) {
                        Button(
                            onClick = { onSelectModule(modKey) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = palette.onPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("module_tab_${modKey.key}")
                        ) {
                            Text(def.title, style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSelectModule(modKey) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.borderStrong),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = palette.surface,
                                contentColor = palette.textPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("module_tab_${modKey.key}")
                        ) {
                            Text(def.title, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Main Form Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (editingRecord != null) "Editando: ${modDef.title}" else modDef.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = modDef.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    if (editingRecord != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.warningContainer,
                            border = BorderStroke(1.dp, palette.warningBorder)
                        ) {
                            Text(
                                text = "Editando ${editingRecord.codigo.ifBlank { editingRecord.id.take(8) }}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = palette.warning,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = palette.border)

                if (formError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.dangerContainer,
                        border = BorderStroke(1.dp, palette.dangerBorder)
                    ) {
                        Text(
                            text = formError.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.danger,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }

                modDef.fields.forEach { field ->
                    when {
                        field.id == "lat" && hasLatField -> {
                            GpsCoordinateField(
                                lat = fieldValues["lat"].orEmpty(),
                                lon = fieldValues["lon"].orEmpty(),
                                altitude = fieldValues["altitud"].orEmpty(),
                                showAltitude = hasAltitudeField,
                                requiredLat = latFieldDef?.required == true,
                                requiredLon = lonFieldDef?.required == true,
                                requiredAltitude = altFieldDef?.required == true,
                                onChangeLat = { fieldValues["lat"] = it },
                                onChangeLon = { fieldValues["lon"] = it },
                                onChangeAltitude = { fieldValues["altitud"] = it }
                            )
                        }
                        field.id == "lon" || (field.id == "altitud" && hasLatField) -> {
                            // Handled inside GpsCoordinateField
                        }
                        field.type == FieldKind.IMAGE || field.type == FieldKind.MEDIA -> {
                            MediaCaptureField(
                                label = field.label,
                                allowVideo = field.type == FieldKind.MEDIA,
                                attachments = attachments,
                                onImportUris = onImportUris,
                                onImportCapturedPhoto = onImportCapturedPhoto,
                                onChange = { attachments = it }
                            )
                        }
                        field.type == FieldKind.SELECT -> {
                            var expanded by remember(field.id) { mutableStateOf(false) }
                            Column {
                                FieldLabel(field.label, field.required)
                                Spacer(modifier = Modifier.height(6.dp))
                                ExposedDropdownMenuBox(
                                    expanded = expanded,
                                    onExpandedChange = { expanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = fieldValues[field.id].orEmpty().ifBlank { "Seleccionar…" },
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                        },
                                        colors = textFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                            .testTag("field_${field.id}")
                                    )
                                    ExposedDropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false },
                                        containerColor = palette.surface
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Seleccionar…", color = palette.textMuted) },
                                            onClick = {
                                                fieldValues[field.id] = ""
                                                expanded = false
                                            }
                                        )
                                        field.options.forEach { opt ->
                                            DropdownMenuItem(
                                                text = { Text(opt, color = palette.textPrimary) },
                                                onClick = {
                                                    fieldValues[field.id] = opt
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        field.type == FieldKind.DATE -> {
                            var showDatePicker by remember(field.id) { mutableStateOf(false) }
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FieldLabel(field.label, field.required)
                                    Text(
                                        text = "Hoy",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.primaryAccent,
                                        textDecoration = TextDecoration.Underline,
                                        modifier = Modifier
                                            .clickable {
                                                fieldValues[field.id] = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                            .testTag("today_button_${field.id}")
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = fieldValues[field.id].orEmpty(),
                                    onValueChange = { fieldValues[field.id] = it },
                                    placeholder = { Text("YYYY-MM-DD", color = palette.textMuted) },
                                    trailingIcon = {
                                        IconButton(onClick = { showDatePicker = true }) {
                                            Icon(
                                                imageVector = AppIcons.CalendarToday,
                                                contentDescription = "Seleccionar fecha",
                                                tint = palette.primaryAccent
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("field_${field.id}")
                                )
                            }

                            if (showDatePicker) {
                                val datePickerState = rememberDatePickerState()
                                DatePickerDialog(
                                    onDismissRequest = { showDatePicker = false },
                                    confirmButton = {
                                        TextButton(
                                            onClick = {
                                                datePickerState.selectedDateMillis?.let { millis ->
                                                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                                        timeZone = TimeZone.getTimeZone("UTC")
                                                    }
                                                    fieldValues[field.id] = sdf.format(Date(millis))
                                                }
                                                showDatePicker = false
                                            }
                                        ) { Text("Aceptar") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
                                    }
                                ) {
                                    DatePicker(state = datePickerState)
                                }
                            }
                        }
                        field.type == FieldKind.TIME -> {
                            var showTimePicker by remember(field.id) { mutableStateOf(false) }
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FieldLabel(field.label, field.required)
                                    Text(
                                        text = "Ahora",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.primaryAccent,
                                        textDecoration = TextDecoration.Underline,
                                        modifier = Modifier
                                            .clickable {
                                                fieldValues[field.id] = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                            .testTag("now_button_${field.id}")
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = fieldValues[field.id].orEmpty(),
                                    onValueChange = { fieldValues[field.id] = it },
                                    placeholder = { Text("HH:MM", color = palette.textMuted) },
                                    trailingIcon = {
                                        IconButton(onClick = { showTimePicker = true }) {
                                            Icon(
                                                imageVector = AppIcons.AccessTime,
                                                contentDescription = "Seleccionar hora",
                                                tint = palette.primaryAccent
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("field_${field.id}")
                                )
                            }

                            if (showTimePicker) {
                                val timeState = rememberTimePickerState(is24Hour = true)
                                AlertDialog(
                                    onDismissRequest = { showTimePicker = false },
                                    confirmButton = {
                                        TextButton(
                                            onClick = {
                                                fieldValues[field.id] = String.format(
                                                    Locale.US,
                                                    "%02d:%02d",
                                                    timeState.hour,
                                                    timeState.minute
                                                )
                                                showTimePicker = false
                                            }
                                        ) { Text("Aceptar") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
                                    },
                                    text = { TimePicker(state = timeState) }
                                )
                            }
                        }
                        field.type == FieldKind.TEXTAREA -> {
                            Column {
                                FieldLabel(field.label, field.required)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = fieldValues[field.id].orEmpty(),
                                    onValueChange = { fieldValues[field.id] = it },
                                    placeholder = {
                                        field.placeholder?.let { Text(it, color = palette.textMuted) }
                                    },
                                    minLines = 3,
                                    maxLines = 6,
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("field_${field.id}")
                                )
                            }
                        }
                        else -> {
                            Column {
                                FieldLabel(field.label, field.required)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = fieldValues[field.id].orEmpty(),
                                    onValueChange = { fieldValues[field.id] = it },
                                    placeholder = {
                                        field.placeholder?.let { Text(it, color = palette.textMuted) }
                                    },
                                    singleLine = true,
                                    keyboardOptions = if (field.type == FieldKind.NUMBER) {
                                        KeyboardOptions(keyboardType = KeyboardType.Decimal)
                                    } else {
                                        KeyboardOptions.Default
                                    },
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("field_${field.id}")
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = palette.border)

                // Action Buttons (Save / Clear / Panel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            formError = null
                            for (f in modDef.fields) {
                                if (f.required) {
                                    val v = fieldValues[f.id].orEmpty().trim()
                                    if (v.isEmpty()) {
                                        formError = "Por favor completa el campo obligatorio: \"${f.label}\"."
                                        return@Button
                                    }
                                }
                            }
                            val nowIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                                .format(Date())
                            val payload = FieldRecord(
                                id = editingRecord?.id ?: "${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(6)}",
                                tipo = activeModule,
                                creado = editingRecord?.creado ?: nowIso,
                                actualizado = if (editingRecord != null) nowIso else null,
                                fields = fieldValues.toMap(),
                                attachments = attachments,
                                syncStatus = "synced"
                            )
                            onSave(payload, editingRecord != null) {
                                if (editingRecord == null) {
                                    resetValues(null)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("submit_record_button")
                    ) {
                        Icon(Icons.Filled.Check, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Guardar",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = { resetValues(null) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        border = BorderStroke(1.dp, palette.borderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.surface,
                            contentColor = palette.textSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reset_form_button")
                    ) {
                        Icon(AppIcons.RestartAlt, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Limpiar",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onBackHome,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        border = BorderStroke(1.dp, palette.borderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.surfaceSubtle,
                            contentColor = palette.primaryAccent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("back_to_panel_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Panel",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (editingRecord != null) {
                    OutlinedButton(
                        onClick = onCancelEdit,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.dangerBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.dangerContainer,
                            contentColor = palette.danger
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("cancel_edit_button")
                    ) {
                        Icon(Icons.Filled.Close, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cancelar edición", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        ExportBottomCard(
            records = allRecords,
            pdfScope = pdfScope,
            exportingPdf = exportingPdf,
            exportingExcel = exportingExcel,
            onSelectPdfScope = onSelectPdfScope,
            onExportPdf = onExportPdf,
            onExportExcel = onExportExcel
        )
    }
}

@Composable
private fun FieldLabel(label: String, required: Boolean) {
    val palette = LocalCamFaunaPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary,
            fontWeight = FontWeight.SemiBold
        )
        if (required) {
            Text(
                text = " *",
                style = MaterialTheme.typography.labelMedium,
                color = palette.danger,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
