package pe.reinodelmachetero.camfauna.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.ui.components.CameraSketchMap
import pe.reinodelmachetero.camfauna.ui.components.ExportBottomCard
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import pe.reinodelmachetero.camfauna.ui.viewmodel.PdfScopeOption

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CroquisScreen(
    records: List<FieldRecord>,
    pdfScope: PdfScopeOption,
    exportingPdf: Boolean,
    exportingExcel: Boolean,
    onSelectRecord: (FieldRecord) -> Unit,
    onExportPng: (String?) -> Unit,
    onRegisterNewCamera: () -> Unit,
    onSelectPdfScope: (PdfScopeOption) -> Unit,
    onExportPdf: (PdfScopeOption) -> Unit,
    onExportExcel: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val palette = LocalCamFaunaPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(
                text = "Croquis espacial de cámaras",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Ubicación relativa generada desde las coordenadas de instalación de cámaras trampa y recintos.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onBackHome,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.borderStrong),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = palette.surface,
                    contentColor = palette.primaryAccent
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("croquis_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Panel", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = onRegisterNewCamera,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("croquis_new_camera_button")
            ) {
                Icon(AppIcons.AddLocationAlt, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Registrar nueva cámara", style = MaterialTheme.typography.labelLarge)
            }
        }

        CameraSketchMap(
            records = records,
            onSelectRecord = onSelectRecord,
            onExportPng = onExportPng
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
