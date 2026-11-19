package pe.reinodelmachetero.camfauna.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FieldRecordEntity::class], version = 1, exportSchema = false)
abstract class CamFaunaDatabase : RoomDatabase() {
    abstract fun fieldRecordDao(): FieldRecordDao

    companion object {
        @Volatile
        private var INSTANCE: CamFaunaDatabase? = null

        fun getInstance(context: Context): CamFaunaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CamFaunaDatabase::class.java,
                    "camfauna_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
