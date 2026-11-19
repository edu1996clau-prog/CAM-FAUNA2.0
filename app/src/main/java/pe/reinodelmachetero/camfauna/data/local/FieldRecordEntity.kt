package pe.reinodelmachetero.camfauna.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "field_records")
data class FieldRecordEntity(
    @PrimaryKey val id: String,
    val tipo: String,
    val creado: String,
    val actualizado: String? = null,
    val fieldsJson: String,
    val attachmentsJson: String,
    val syncStatus: String = "synced"
)
