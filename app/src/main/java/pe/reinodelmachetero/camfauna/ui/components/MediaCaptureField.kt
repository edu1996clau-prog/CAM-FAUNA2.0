package pe.reinodelmachetero.camfauna.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import pe.reinodelmachetero.camfauna.model.MediaAttachment
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaCaptureField(
    label: String,
    allowVideo: Boolean,
    attachments: List<MediaAttachment>,
    onImportUris: suspend (List<Uri>) -> List<MediaAttachment>,
    onImportCapturedPhoto: suspend (File, String) -> MediaAttachment,
    onChange: (List<MediaAttachment>) -> Unit
) {
    val palette = LocalCamFaunaPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var uploading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    var pendingPhotoName by remember { mutableStateOf("") }
    var previewItem by remember { mutableStateOf<MediaAttachment?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                uploading = true
                errorMsg = null
                try {
                    val imported = onImportUris(uris)
                    onChange(attachments + imported)
                } catch (e: Exception) {
                    errorMsg = e.message ?: "No se pudieron procesar los archivos."
                } finally {
                    uploading = false
                }
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingPhotoFile
        val name = pendingPhotoName
        pendingPhotoFile = null
        if (success && file != null && file.exists()) {
            scope.launch {
                uploading = true
                errorMsg = null
                try {
                    val imported = onImportCapturedPhoto(file, name)
                    file.delete()
                    onChange(attachments + imported)
                } catch (e: Exception) {
                    errorMsg = e.message ?: "No se pudo guardar la fotografía capturada."
                } finally {
                    uploading = false
                }
            }
        }
    }

    fun launchCameraCapture() {
        val stamp = SimpleDateFormat("yyyy-MM-dd'T'HH-mm-ss", Locale.US).format(Date())
        val name = "CAMFAUNA_$stamp.jpg"
        val cacheFile = File(context.cacheDir, name)
        pendingPhotoFile = cacheFile
        pendingPhotoName = name
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile
        )
        takePictureLauncher.launch(uri)
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            errorMsg = "Permiso de cámara denegado. Habilítalo en Ajustes del teléfono."
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceSubtle,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (uploading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = palette.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Procesando…",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.primaryAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        errorMsg = null
                        val mediaType = if (allowVideo) {
                            ActivityResultContracts.PickVisualMedia.ImageAndVideo
                        } else {
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        }
                        photoPickerLauncher.launch(PickVisualMediaRequest(mediaType))
                    },
                    enabled = !uploading,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.borderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surface,
                        contentColor = palette.primaryAccent
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pick_media_button")
                ) {
                    Icon(
                        imageVector = AppIcons.UploadFile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (allowVideo) "Subir fotos o videos" else "Subir imágenes locales",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = {
                        errorMsg = null
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            launchCameraCapture()
                        } else {
                            cameraPermLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    enabled = !uploading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_camera_button")
                ) {
                    Icon(
                        imageVector = AppIcons.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Usar cámara", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.danger
                )
            }

            if (attachments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    attachments.forEach { att ->
                        val isVideo = att.mimeType.startsWith("video/")
                        Surface(
                            onClick = { previewItem = att },
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isVideo) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 72.dp, height = 56.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(palette.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Movie,
                                            contentDescription = "Video",
                                            tint = palette.primaryAccent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                } else {
                                    AsyncImage(
                                        model = File(att.localUri),
                                        contentDescription = att.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(width = 72.dp, height = 56.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(palette.primaryContainer)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = att.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sizeLabel = att.sizeBytes?.let {
                                        String.format(Locale.US, " · %.2f MB", it / (1024.0 * 1024.0))
                                    }.orEmpty()
                                    Text(
                                        text = "${if (isVideo) "Video" else "Imagen"}$sizeLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onChange(attachments.filterNot { it.id == att.id })
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = AppIcons.DeleteOutline,
                                        contentDescription = "Quitar ${att.name}",
                                        tint = palette.danger
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewItem?.let { item ->
        MediaPreviewDialog(attachment = item, onDismiss = { previewItem = null })
    }
}

@Composable
fun MediaPreviewDialog(
    attachment: MediaAttachment,
    onDismiss: () -> Unit
) {
    val palette = LocalCamFaunaPalette.current
    val isVideo = attachment.mimeType.startsWith("video/")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.borderStrong)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = attachment.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar vista previa",
                            tint = palette.textSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.9f))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isVideo) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoPath(attachment.localUri)
                                    val mc = MediaController(ctx)
                                    mc.setAnchorView(this)
                                    setMediaController(mc)
                                    start()
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AsyncImage(
                            model = File(attachment.localUri),
                            contentDescription = attachment.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
