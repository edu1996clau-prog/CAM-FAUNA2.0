package pe.reinodelmachetero.camfauna.ui

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.reinodelmachetero.camfauna.R
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.model.SectionKey
import pe.reinodelmachetero.camfauna.ui.components.ConfirmDeleteDialog
import pe.reinodelmachetero.camfauna.ui.components.PermissionsModal
import pe.reinodelmachetero.camfauna.ui.screens.CroquisScreen
import pe.reinodelmachetero.camfauna.ui.screens.ModuleFormScreen
import pe.reinodelmachetero.camfauna.ui.screens.PanelScreen
import pe.reinodelmachetero.camfauna.ui.screens.RecordsScreen
import pe.reinodelmachetero.camfauna.ui.theme.CamFaunaTheme
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import pe.reinodelmachetero.camfauna.ui.viewmodel.AppView
import pe.reinodelmachetero.camfauna.ui.viewmodel.CamFaunaViewModel
import pe.reinodelmachetero.camfauna.ui.viewmodel.ToastTone

@Composable
fun CamFaunaApp(viewModel: CamFaunaViewModel) {
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val currentView by viewModel.currentView.collectAsStateWithLifecycle()
    val activeSection by viewModel.activeSection.collectAsStateWithLifecycle()
    val activeModule by viewModel.activeModule.collectAsStateWithLifecycle()
    val editingRecord by viewModel.editingRecord.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val moduleFilter by viewModel.moduleFilter.collectAsStateWithLifecycle()
    val pdfScope by viewModel.pdfScope.collectAsStateWithLifecycle()
    val permissionsOpen by viewModel.permissionsOpen.collectAsStateWithLifecycle()
    val deleteTarget by viewModel.deleteTarget.collectAsStateWithLifecycle()
    val exportingPdf by viewModel.exportingPdf.collectAsStateWithLifecycle()
    val exportingExcel by viewModel.exportingExcel.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()

    CamFaunaTheme(darkTheme = isDark) {
        val palette = LocalCamFaunaPalette.current
        val view = LocalView.current
        if (!view.isInEditMode) {
            SideEffect {
                val window = (view.context as? Activity)?.window ?: return@SideEffect
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }

        val brandHeaderRow: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.backToPanel() }
                        .testTag("brand_home_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDark) Color.White.copy(alpha = 0.92f) else Color.Transparent)
                            .padding(if (isDark) 2.dp else 0.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_machetero),
                            contentDescription = "Logo El Reino del Machetero",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CAM-FAUNA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.primaryAccent
                        )
                        Text(
                            text = "Centro de Conservación “El Reino del Machetero”",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = { viewModel.toggleDarkMode() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.borderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surfaceSubtle,
                        contentColor = palette.primaryAccent
                    ),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDark) AppIcons.LightMode else AppIcons.DarkMode,
                        contentDescription = if (isDark) "Cambiar a modo claro" else "Cambiar a modo oscuro",
                        tint = if (isDark) Color(0xFFFBBF24) else palette.primaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isDark) "Modo día" else "Modo noche",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Scaffold(
            containerColor = palette.background,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                        if (currentView != AppView.PANEL) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                    brandHeaderRow()
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        when (currentView) {
                            AppView.PANEL -> PanelScreen(
                                brandHeader = brandHeaderRow,
                                records = records,
                                searchQuery = searchQuery,
                                moduleFilter = moduleFilter,
                                onSearchChange = viewModel::updateSearchQuery,
                                onModuleFilterChange = viewModel::updateModuleFilter,
                                onOpenSection = { sec -> viewModel.openSection(sec) },
                                onOpenAllRecords = { viewModel.navigateTo(AppView.RECORDS) },
                                onOpenCroquis = { viewModel.navigateTo(AppView.CROQUIS) },
                                onEditRecord = viewModel::editRecord,
                                onDeleteRecord = viewModel::requestDeleteRecord,
                                onDownloadRecordPdf = viewModel::exportSingleRecordPdf,
                                onExportSketchPng = { viewModel.exportSketchMapPng(it) },
                                onOpenPermissions = { viewModel.setPermissionsOpen(true) }
                            )

                            AppView.FORM -> ModuleFormScreen(
                                sectionKey = activeSection,
                                activeModule = activeModule,
                                editingRecord = editingRecord,
                                allRecords = records,
                                pdfScope = pdfScope,
                                exportingPdf = exportingPdf,
                                exportingExcel = exportingExcel,
                                onSelectModule = viewModel::selectModule,
                                onBackHome = viewModel::backToPanel,
                                onSave = viewModel::saveRecord,
                                onCancelEdit = viewModel::cancelEdit,
                                onImportUris = viewModel::importMediaUris,
                                onImportCapturedPhoto = viewModel::importCapturedPhoto,
                                onSelectPdfScope = viewModel::updatePdfScope,
                                onExportPdf = { viewModel.exportScopedPdf(it) },
                                onExportExcel = viewModel::exportFullExcel
                            )

                            AppView.RECORDS -> RecordsScreen(
                                records = records,
                                searchQuery = searchQuery,
                                moduleFilter = moduleFilter,
                                pdfScope = pdfScope,
                                exportingPdf = exportingPdf,
                                exportingExcel = exportingExcel,
                                onSearchChange = viewModel::updateSearchQuery,
                                onModuleFilterChange = viewModel::updateModuleFilter,
                                onEditRecord = viewModel::editRecord,
                                onDeleteRecord = viewModel::requestDeleteRecord,
                                onDownloadRecordPdf = viewModel::exportSingleRecordPdf,
                                onCreateFirst = { viewModel.openSection(SectionKey.UBICACION) },
                                onSelectPdfScope = viewModel::updatePdfScope,
                                onExportPdf = { viewModel.exportScopedPdf(it) },
                                onExportExcel = viewModel::exportFullExcel,
                                onBackHome = viewModel::backToPanel
                            )

                            AppView.CROQUIS -> CroquisScreen(
                                records = records,
                                pdfScope = pdfScope,
                                exportingPdf = exportingPdf,
                                exportingExcel = exportingExcel,
                                onSelectRecord = viewModel::editRecord,
                                onExportPng = { viewModel.exportSketchMapPng(it) },
                                onRegisterNewCamera = {
                                    viewModel.openSection(SectionKey.UBICACION, ModuleType.INSTALACION)
                                },
                                onSelectPdfScope = viewModel::updatePdfScope,
                                onExportPdf = { viewModel.exportScopedPdf(it) },
                                onExportExcel = viewModel::exportFullExcel,
                                onBackHome = viewModel::backToPanel
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "CAM-FAUNA · Base de datos local conectada con respaldo automático en el dispositivo.",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            color = palette.textMuted,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }

                // Non-blocking Toast Overlay
                toast?.let { currentToast ->
                    val (bg, border, fg) = when (currentToast.tone) {
                        ToastTone.ERROR -> Triple(
                            palette.dangerContainer,
                            palette.dangerBorder,
                            palette.danger
                        )
                        ToastTone.INFO -> Triple(
                            palette.surface,
                            palette.borderStrong,
                            palette.primaryAccent
                        )
                        ToastTone.SUCCESS -> Triple(
                            palette.successContainer,
                            palette.successBorder,
                            palette.success
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .widthIn(max = 520.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(1.dp, border),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = currentToast.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = fg,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (currentToast.actionUri != null && currentToast.actionMimeType != null) {
                                TextButton(
                                    onClick = {
                                        viewModel.openDocument(
                                            currentToast.actionUri,
                                            currentToast.actionMimeType
                                        )
                                    }
                                ) {
                                    Text("Abrir", color = fg, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(
                                onClick = viewModel::dismissToast,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Cerrar notificación",
                                    tint = fg,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        PermissionsModal(
            open = permissionsOpen,
            onClose = { viewModel.setPermissionsOpen(false) }
        )

        ConfirmDeleteDialog(
            open = deleteTarget != null,
            recordLabel = deleteTarget?.let {
                it.codigo.ifBlank { it.id.take(8) }
            }.orEmpty(),
            onConfirm = viewModel::confirmDeleteRecord,
            onCancel = viewModel::dismissDeleteDialog
        )
    }
}
