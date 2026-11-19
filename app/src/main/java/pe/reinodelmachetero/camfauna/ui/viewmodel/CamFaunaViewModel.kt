package pe.reinodelmachetero.camfauna.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.data.local.CamFaunaDatabase
import pe.reinodelmachetero.camfauna.data.local.FieldRecordRepository
import pe.reinodelmachetero.camfauna.data.local.SettingsPreferences
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.MediaAttachment
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.model.SectionKey
import pe.reinodelmachetero.camfauna.services.DocumentStorageHelper
import pe.reinodelmachetero.camfauna.services.ExcelExportService
import pe.reinodelmachetero.camfauna.services.PdfExportService
import pe.reinodelmachetero.camfauna.services.SketchMapRenderer
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppView {
    PANEL,
    FORM,
    RECORDS,
    CROQUIS
}

enum class ToastTone {
    SUCCESS,
    ERROR,
    INFO
}

data class ToastMessage(
    val id: Long,
    val message: String,
    val tone: ToastTone,
    val actionUri: Uri? = null,
    val actionMimeType: String? = null
)

sealed class PdfScopeOption {
    data class SingleModule(val module: ModuleType) : PdfScopeOption()
    data object SeparateModules : PdfScopeOption()
}

class CamFaunaViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefs = SettingsPreferences(appContext)
    private val repository = FieldRecordRepository(
        appContext,
        CamFaunaDatabase.getInstance(appContext).fieldRecordDao()
    )

    val records: StateFlow<List<FieldRecord>> = repository.recordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isDarkMode = MutableStateFlow(prefs.isDarkMode())
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentView = MutableStateFlow(AppView.PANEL)
    val currentView: StateFlow<AppView> = _currentView.asStateFlow()

    private val _activeSection = MutableStateFlow(SectionKey.UBICACION)
    val activeSection: StateFlow<SectionKey> = _activeSection.asStateFlow()

    private val _activeModule = MutableStateFlow(ModuleType.INSTALACION)
    val activeModule: StateFlow<ModuleType> = _activeModule.asStateFlow()

    private val _editingRecord = MutableStateFlow<FieldRecord?>(null)
    val editingRecord: StateFlow<FieldRecord?> = _editingRecord.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _moduleFilter = MutableStateFlow<ModuleType?>(null)
    val moduleFilter: StateFlow<ModuleType?> = _moduleFilter.asStateFlow()

    private val _pdfScope = MutableStateFlow<PdfScopeOption>(PdfScopeOption.SingleModule(ModuleType.FAUNA))
    val pdfScope: StateFlow<PdfScopeOption> = _pdfScope.asStateFlow()

    private val _permissionsOpen = MutableStateFlow(false)
    val permissionsOpen: StateFlow<Boolean> = _permissionsOpen.asStateFlow()

    private val _deleteTarget = MutableStateFlow<FieldRecord?>(null)
    val deleteTarget: StateFlow<FieldRecord?> = _deleteTarget.asStateFlow()

    private val _exportingPdf = MutableStateFlow(false)
    val exportingPdf: StateFlow<Boolean> = _exportingPdf.asStateFlow()

    private val _exportingExcel = MutableStateFlow(false)
    val exportingExcel: StateFlow<Boolean> = _exportingExcel.asStateFlow()

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    init {
        DocumentStorageHelper.ensureDocumentsFolder(appContext)
    }

    fun toggleDarkMode() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        prefs.setDarkMode(next)
    }

    fun navigateTo(view: AppView) {
        _currentView.value = view
    }

    fun openSection(sectionKey: SectionKey, modKey: ModuleType? = null) {
        val sec = FormDefs.SECTIONS[sectionKey] ?: return
        _activeSection.value = sectionKey
        _activeModule.value = modKey ?: sec.items.first()
        _editingRecord.value = null
        _currentView.value = AppView.FORM
    }

    fun selectModule(mod: ModuleType) {
        if (_editingRecord.value != null && _editingRecord.value?.tipo != mod) {
            _editingRecord.value = null
        }
        _activeModule.value = mod
    }

    fun editRecord(record: FieldRecord) {
        val def = FormDefs.MODULE_DEFS[record.tipo] ?: return
        _activeSection.value = def.section
        _activeModule.value = record.tipo
        _editingRecord.value = record
        _currentView.value = AppView.FORM
    }

    fun cancelEdit() {
        _editingRecord.value = null
    }

    fun backToPanel() {
        _editingRecord.value = null
        _currentView.value = AppView.PANEL
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun updateModuleFilter(mod: ModuleType?) {
        _moduleFilter.value = mod
    }

    fun updatePdfScope(scope: PdfScopeOption) {
        _pdfScope.value = scope
    }

    fun setPermissionsOpen(open: Boolean) {
        _permissionsOpen.value = open
    }

    fun requestDeleteRecord(record: FieldRecord) {
        _deleteTarget.value = record
    }

    fun dismissDeleteDialog() {
        _deleteTarget.value = null
    }

    fun confirmDeleteRecord() {
        val target = _deleteTarget.value ?: return
        _deleteTarget.value = null
        viewModelScope.launch {
            repository.deleteRecord(target)
            notify("Registro eliminado correctamente.", ToastTone.INFO)
        }
    }

    fun saveRecord(record: FieldRecord, isEdit: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.upsertRecord(record)
            _editingRecord.value = null
            notify(
                if (isEdit) "Cambios guardados en la base de datos local."
                else "Registro guardado en la base de datos local.",
                ToastTone.SUCCESS
            )
            onDone()
        }
    }

    suspend fun importMediaUris(uris: List<Uri>): List<MediaAttachment> {
        return uris.map { uri -> repository.importUriToAppMedia(uri) }
    }

    suspend fun importCapturedPhoto(file: File, displayName: String): MediaAttachment {
        return repository.importFileToAppMedia(file, displayName, "image/jpeg")
    }

    fun exportScopedPdf(overrideScope: PdfScopeOption? = null) {
        val all = records.value
        if (all.isEmpty()) {
            notify("Guarda al menos un registro para generar el informe PDF.", ToastTone.ERROR)
            return
        }

        val populated = FormDefs.MODULE_ORDER.filter { m -> all.any { it.tipo == m } }
        val chosenScope = overrideScope ?: _pdfScope.value

        viewModelScope.launch {
            _exportingPdf.value = true
            try {
                when (chosenScope) {
                    is PdfScopeOption.SeparateModules -> {
                        val results = PdfExportService.generateSeparatePdfsByModule(appContext, all)
                        val first = results.firstOrNull()
                        notify(
                            message = "${results.size} PDF(s) separados guardados en Documentos/CAM-FAUNA.",
                            tone = ToastTone.SUCCESS,
                            actionUri = first?.uri,
                            actionMimeType = "application/pdf"
                        )
                    }
                    is PdfScopeOption.SingleModule -> {
                        val targetMod = when {
                            chosenScope.module in populated -> chosenScope.module
                            ModuleType.FAUNA in populated -> ModuleType.FAUNA
                            else -> populated.first()
                        }
                        val modRecords = all.filter { it.tipo == targetMod }
                        val res = PdfExportService.generateAndSavePdf(
                            context = appContext,
                            records = modRecords,
                            allRecordsForMap = all,
                            sectionFilter = FormDefs.MODULE_DEFS[targetMod]?.section,
                            moduleFilter = targetMod
                        )
                        notify(
                            message = "PDF guardado en ${res.displayFolder}: ${res.filename}",
                            tone = ToastTone.SUCCESS,
                            actionUri = res.uri,
                            actionMimeType = "application/pdf"
                        )
                    }
                }
            } catch (e: Exception) {
                notify(e.message ?: "No se pudo generar el PDF.", ToastTone.ERROR)
            } finally {
                _exportingPdf.value = false
            }
        }
    }

    fun exportSingleRecordPdf(record: FieldRecord) {
        val all = records.value
        viewModelScope.launch {
            try {
                val res = PdfExportService.generateAndSavePdf(
                    context = appContext,
                    records = listOf(record),
                    allRecordsForMap = all,
                    singleRecord = record
                )
                notify(
                    message = "Ficha PDF guardada en ${res.displayFolder}: ${res.filename}",
                    tone = ToastTone.SUCCESS,
                    actionUri = res.uri,
                    actionMimeType = "application/pdf"
                )
            } catch (e: Exception) {
                notify(e.message ?: "No se pudo generar el PDF de la ficha.", ToastTone.ERROR)
            }
        }
    }

    fun exportFullExcel() {
        val all = records.value
        if (all.isEmpty()) {
            notify("Guarda al menos un registro antes de exportar a Excel.", ToastTone.ERROR)
            return
        }
        viewModelScope.launch {
            _exportingExcel.value = true
            try {
                val res = ExcelExportService.exportExcel(appContext, all)
                notify(
                    message = "Excel guardado en ${res.displayFolder}: ${res.filename}",
                    tone = ToastTone.SUCCESS,
                    actionUri = res.uri,
                    actionMimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
            } catch (_: Exception) {
                notify("No se pudo exportar el archivo Excel.", ToastTone.ERROR)
            } finally {
                _exportingExcel.value = false
            }
        }
    }

    fun exportSketchMapPng(highlightId: String? = null) {
        val all = records.value
        viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.Default) {
                    SketchMapRenderer.renderSketchMapBitmap(all, highlightId)
                }
                if (bitmap == null) {
                    notify("No hay cámaras georreferenciadas para exportar.", ToastTone.ERROR)
                    return@launch
                }
                val bytes = withContext(Dispatchers.Default) {
                    ByteArrayOutputStream().use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                        out.toByteArray()
                    }
                }
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val res = DocumentStorageHelper.saveExportBytes(
                    context = appContext,
                    filename = "CAM-FAUNA_croquis_$dateStr.png",
                    mimeType = "image/png",
                    bytes = bytes
                )
                notify(
                    message = "Croquis PNG guardado en ${res.displayFolder}: ${res.filename}",
                    tone = ToastTone.SUCCESS,
                    actionUri = res.uri,
                    actionMimeType = "image/png"
                )
            } catch (_: Exception) {
                notify("No se pudo guardar el croquis PNG.", ToastTone.ERROR)
            }
        }
    }

    fun openDocument(uri: Uri, mimeType: String) {
        DocumentStorageHelper.openOrShareUri(appContext, uri, mimeType)
    }

    fun dismissToast() {
        _toast.value = null
    }

    fun notify(
        message: String,
        tone: ToastTone = ToastTone.SUCCESS,
        actionUri: Uri? = null,
        actionMimeType: String? = null
    ) {
        val id = System.currentTimeMillis()
        _toast.value = ToastMessage(
            id = id,
            message = message,
            tone = tone,
            actionUri = actionUri,
            actionMimeType = actionMimeType
        )
        viewModelScope.launch {
            delay(5000)
            if (_toast.value?.id == id) {
                _toast.value = null
            }
        }
    }
}
