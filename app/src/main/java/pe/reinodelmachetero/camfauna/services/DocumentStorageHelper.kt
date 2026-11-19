package pe.reinodelmachetero.camfauna.services

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class SavedDocumentResult(
    val filename: String,
    val uri: Uri?,
    val displayFolder: String
)

object DocumentStorageHelper {

    suspend fun saveExportBytes(
        context: Context,
        filename: String,
        mimeType: String,
        bytes: ByteArray
    ): SavedDocumentResult = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOCUMENTS}/CAM-FAUNA")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val collection = MediaStore.Files.getContentUri("external")
            val itemUri = resolver.insert(collection, values)
            if (itemUri != null) {
                try {
                    resolver.openOutputStream(itemUri)?.use { out ->
                        out.write(bytes)
                    }
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                    return@withContext SavedDocumentResult(
                        filename = filename,
                        uri = itemUri,
                        displayFolder = "Documentos/CAM-FAUNA"
                    )
                } catch (_: Exception) {
                    resolver.delete(itemUri, null, null)
                }
            }
        }

        // Fallback for API < 29 or if MediaStore insert fails
        val exportsDir = File(context.filesDir, "exports").apply { if (!exists()) mkdirs() }
        val file = File(exportsDir, filename)
        file.writeBytes(bytes)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        SavedDocumentResult(
            filename = filename,
            uri = uri,
            displayFolder = "Documentos internos CAM-FAUNA"
        )
    }

    fun ensureDocumentsFolder(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return true
        }
        return try {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "CAM-FAUNA"
            )
            dir.exists() || dir.mkdirs()
        } catch (_: Exception) {
            File(context.filesDir, "exports").apply { if (!exists()) mkdirs() }.exists()
        }
    }

    fun openOrShareUri(context: Context, uri: Uri, mimeType: String) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(Intent.createChooser(viewIntent, "Abrir archivo"))
        } catch (_: Exception) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(Intent.createChooser(shareIntent, "Compartir archivo"))
            } catch (_: Exception) {
                // No viewer installed
            }
        }
    }
}
