package pe.reinodelmachetero.camfauna.data

import pe.reinodelmachetero.camfauna.model.CoordinateFormatResult
import pe.reinodelmachetero.camfauna.model.FieldKind
import pe.reinodelmachetero.camfauna.model.FieldSchema
import pe.reinodelmachetero.camfauna.model.ModuleDef
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.model.SectionDef
import pe.reinodelmachetero.camfauna.model.SectionKey
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong

object FormDefs {

    val SECTIONS: Map<SectionKey, SectionDef> = mapOf(
        SectionKey.UBICACION to SectionDef(
            key = SectionKey.UBICACION,
            number = "01",
            title = "1. Ubicación cámaras trampa",
            shortTitle = "Ubicación cámaras",
            subtitle = "Instalación, entorno del hábitat y revisiones",
            hint = "Instalación de cámara con resumen del hábitat y revisiones periódicas.",
            items = listOf(ModuleType.INSTALACION, ModuleType.REVISION)
        ),
        SectionKey.REGISTROS to SectionDef(
            key = SectionKey.REGISTROS,
            number = "02",
            title = "2. Registros cámaras trampa",
            shortTitle = "Registros fauna",
            subtitle = "Fotos, videos y fauna detectada en campo",
            hint = "Eventos de fauna silvestre captados por cámaras trampa.",
            items = listOf(ModuleType.FAUNA)
        ),
        SectionKey.SEGURIDAD to SectionDef(
            key = SectionKey.SEGURIDAD,
            number = "03",
            title = "3. Cámaras de seguridad",
            shortTitle = "Cámaras seguridad",
            subtitle = "Seguimiento en recinto y sesiones de entrenamiento",
            hint = "Monitoreo del individuo en recinto y registro de entrenamiento.",
            items = listOf(ModuleType.CAUTIVERIO_CAM, ModuleType.CAUTIVERIO_SEG)
        ),
        SectionKey.MUESTRAS to SectionDef(
            key = SectionKey.MUESTRAS,
            number = "04",
            title = "4. Muestras",
            shortTitle = "Muestras y evidencias",
            subtitle = "Heces, plantas, madrigueras, huellas y rastros",
            hint = "Evidencias biológicas y señales encontradas en campo.",
            items = listOf(ModuleType.MUESTRA)
        )
    )

    val SECTION_ORDER: List<SectionKey> = listOf(
        SectionKey.UBICACION,
        SectionKey.REGISTROS,
        SectionKey.SEGURIDAD,
        SectionKey.MUESTRAS
    )

