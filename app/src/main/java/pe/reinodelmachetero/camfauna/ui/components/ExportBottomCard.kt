package pe.reinodelmachetero.camfauna.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.ui.theme.JetBrainsMonoFamily
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import pe.reinodelmachetero.camfauna.ui.viewmodel.PdfScopeOption

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExportBottomCard(
    records: List<FieldRecord>,
    pdfScope: PdfScopeOption,
    exportingPdf: Boolean,
    exportingExcel: Boolean,
    onSelectPdfScope: (PdfScopeOption) -> Unit,
    onExportPdf: (PdfScopeOption) -> Unit,
    onExportExcel: () -> Unit
) {
    val palette = LocalCamFaunaPalette.current
    val populatedModules = remember(records) {
        FormDefs.MODULE_ORDER.filter { mod -> records.any { it.tipo == mod } }
    }

    val effectiveScope: PdfScopeOption = remember(pdfScope, populatedModules) {
        when (pdfScope) {
            is PdfScopeOption.SeparateModules -> {
                if (populatedModules.size > 1) PdfScopeOption.SeparateModules
                else PdfScopeOption.SingleModule(populatedModules.firstOrNull() ?: ModuleType.FAUNA)
            }
            is PdfScopeOption.SingleModule -> {
                when {
                    pdfScope.module in populatedModules -> pdfScope
                    ModuleType.FAUNA in populatedModules -> PdfScopeOption.SingleModule(ModuleType.FAUNA)
                    else -> PdfScopeOption.SingleModule(populatedModules.firstOrNull() ?: ModuleType.FAUNA)
                }
            }
        }
    }

    fun scopeLabel(scope: PdfScopeOption): String {
        return when (scope) {
            is PdfScopeOption.SeparateModules -> "Todos por separado (${populatedModules.size} PDFs)"
            is PdfScopeOption.SingleModule -> {
                val count = records.count { it.tipo == scope.module }
                when (scope.module) {
                    ModuleType.FAUNA -> "2. Registros cámaras trampa ($count)"
                    ModuleType.INSTALACION -> "1. Instalación cámaras trampa ($count)"
                    else -> "${FormDefs.MODULE_DEFS[scope.module]?.title.orEmpty()} ($count)"
                }
            }
        }
    }

    var scopeExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Convertir y descargar tablas de registro",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (records.isEmpty()) {
                    "Guarda al menos un registro para convertir tus tablas a PDF o Excel."
                } else {
                    "${records.size} registro(s) listos para convertir a PDF organizado o libro Excel (.xlsx)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Destino automático: Documentos/CAM-FAUNA (carpeta visible del teléfono)",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = palette.primaryAccent,
                fontWeight = FontWeight.Medium
            )

            if (populatedModules.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                ExposedDropdownMenuBox(
                    expanded = scopeExpanded,
                    onExpandedChange = { scopeExpanded = it }
                ) {
                    OutlinedTextField(
                        value = scopeLabel(effectiveScope),
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = scopeExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.surfaceSubtle,
                            unfocusedContainerColor = palette.surfaceSubtle,
                            focusedBorderColor = palette.primary,
                            unfocusedBorderColor = palette.borderStrong,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                            .testTag("export_pdf_scope_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = scopeExpanded,
                        onDismissRequest = { scopeExpanded = false },
                        containerColor = palette.surface
                    ) {
                        populatedModules.forEach { mod ->
                            val opt = PdfScopeOption.SingleModule(mod)
                            DropdownMenuItem(
                                text = { Text(scopeLabel(opt), color = palette.textPrimary) },
                                onClick = {
                                    onSelectPdfScope(opt)
                                    scopeExpanded = false
                                }
                            )
                        }
                        if (populatedModules.size > 1) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        scopeLabel(PdfScopeOption.SeparateModules),
                                        color = palette.textPrimary
                                    )
                                },
                                onClick = {
                                    onSelectPdfScope(PdfScopeOption.SeparateModules)
                                    scopeExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onExportPdf(effectiveScope) },
                    enabled = !exportingPdf && records.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("export_pdf_button")
                ) {
                    Icon(AppIcons.FileDownload, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (exportingPdf) "Generando PDF…" else "Convertir a PDF",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onExportExcel,
                    enabled = !exportingExcel && records.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surfaceSubtle,
                        contentColor = palette.primaryAccent
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("export_excel_button")
                ) {
                    Icon(AppIcons.TableChart, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (exportingExcel) "Generando Excel…" else "Convertir a Excel (.xlsx)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
