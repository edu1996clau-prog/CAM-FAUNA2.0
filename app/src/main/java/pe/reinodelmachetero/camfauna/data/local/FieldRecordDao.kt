package pe.reinodelmachetero.camfauna.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FieldRecordDao {
    @Query("SELECT * FROM field_records ORDER BY creado DESC")
    fun observeAll(): Flow<List<FieldRecordEntity>>

    @Query("SELECT * FROM field_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): FieldRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: FieldRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<FieldRecordEntity>)

    @Query("DELETE FROM field_records WHERE id = :id")
    suspend fun deleteById(id: String)
}