    val MODULE_DEFS: Map<ModuleType, ModuleDef> = mapOf(
        ModuleType.INSTALACION to ModuleDef(
            type = ModuleType.INSTALACION,
            section = SectionKey.UBICACION,
            title = "Instalación de cámara",
            shortTitle = "Instalación",
            hint = "Registra cada cámara con un código único y su ubicación geográfica.",
            fields = listOf(
                FieldSchema("codigo", "Código de cámara", FieldKind.TEXT, true, "Ej. CT-01"),
                FieldSchema("fecha", "Fecha de instalación", FieldKind.DATE, true),
                FieldSchema("marca", "Marca / modelo", FieldKind.TEXT, false, "Marca y modelo"),
                FieldSchema("responsable", "Responsable", FieldKind.TEXT, false, "Nombre del evaluador"),
                FieldSchema("ubicacion", "Ubicación descriptiva / sector", FieldKind.TEXT, false, "Ej. Sector de liberación, parcela o recinto"),
                FieldSchema("lat", "Latitud (grados decimales)", FieldKind.COORD, true),
                FieldSchema("lon", "Longitud (grados decimales)", FieldKind.COORD, true),
                FieldSchema("altitud", "Altitud media (m s. n. m.)", FieldKind.NUMBER, false, "Ej. 850"),
                FieldSchema("altura", "Altura de instalación (m)", FieldKind.NUMBER, false, "Ej. 0.45"),
                FieldSchema(
                    "orientacion",
                    "Orientación",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Norte", "Noreste", "Este", "Sureste", "Sur", "Suroeste", "Oeste", "Noroeste")
                ),
                FieldSchema(
                    "habitat",
                    "Tipo de hábitat / vegetación",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Bosque primario", "Bosque secundario", "Bosque ribereño", "Purma", "Plantación", "Área agrícola", "Otro")
                ),
                FieldSchema(
                    "dosel",
                    "Cobertura del dosel",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Abierto (< 25 %)", "Parcial (25–75 %)", "Cerrado (> 75 %)")
                ),
                FieldSchema(
                    "terreno",
                    "Terreno / pendiente",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Plano", "Pendiente suave", "Pendiente moderada", "Pendiente fuerte", "Quebrada")
                ),
                FieldSchema(
                    "agua",
                    "Fuente de agua cercana",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Río", "Quebrada", "Cocha / poza", "Ninguna observada")
                ),
                FieldSchema(
                    "impacto",
                    "Actividad humana cercana",
                    FieldKind.SELECT,
                    false,
                    options = listOf("No observadas", "Trocha / camino", "Agricultura", "Ganadería", "Tala", "Caza", "Otras")
                ),
                FieldSchema("notas", "Observaciones", FieldKind.TEXTAREA, false, "Detalles del montaje, microhábitat, ángulo o referencias cercanas"),
                FieldSchema("foto", "Fotografía de instalación y entorno", FieldKind.IMAGE, false)
            )
        ),
        ModuleType.REVISION to ModuleDef(
            type = ModuleType.REVISION,
            section = SectionKey.UBICACION,
            title = "Revisión de cámara",
            shortTitle = "Revisión",
            hint = "Registra cada visita de mantenimiento o descarga de datos.",
            fields = listOf(
                FieldSchema("codigo", "Código de cámara", FieldKind.TEXT, true, "Ej. CT-01"),
                FieldSchema("fecha", "Fecha de revisión", FieldKind.DATE, true),
                FieldSchema("hora", "Hora", FieldKind.TIME, false),
                FieldSchema("responsable", "Responsable", FieldKind.TEXT, false, "Nombre del evaluador"),
                FieldSchema(
                    "estado",
                    "Estado de cámara",
                    FieldKind.SELECT,
                    true,
                    options = listOf("Funcionando", "Sin energía", "Daño físico", "Perdida / robada", "No encontrada", "Otro")
                ),
                FieldSchema(
                    "bateria",
                    "Nivel de batería",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Alta", "Media", "Baja", "Agotada", "No verificado")
                ),
                FieldSchema(
                    "memoria",
                    "Estado de memoria SD",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Correcta", "Descargada", "Llenada", "Dañada", "Reemplazada", "No verificado")
                ),
                FieldSchema("archivos", "Número de fotos / videos descargados", FieldKind.NUMBER, false, "0"),
                FieldSchema(
                    "accion",
                    "Acción realizada",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Cambio de baterías", "Cambio de memoria", "Descarga de archivos", "Reinstalación", "Limpieza", "Ninguna", "Otra")
                ),
                FieldSchema("notas", "Observaciones", FieldKind.TEXTAREA, false, "Incidencias o notas de mantenimiento")
            )
        ),
        ModuleType.FAUNA to ModuleDef(
            type = ModuleType.FAUNA,
            section = SectionKey.REGISTROS,
            title = "Registro de fauna",
            shortTitle = "Registro de fauna",
            hint = "Anota cada evento de fauna identificado en las fotografías o videos.",
            fields = listOf(
                FieldSchema("codigo", "Código de cámara", FieldKind.TEXT, true, "Ej. CT-01"),
                FieldSchema("lat", "Latitud del evento", FieldKind.COORD, false),
                FieldSchema("lon", "Longitud del evento", FieldKind.COORD, false),
                FieldSchema("fecha", "Fecha del evento", FieldKind.DATE, true),
                FieldSchema("hora", "Hora del evento", FieldKind.TIME, false),
                FieldSchema("especie", "Nombre común / identificación", FieldKind.TEXT, true, "Ej. Machetero / Pacarana"),
                FieldSchema("cientifico", "Nombre científico", FieldKind.TEXT, false, "Ej. Dinomys branickii"),
                FieldSchema("cantidad", "Número de individuos", FieldKind.NUMBER, true, "1"),
                FieldSchema(
                    "edad",
                    "Edad aproximada",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Cría", "Juvenil", "Subadulto", "Adulto", "Adulto mayor", "Mixto", "No determinada")
                ),
                FieldSchema(
                    "sexo",
                    "Sexo",
                    FieldKind.SELECT,
                    false,
                    options = listOf("No determinado", "Macho", "Hembra", "Mixto")
                ),
                FieldSchema(
                    "comportamiento",
                    "Comportamiento",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Desplazamiento", "Alimentación", "Descanso", "Interacción social", "Cuidado parental", "Otro")
                ),
                FieldSchema(
                    "evidencia",
                    "Tipo de evidencia",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Fotografía", "Video", "Fotografía y video")
                ),
                FieldSchema("archivo", "Código de archivo / foto", FieldKind.TEXT, false, "Ej. CT01_00034"),
                FieldSchema("individuo", "Código de individuo", FieldKind.TEXT, false, "Ej. IND-01"),
                FieldSchema("foto", "Adjuntar imágenes o videos", FieldKind.MEDIA, false),
                FieldSchema("notas", "Observaciones", FieldKind.TEXTAREA, false, "Descripción del evento o marcas particulares")
            )
        ),
        ModuleType.CAUTIVERIO_CAM to ModuleDef(
            type = ModuleType.CAUTIVERIO_CAM,
            section = SectionKey.SEGURIDAD,
            title = "Instalación de cámara en cautiverio",
            shortTitle = "Cámara en recinto",
            hint = "Vincula la cámara al animal y al recinto donde se realiza el seguimiento.",
            fields = listOf(
                FieldSchema("codigo", "Código de cámara", FieldKind.TEXT, true, "Ej. CTC-01"),
                FieldSchema("individuo", "Código de individuo", FieldKind.TEXT, true, "Ej. IND-01"),
                FieldSchema("especie", "Especie", FieldKind.TEXT, true, "Nombre común"),
                FieldSchema("fecha", "Fecha de instalación", FieldKind.DATE, true),
                FieldSchema("recinto", "Código / nombre del recinto", FieldKind.TEXT, true, "Ej. REC-01"),
                FieldSchema("ubicacion", "Ubicación dentro del recinto", FieldKind.TEXT, false, "Ej. zona de alimentación"),
                FieldSchema("marca", "Marca / modelo", FieldKind.TEXT, false, "Marca y modelo"),
                FieldSchema(
                    "objetivo",
                    "Objetivo del monitoreo",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Entrenamiento", "Conducta", "Alimentación", "Uso del recinto", "Bienestar", "Otro")
                ),
                FieldSchema("lat", "Latitud (opcional)", FieldKind.COORD, false),
                FieldSchema("lon", "Longitud (opcional)", FieldKind.COORD, false),
                FieldSchema("foto", "Fotografía del montaje", FieldKind.IMAGE, false),
                FieldSchema("notas", "Observaciones", FieldKind.TEXTAREA, false, "Cobertura visual o detalles del recinto")
            )
        ),
        ModuleType.CAUTIVERIO_SEG to ModuleDef(
            type = ModuleType.CAUTIVERIO_SEG,
            section = SectionKey.SEGURIDAD,
            title = "Seguimiento de individuo y entrenamiento",
            shortTitle = "Entrenamiento",
            hint = "Registra sesiones, respuestas conductuales y observaciones de bienestar.",
            fields = listOf(
                FieldSchema("codigo", "Código de cámara", FieldKind.TEXT, true, "Ej. CTC-01"),
                FieldSchema("individuo", "Código de individuo", FieldKind.TEXT, true, "Ej. IND-01"),
                FieldSchema("especie", "Especie", FieldKind.TEXT, true, "Nombre común"),
                FieldSchema("fecha", "Fecha de sesión", FieldKind.DATE, true),
                FieldSchema("hora", "Hora", FieldKind.TIME, false),
                FieldSchema("entrenamiento", "Ejercicio / conducta objetivo", FieldKind.TEXT, true, "Ej. entrar voluntariamente al transportín"),
                FieldSchema(
                    "etapa",
                    "Etapa de entrenamiento",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Familiarización", "Adquisición", "Práctica", "Generalización", "Mantenimiento", "Evaluación")
                ),
                FieldSchema(
                    "respuesta",
                    "Respuesta del individuo",
                    FieldKind.SELECT,
                    false,
                    options = listOf("No respondió", "Observó / aproximación", "Respuesta parcial", "Respuesta completa", "Respuesta espontánea", "No evaluable")
                ),
                FieldSchema(
                    "comportamiento",
                    "Conducta observada",
                    FieldKind.SELECT,
                    false,
                    options = listOf("Tranquilo", "Exploración", "Alimentación", "Evitación", "Vocalización", "Agitación", "Agresión", "Descanso", "Otro")
                ),
                FieldSchema("duracion", "Duración de sesión (minutos)", FieldKind.NUMBER, false, "Ej. 15"),
                FieldSchema("refuerzo", "Refuerzo utilizado", FieldKind.TEXT, false, "Ej. alimento, señal, ninguno"),
                FieldSchema("bienestar", "Indicadores de bienestar / estrés", FieldKind.TEXTAREA, false, "Describe señales observadas sin interpretar de más"),
                FieldSchema("foto", "Adjuntar imágenes o videos", FieldKind.MEDIA, false),
                FieldSchema("notas", "Observaciones", FieldKind.TEXTAREA, false, "Notas adicionales de la sesión")
            )
        ),
        ModuleType.MUESTRA to ModuleDef(
            type = ModuleType.MUESTRA,
            section = SectionKey.MUESTRAS,
            title = "Registro de muestra o evidencia",
            shortTitle = "Muestra / evidencia",
            hint = "Registra muestras biológicas y señales relacionadas con el animal liberado.",
            fields = listOf(
                FieldSchema(
                    "tipoMuestra",
                    "Tipo de muestra",
                    FieldKind.SELECT,
                    true,
                    options = listOf("Heces", "Planta / alimento", "Madriguera", "Huella / rastro", "Pelo / pluma", "Otro")
                ),
                FieldSchema("codigo", "Código de muestra", FieldKind.TEXT, true, "Ej. MUE-001"),
                FieldSchema("fecha", "Fecha de hallazgo", FieldKind.DATE, true),
                FieldSchema("hora", "Hora", FieldKind.TIME, false),
                FieldSchema("especie", "Animal relacionado", FieldKind.TEXT, false, "Nombre común o identificación"),
                FieldSchema("individuo", "Código de individuo (si se conoce)", FieldKind.TEXT, false, "Ej. IND-01"),
                FieldSchema("descripcion", "Descripción de la muestra o evidencia", FieldKind.TEXTAREA, true, "Color, tamaño, estado, cantidad u otras características"),
                FieldSchema("lat", "Latitud del hallazgo", FieldKind.COORD, false),
                FieldSchema("lon", "Longitud del hallazgo", FieldKind.COORD, false),
                FieldSchema("ubicacion", "Lugar / referencia del hallazgo", FieldKind.TEXT, false, "Ej. margen de quebrada, parcela, sector"),
                FieldSchema("responsable", "Responsable de recolección", FieldKind.TEXT, false, "Nombre del recolector"),
                FieldSchema("foto", "Adjuntar imágenes o videos como evidencia", FieldKind.MEDIA, false),
                FieldSchema("notas", "Observaciones adicionales", FieldKind.TEXTAREA, false, "Condiciones de preservación o notas")
            )
        )
    )

