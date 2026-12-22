package com.example.game.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.game.model.GameCatalog
import com.example.game.model.SaveState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey val slotId: String = "main",
    val payloadJson: String,
    val updatedAtMs: Long
)

@Dao
interface SaveSlotDao {
    @Query("SELECT * FROM save_slots WHERE slotId = 'main' LIMIT 1")
    fun observeMainSave(): Flow<SaveSlotEntity?>

    @Query("SELECT * FROM save_slots WHERE slotId = 'main' LIMIT 1")
    suspend fun loadMainSave(): SaveSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(entity: SaveSlotEntity)

    @Query("DELETE FROM save_slots")
    suspend fun clearAll()
}

@Database(entities = [SaveSlotEntity::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun saveSlotDao(): SaveSlotDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "shahanshah_save.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}

class GameRepository(private val dao: SaveSlotDao) {
    val saveFlow: Flow<SaveState> = dao.observeMainSave().map { entity ->
        SaveSerializer.decode(entity?.payloadJson)
    }

    suspend fun loadSave(): SaveState? {
        val entity = dao.loadMainSave() ?: return null
        return SaveSerializer.decode(entity.payloadJson)
    }

    suspend fun persistSave(save: SaveState) {
        val now = System.currentTimeMillis()
        val stamped = save.copy(lastSavedTimestampMs = now)
        dao.upsertSave(
            SaveSlotEntity(
                slotId = "main",
                payloadJson = SaveSerializer.encode(stamped),
                updatedAtMs = now
            )
        )
    }

    suspend fun resetSave(): SaveState {
        dao.clearAll()
        val fresh = GameCatalog.createInitialSaveState().copy(lastSavedTimestampMs = System.currentTimeMillis())
        persistSave(fresh)
        return fresh
    }
}
