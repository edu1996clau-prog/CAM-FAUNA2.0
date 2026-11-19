package pe.reinodelmachetero.camfauna.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.MediaAttachment
import pe.reinodelmachetero.camfauna.model.ModuleType
import java.io.File
import java.util.UUID

class FieldRecordRepository(
    private val context: Context,
    private val dao: FieldRecordDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val mediaDir: File
        get() = File(context.filesDir, "media").apply { if (!exists()) mkdirs() }

    val recordsFlow: Flow<List<FieldRecord>> = dao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun upsertRecord(record: FieldRecord) {
        dao.upsert(record.toEntity())
    }

    suspend fun deleteRecord(record: FieldRecord) {
        dao.deleteById(record.id)
        withContext(Dispatchers.IO) {
            record.attachments.forEach { att ->
                val f = File(att.localUri)
                if (f.exists() && f.parentFile?.absolutePath == mediaDir.absolutePath) {
                    f.delete()
                }
            }
        }
    }

    suspend fun importUriToAppMedia(uri: Uri, forcedMime: String? = null): MediaAttachment =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val mime = forcedMime ?: resolver.getType(uri) ?: "image/jpeg"
            var displayName = resolveFileName(uri)
            if (displayName.isBlank()) {
                val ext = if (mime.startsWith("video/")) "mp4" else "jpg"
                displayName = "CAMFAUNA_${System.currentTimeMillis()}.$ext"
            }

            val id = "${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(6)}"
            val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val destFile = File(mediaDir, "${id}_$safeName")

            resolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            MediaAttachment(
                id = id,
                name = displayName,
                mimeType = mime,
                sizeBytes = destFile.length(),
                localUri = destFile.absolutePath
            )
        }

    suspend fun importFileToAppMedia(sourceFile: File, displayName: String, mimeType: String): MediaAttachment =
        withContext(Dispatchers.IO) {
            val id = "${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(6)}"
            val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val destFile = File(mediaDir, "${id}_$safeName")
            sourceFile.copyTo(destFile, overwrite = true)
            MediaAttachment(
                id = id,
                name = displayName,
                mimeType = mimeType,
                sizeBytes = destFile.length(),
                localUri = destFile.absolutePath
            )
        }

    private fun resolveFileName(uri: Uri): String {
        if (uri.scheme == "file") {
            return File(uri.path.orEmpty()).name
        }
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else ""
                    } else ""
                }.orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun FieldRecordEntity.toDomain(): FieldRecord {
        val parsedFields: Map<String, String> = try {
            json.decodeFromString(fieldsJson)
        } catch (_: Exception) {
            emptyMap()
        }
        val parsedAttachments: List<MediaAttachment> = try {
            json.decodeFromString(attachmentsJson)
        } catch (_: Exception) {
            emptyList()
        }
        return FieldRecord(
            id = id,
            tipo = ModuleType.fromKey(tipo),
            creado = creado,
            actualizado = actualizado,
            fields = parsedFields,
            attachments = parsedAttachments,
            syncStatus = syncStatus
        )
    }

    private fun FieldRecord.toEntity(): FieldRecordEntity {
        return FieldRecordEntity(
            id = id,
            tipo = tipo.key,
            creado = creado,
            actualizado = actualizado,
            fieldsJson = json.encodeToString(fields),
            attachmentsJson = json.encodeToString(attachments),
            syncStatus = syncStatus
        )
    }
}