    val MODULE_ORDER: List<ModuleType> = listOf(
        ModuleType.INSTALACION,
        ModuleType.REVISION,
        ModuleType.FAUNA,
        ModuleType.CAUTIVERIO_CAM,
        ModuleType.CAUTIVERIO_SEG,
        ModuleType.MUESTRA
    )

    val MODULE_SLUGS: Map<ModuleType, String> = mapOf(
        ModuleType.INSTALACION to "instalacion_camaras_trampa",
        ModuleType.REVISION to "revision_camaras_trampa",
        ModuleType.FAUNA to "registros_camaras_trampa",
        ModuleType.CAUTIVERIO_CAM to "camara_cautiverio",
        ModuleType.CAUTIVERIO_SEG to "seguimiento_entrenamiento",
        ModuleType.MUESTRA to "muestras_evidencias"
    )

    fun formatCoordinate(value: String?, axis: String): CoordinateFormatResult? {
        if (value.isNullOrBlank()) return null
        val n = value.trim().toDoubleOrNull() ?: return null
        if (!n.isFinite()) return null
        val hemi = if (axis == "lat") {
            if (n < 0) "S" else "N"
        } else {
            if (n < 0) "W" else "E"
        }
        val absVal = abs(n)
        val decimal = String.format(Locale.US, "%.5f° %s", absVal, hemi)

        var tenths = (absVal * 3600.0 * 10.0).roundToLong()
        val degrees = tenths / 36000L
        tenths -= degrees * 36000L
        val minutes = tenths / 600L
        tenths -= minutes * 600L
        val seconds = String.format(Locale.US, "%.1f", tenths / 10.0).padStart(4, '0')
        val minPadded = minutes.toString().padStart(2, '0')
        val dms = "${degrees}°${minPadded}'${seconds}″ $hemi"

        return CoordinateFormatResult(
            decimal = decimal,
            dms = dms,
            combined = "$decimal ($dms)"
        )
    }
}
