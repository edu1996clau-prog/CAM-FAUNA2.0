package pe.reinodelmachetero.camfauna.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.LocationOn
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.model.SectionKey
import pe.reinodelmachetero.camfauna.ui.components.CameraSketchMap
import pe.reinodelmachetero.camfauna.ui.components.RecordList
import pe.reinodelmachetero.camfauna.ui.theme.JetBrainsMonoFamily
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette

private fun sectionIcon(key: SectionKey): ImageVector = when (key) {
    SectionKey.UBICACION -> Icons.Filled.LocationOn
    SectionKey.REGISTROS -> AppIcons.Pets
    SectionKey.SEGURIDAD -> AppIcons.Videocam
    SectionKey.MUESTRAS -> AppIcons.Science
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PanelScreen(
    brandHeader: @Composable () -> Unit,
    records: List<FieldRecord>,
    searchQuery: String,
    moduleFilter: ModuleType?,
    onSearchChange: (String) -> Unit,
    onModuleFilterChange: (ModuleType?) -> Unit,
    onOpenSection: (SectionKey) -> Unit,
    onOpenAllRecords: () -> Unit,
    onOpenCroquis: () -> Unit,
    onEditRecord: (FieldRecord) -> Unit,
    onDeleteRecord: (FieldRecord) -> Unit,
    onDownloadRecordPdf: (FieldRecord) -> Unit,
    onExportSketchPng: (String?) -> Unit,
    onOpenPermissions: () -> Unit
) {
    val palette = LocalCamFaunaPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                brandHeader()
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = palette.border)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Panel de monitoreo en campo",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Selecciona una sección para registrar datos, coordenadas GPS y evidencias multimedia.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }

        // 4 Minimalist Core Field Section Cards (2-column grid on medium/wide, 1-column on narrow)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useTwoCols = maxWidth >= 560.dp
            if (useTwoCols) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormDefs.SECTION_ORDER.chunked(2).forEach { rowKeys ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowKeys.forEach { secKey ->
                                Box(modifier = Modifier.weight(1f)) {
                                    SectionCard(
                                        secKey = secKey,
                                        records = records,
                                        onClick = { onOpenSection(secKey) }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormDefs.SECTION_ORDER.forEach { secKey ->
                        SectionCard(
                            secKey = secKey,
                            records = records,
                            onClick = { onOpenSection(secKey) }
                        )
                    }
                }
            }
        }

        // Recent Records
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Registros recientes",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                if (records.isNotEmpty()) {
                    Text(
                        text = "Ver todos (${records.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primaryAccent,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clickable(onClick = onOpenAllRecords)
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("view_all_records_button")
                    )
                }
            }

            RecordList(
                records = records.take(6),
                totalRecordCount = records.size,
                searchQuery = searchQuery,
                moduleFilter = moduleFilter,
                onSearchChange = onSearchChange,
                onModuleFilterChange = onModuleFilterChange,
                onEdit = onEditRecord,
                onDelete = onDeleteRecord,
                onDownloadRecordPdf = onDownloadRecordPdf,
                onCreateFirst = { onOpenSection(SectionKey.UBICACION) }
            )
        }

        // Quick Croquis Preview
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vista rápida de croquis",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "Ampliar croquis",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.primaryAccent,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable(onClick = onOpenCroquis)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("expand_croquis_button")
                )
            }

            CameraSketchMap(
                records = records,
                onSelectRecord = onEditRecord,
                onExportPng = onExportSketchPng
            )
        }

        // Bottom Menu & Device Controls (matches main panel footer card)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {},
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("bottom_panel_button")
                ) {
                    Icon(AppIcons.GridView, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Panel", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onOpenPermissions,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.borderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surface,
                        contentColor = palette.primaryAccent
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_permissions_button")
                ) {
                    Icon(AppIcons.VerifiedUser, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Permisos GPS y cámara", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    secKey: SectionKey,
    records: List<FieldRecord>,
    onClick: () -> Unit
) {
    val palette = LocalCamFaunaPalette.current
    val sec = FormDefs.SECTIONS[secKey] ?: return
    val count = records.count { it.tipo in sec.items }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp)
            .testTag("section_card_${secKey.key}"),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = sectionIcon(secKey),
                        contentDescription = null,
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = "$count ${if (count == 1) "registro" else "registros"}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column {
                Text(
                    text = sec.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = sec.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }
    }
}
