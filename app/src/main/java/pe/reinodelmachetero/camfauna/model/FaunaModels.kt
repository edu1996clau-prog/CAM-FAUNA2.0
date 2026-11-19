package pe.reinodelmachetero.camfauna.model

import kotlinx.serialization.Serializable

@Serializable
enum class ModuleType(val key: String) {
    INSTALACION("instalacion"),
    REVISION("revision"),
    FAUNA("fauna"),
    CAUTIVERIO_CAM("cautiverioCam"),
    CAUTIVERIO_SEG("cautiverioSeg"),
    MUESTRA("muestra");

    companion object {
        fun fromKey(key: String): ModuleType =
            entries.firstOrNull { it.key == key } ?: INSTALACION
    }
}

@Serializable
enum class SectionKey(val key: String) {
    UBICACION("ubicacion"),
    REGISTROS("registros"),
    SEGURIDAD("seguridad"),
    MUESTRAS("muestras");

    companion object {
        fun fromKey(key: String): SectionKey =
            entries.firstOrNull { it.key == key } ?: UBICACION
    }
}

enum class FieldKind {
    TEXT,
    DATE,
    TIME,
    NUMBER,
    SELECT,
    TEXTAREA,
    COORD,
    IMAGE,
    MEDIA
}

data class FieldSchema(
    val id: String,
    val label: String,
    val type: FieldKind,
    val required: Boolean,
    val placeholder: String? = null,
    val options: List<String> = emptyList()
)

data class ModuleDef(
    val type: ModuleType,
    val section: SectionKey,
    val title: String,
    val shortTitle: String,
    val hint: String,
    val fields: List<FieldSchema>
)

data class SectionDef(
    val key: SectionKey,
    val number: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val hint: String,
    val items: List<ModuleType>
)

@Serializable
data class MediaAttachment(
    val id: String,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long? = null,
    val localUri: String = ""
)

data class FieldRecord(
    val id: String,
    val tipo: ModuleType,
    val creado: String,
    val actualizado: String? = null,
    val fields: Map<String, String> = emptyMap(),
    val attachments: List<MediaAttachment> = emptyList(),
    val syncStatus: String = "synced"
) {
    val codigo: String get() = fields["codigo"].orEmpty()
    val fecha: String get() = fields["fecha"].orEmpty()
    val hora: String get() = fields["hora"].orEmpty()
    val especie: String get() = fields["especie"].orEmpty()
    val individuo: String get() = fields["individuo"].orEmpty()
    val lat: String get() = fields["lat"].orEmpty()
    val lon: String get() = fields["lon"].orEmpty()
    val notas: String get() = fields["notas"].orEmpty()
    val edad: String get() = fields["edad"].orEmpty()
}

data class CoordinateFormatResult(
    val decimal: String,
    val dms: String,
    val combined: String
)

enum class PermissionState {
    GRANTED,
    DENIED,
    PROMPT
}
