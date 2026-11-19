package pe.reinodelmachetero.camfauna.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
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
import androidx.compose.foundation.text.KeyboardOptions
import pe.reinodelmachetero.camfauna.ui.icons.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.ui.theme.JetBrainsMonoFamily
import pe.reinodelmachetero.camfauna.ui.theme.LocalCamFaunaPalette
import java.util.Locale
import kotlin.math.roundToInt

@SuppressLint("MissingPermission")
@Composable
fun GpsCoordinateField(
    lat: String,
    lon: String,
    altitude: String = "",
    showAltitude: Boolean = false,
    requiredLat: Boolean = false,
    requiredLon: Boolean = false,
    requiredAltitude: Boolean = false,
    onChangeLat: (String) -> Unit,
    onChangeLon: (String) -> Unit,
    onChangeAltitude: ((String) -> Unit)? = null
) {
    val palette = LocalCamFaunaPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searching by remember { mutableStateOf(false) }
    var statusMsg by remember {
        mutableStateOf("Presiona \"Obtener GPS\" para autocompletar o ingresa las coordenadas manualmente.")
    }

    val locationManager = remember(context) {
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    var activeListener by remember { mutableStateOf<LocationListener?>(null) }
    var timeoutJob by remember { mutableStateOf<Job?>(null) }

    fun stopLocationUpdates() {
        activeListener?.let { listener ->
            try {
                locationManager.removeUpdates(listener)
            } catch (_: SecurityException) {
            }
        }
        activeListener = null
        timeoutJob?.cancel()
        timeoutJob = null
    }

    DisposableEffect(Unit) {
        onDispose { stopLocationUpdates() }
    }

    fun startGpsFix() {
        if (searching) return
        val hasGps = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val hasNet = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        if (!hasGps && !hasNet) {
            statusMsg = "Señal GPS desactivada. Activa la ubicación del teléfono o ingresa manualmente."
            return
        }

        searching = true
        statusMsg = "Buscando señal GPS del dispositivo…"
        var bestLocation: Location? = null
        val startedAt = System.currentTimeMillis()
        val maxWaitMs = 45_000L
        var finished = false

        fun finish(msg: String, loc: Location?) {
            if (finished) return
            finished = true
            stopLocationUpdates()
            var finalMsg = msg
            if (loc != null) {
                onChangeLat(String.format(Locale.US, "%.6f", loc.latitude))
                onChangeLon(String.format(Locale.US, "%.6f", loc.longitude))
                if (showAltitude && onChangeAltitude != null) {
                    if (loc.hasAltitude()) {
                        val roundedAlt = ((loc.altitude * 10.0).roundToInt() / 10.0)
                        onChangeAltitude(roundedAlt.toString())
                        finalMsg = "Coordenadas y altitud ($roundedAlt m s. n. m.) obtenidas. Precisión: ±${loc.accuracy.roundToInt()} m."
                    } else {
                        finalMsg = "$msg El sensor no reportó altitud; puedes ingresarla manualmente."
                    }
                }
            }
            statusMsg = finalMsg
            searching = false
        }

        fun evaluateLocation(loc: Location) {
            if (finished) return
            val acc = if (loc.hasAccuracy()) loc.accuracy else Float.MAX_VALUE
            val bestAcc = bestLocation?.let { if (it.hasAccuracy()) it.accuracy else Float.MAX_VALUE } ?: Float.MAX_VALUE
            val bestHasAlt = bestLocation?.hasAltitude() == true
            if (bestLocation == null || acc < bestAcc || (loc.hasAltitude() && !bestHasAlt && acc <= 150f)) {
                bestLocation = loc
            }
            val elapsed = System.currentTimeMillis() - startedAt
            if (acc <= 100f && (!showAltitude || loc.hasAltitude() || elapsed >= 4500L)) {
                finish("Coordenadas obtenidas. Precisión aproximada: ${acc.roundToInt()} m.", loc)
            } else if (elapsed >= maxWaitMs) {
                val chosen = bestLocation ?: loc
                finish("Ubicación obtenida con precisión aproximada de ${chosen.accuracy.roundToInt()} m.", chosen)
            } else {
                statusMsg = "Señal detectada (${acc.roundToInt()} m). Afinando precisión de coordenadas…"
            }
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                evaluateLocation(location)
            }

            @Deprecated("Deprecated in Android API")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        activeListener = listener

        try {
            if (hasGps) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000L,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
            }
            if (hasNet) {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    1000L,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
            }
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).forEach { prov ->
                locationManager.getLastKnownLocation(prov)?.let { cached ->
                    val ageMs = System.currentTimeMillis() - cached.time
                    if (ageMs in 0..120_000L) {
                        evaluateLocation(cached)
                    }
                }
            }
        } catch (_: SecurityException) {
            finish("Permiso de ubicación denegado. Habilítalo en Ajustes del teléfono.", null)
            return
        }

        timeoutJob = scope.launch {
            delay(maxWaitMs + 500L)
            if (!finished) {
                val best = bestLocation
                if (best != null) {
                    finish("Ubicación obtenida. Precisión aproximada: ${best.accuracy.roundToInt()} m.", best)
                } else {
                    finish(
                        "No se recibió señal GPS. Puedes ingresar las coordenadas manualmente o reintentar al aire libre.",
                        null
                    )
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            startGpsFix()
        } else {
            statusMsg = "Permiso de ubicación denegado. Habilita la ubicación precisa en Ajustes."
        }
    }

    fun handleGetGpsClick() {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            startGpsFix()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val latFormatted = FormDefs.formatCoordinate(lat, "lat")
    val lonFormatted = FormDefs.formatCoordinate(lon, "lon")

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UBICACIÓN GEOGRÁFICA (WGS84)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    if (requiredLat || requiredLon) {
                        Text(
                            text = "* Obligatorio",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.danger,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = ::handleGetGpsClick,
                    enabled = !searching,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("get_gps_button")
                ) {
                    if (searching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = palette.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buscando GPS…", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(
                            imageVector = AppIcons.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Obtener GPS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.surface,
                unfocusedContainerColor = palette.surface,
                focusedBorderColor = palette.primary,
                unfocusedBorderColor = palette.borderStrong,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary
            )
            val monoInputStyle = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 14.sp,
                fontFeatureSettings = "tnum"
            )

            // Latitud
            Text(
                text = "Latitud (grados decimales)${if (requiredLat) " *" else ""}",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = lat,
                onValueChange = onChangeLat,
                placeholder = { Text("Ej. -12.046374", color = palette.textMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = monoInputStyle,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gps_lat_input")
            )
            if (latFormatted != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = latFormatted.dms,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Longitud
            Text(
                text = "Longitud (grados decimales)${if (requiredLon) " *" else ""}",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = lon,
                onValueChange = onChangeLon,
                placeholder = { Text("Ej. -75.204120", color = palette.textMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = monoInputStyle,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gps_lon_input")
            )
            if (lonFormatted != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = lonFormatted.dms,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }

            if (showAltitude && onChangeAltitude != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Altitud media (m s. n. m.)${if (requiredAltitude) " *" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = altitude,
                    onValueChange = onChangeAltitude,
                    placeholder = { Text("Ej. 850", color = palette.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = monoInputStyle,
                    colors = fieldColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gps_altitude_input")
                )
                if (altitude.trim().isNotEmpty() && altitude.trim().toDoubleOrNull() != null) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "$altitude m s. n. m.",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = statusMsg,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
    }
}
