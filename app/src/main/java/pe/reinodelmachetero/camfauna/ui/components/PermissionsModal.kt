package pe.reinodelmachetero.camfauna.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import pe.reinodelmachetero.camfauna.model.PermissionState
import pe.reinodelmachetero.camfauna.services.DocumentStorageHelper
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import java.util.Locale
import kotlin.math.roundToInt

@SuppressLint("MissingPermission")
@Composable
fun PermissionsModal(
    open: Boolean,
    onClose: () -> Unit
) {
    if (!open) return

    val palette = LocalCamFaunaPalette.current
    val context = LocalContext.current

    fun checkGpsState(): PermissionState {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return if (fine || coarse) PermissionState.GRANTED else PermissionState.PROMPT
    }

    fun checkCamState(): PermissionState {
        val cam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        return if (cam) PermissionState.GRANTED else PermissionState.PROMPT
    }

    var geoState by remember { mutableStateOf(checkGpsState()) }
    var camState by remember { mutableStateOf(checkCamState()) }
    var storageState by remember {
        mutableStateOf(
            if (DocumentStorageHelper.ensureDocumentsFolder(context)) PermissionState.GRANTED
            else PermissionState.PROMPT
        )
    }
    var feedback by remember { mutableStateOf<String?>(null) }

    fun testLastKnownGps() {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val pos = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        feedback = if (pos != null) {
            String.format(
                Locale.US,
                "GPS autorizado. Posición detectada (%.5f, %.5f · precisión ±%d m).",
                pos.latitude,
                pos.longitude,
                pos.accuracy.roundToInt()
            )
        } else {
            "GPS autorizado. En campo abierto obtendrá la señal satelital al presionar \"Obtener GPS\"."
        }
    }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            geoState = PermissionState.GRANTED
            testLastKnownGps()
        } else {
            geoState = PermissionState.DENIED
            feedback = "Permiso de ubicación denegado. Actívalo en Ajustes > Aplicaciones > CAM-FAUNA."
        }
    }

    val camLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            camState = PermissionState.GRANTED
            feedback = "Cámara autorizada para capturar fotografías directamente en los formularios."
        } else {
            camState = PermissionState.DENIED
            feedback = "Permiso de cámara denegado. Actívalo en Ajustes > Aplicaciones > CAM-FAUNA."
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.borderStrong)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = AppIcons.VerifiedUser,
                            contentDescription = null,
                            tint = palette.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Permisos del dispositivo en campo",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar ventana",
                            tint = palette.textSecondary
                        )
                    }
                }
                HorizontalDivider(color = palette.border)

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Autoriza la ubicación GPS, la cámara y la carpeta de documentos para autocompletar coordenadas, tomar fotos y guardar tus PDF y Excel en Documentos/CAM-FAUNA.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )

                    PermissionRowCard(
                        icon = AppIcons.MyLocation,
                        title = "Ubicación GPS",
                        description = "Autocompleta latitud y longitud en instalaciones, fauna y muestras.",
                        state = geoState,
                        buttonLabel = if (geoState == PermissionState.GRANTED) "Probar GPS" else "Activar GPS",
                        testTag = "perm_gps_button",
                        onClick = {
                            if (checkGpsState() == PermissionState.GRANTED) {
                                geoState = PermissionState.GRANTED
                                testLastKnownGps()
                            } else {
                                gpsLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                    )

                    PermissionRowCard(
                        icon = AppIcons.CameraAlt,
                        title = "Cámara y galería",
                        description = "Permite tomar fotos directas y adjuntar imágenes o videos del teléfono.",
                        state = camState,
                        buttonLabel = if (camState == PermissionState.GRANTED) "Probar cámara" else "Activar cámara",
                        testTag = "perm_camera_button",
                        onClick = {
                            if (checkCamState() == PermissionState.GRANTED) {
                                camState = PermissionState.GRANTED
                                feedback = "Cámara autorizada y lista. La galería usa el selector seguro del sistema sin requerir permisos amplios."
                            } else {
                                camLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    )

                    PermissionRowCard(
                        icon = AppIcons.FolderOpen,
                        title = "Carpeta visible (Documentos)",
                        description = "Guarda los archivos PDF, Excel y croquis PNG en Documentos/CAM-FAUNA.",
                        state = storageState,
                        buttonLabel = "Verificar carpeta",
                        testTag = "perm_folder_button",
                        onClick = {
                            val ok = DocumentStorageHelper.ensureDocumentsFolder(context)
                            storageState = if (ok) PermissionState.GRANTED else PermissionState.PROMPT
                            feedback = "Almacenamiento listo: carpeta Documentos/CAM-FAUNA disponible para guardar tus PDF y Excel."
                        }
                    )

                    if (feedback != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.successContainer,
                            border = BorderStroke(1.dp, palette.successBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.success,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = feedback.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.success
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = palette.border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onClose,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.borderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.surface,
                            contentColor = palette.textPrimary
                        ),
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Text("Listo", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

private data class PermissionBadgeStyle(
    val text: String,
    val textColor: androidx.compose.ui.graphics.Color,
    val bgColor: androidx.compose.ui.graphics.Color,
    val borderColor: androidx.compose.ui.graphics.Color
)

@Composable
private fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    description: String,
    state: PermissionState,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = LocalCamFaunaPalette.current
    val badge = when (state) {
        PermissionState.GRANTED -> PermissionBadgeStyle("Permitido", palette.success, palette.successContainer, palette.successBorder)
        PermissionState.DENIED -> PermissionBadgeStyle("Bloqueado", palette.danger, palette.dangerContainer, palette.dangerBorder)
        PermissionState.PROMPT -> PermissionBadgeStyle("Pendiente", palette.warning, palette.warningContainer, palette.warningBorder)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surfaceSubtle,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badge.bgColor,
                    border = BorderStroke(1.dp, badge.borderColor)
                ) {
                    Text(
                        text = badge.text,
                        style = MaterialTheme.typography.labelSmall,
                        color = badge.textColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag(testTag)
            ) {
                Text(buttonLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
