package pe.reinodelmachetero.camfauna.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.ui.components.ExportBottomCard
import pe.reinodelmachetero.camfauna.ui.components.RecordList
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import pe.reinodelmachetero.camfauna.ui.viewmodel.PdfScopeOption

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordsScreen(
    records: List<FieldRecord>,
    searchQuery: String,
    moduleFilter: ModuleType?,
    pdfScope: PdfScopeOption,
    exportingPdf: Boolean,
    exportingExcel: Boolean,
    onSearchChange: (String) -> Unit,
    onModuleFilterChange: (ModuleType?) -> Unit,
    onEditRecord: (FieldRecord) -> Unit,
    onDeleteRecord: (FieldRecord) -> Unit,
    onDownloadRecordPdf: (FieldRecord) -> Unit,
    onCreateFirst: () -> Unit,
    onSelectPdfScope: (PdfScopeOption) -> Unit,
    onExportPdf: (PdfScopeOption) -> Unit,
    onExportExcel: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }

    val palette = LocalCamFaunaPalette.current
    val populatedModules = remember(records) {
        FormDefs.MODULE_ORDER.filter { mod -> records.any { it.tipo == mod } }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Historial de registros",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Consulta, edita o exporta fichas individuales en PDF y hojas de cálculo Excel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onBackHome,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.borderStrong),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = palette.surface,
                    contentColor = palette.primaryAccent
                ),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("records_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Panel", style = MaterialTheme.typography.labelMedium)
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onExportExcel,
                enabled = !exportingExcel && records.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.borderStrong),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = palette.surface,
                    contentColor = palette.primaryAccent
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("records_header_excel_button")
            ) {
                Icon(AppIcons.TableChart, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Exportar Excel", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = {
                    val scope = when {
                        moduleFilter != null -> PdfScopeOption.SingleModule(moduleFilter)
                        populatedModules.size > 1 -> PdfScopeOption.SeparateModules
                        else -> PdfScopeOption.SingleModule(populatedModules.firstOrNull() ?: ModuleType.FAUNA)
                    }
                    onExportPdf(scope)
                },
                enabled = !exportingPdf && records.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("records_header_pdf_button")
            ) {
                Icon(AppIcons.FileDownload, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                val label = when {
                    moduleFilter != null -> "PDF: ${FormDefs.MODULE_DEFS[moduleFilter]?.shortTitle.orEmpty()}"
                    populatedModules.size > 1 -> "PDFs separados por área"
                    else -> "Generar PDF"
                }
                Text(label, style = MaterialTheme.typography.labelLarge)
            }
        }

        RecordList(
            records = records,
            totalRecordCount = records.size,
            searchQuery = searchQuery,
            moduleFilter = moduleFilter,
            onSearchChange = onSearchChange,
            onModuleFilterChange = onModuleFilterChange,
            onEdit = onEditRecord,
            onDelete = onDeleteRecord,
            onDownloadRecordPdf = onDownloadRecordPdf,
            onCreateFirst = onCreateFirst
        )

        ExportBottomCard(
            records = records,
            pdfScope = pdfScope,
            exportingPdf = exportingPdf,
            exportingExcel = exportingExcel,
            onSelectPdfScope = onSelectPdfScope,
            onExportPdf = onExportPdf,
            onExportExcel = onExportExcel
        )
    }
}
