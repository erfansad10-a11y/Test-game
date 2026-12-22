package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.game.data.GameDatabase
import com.example.game.data.GameRepository
import com.example.game.data.SaveSerializer
import com.example.game.model.GameCatalog
import com.example.game.model.UpgradeCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SaveAndUiRobolectricTest {

    @Test
    fun saveSerializerRoundTripAndValidationWork() {
        val original = GameCatalog.createInitialSaveState().copy(
            gold = 9876L,
            gems = 123,
            knowledge = 45,
            relics = 7,
            currentWave = 14,
            highestWave = 16,
            ownedHeroIds = setOf("rostam", "arash", "jamshid"),
            heroLevels = mapOf("rostam" to 5, "arash" to 4, "jamshid" to 3),
            formationHeroIds = listOf("rostam", "arash", "jamshid"),
            upgradeLevels = UpgradeCategory.entries.associateWith { 3 },
            isPersianRtl = false,
            soundEnabled = false
        )

        val json = SaveSerializer.encode(original)
        val decoded = SaveSerializer.decode(json)

        assertEquals(9876L, decoded.gold)
        assertEquals(123, decoded.gems)
        assertEquals(14, decoded.currentWave)
        assertEquals(16, decoded.highestWave)
        assertEquals(3, decoded.upgradeLevels[UpgradeCategory.ARCHER_DAMAGE])
        assertEquals(5, decoded.heroLevels["rostam"])
        assertEquals(false, decoded.isPersianRtl)
        assertEquals(false, decoded.soundEnabled)

        // Corrupted JSON falls back safely
        val fallback = SaveSerializer.decode("{invalid-json")
        assertEquals(1, fallback.currentWave)
        assertTrue(fallback.ownedHeroIds.isNotEmpty())
    }

    @Test
    fun roomRepositoryPersistsAndLoadsGameState() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, GameDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = GameRepository(db.saveSlotDao())
            val state = GameCatalog.createInitialSaveState().copy(
                gold = 5555L,
                currentWave = 8,
                highestWave = 9,
                conqueredTerritoryIds = setOf("persepolis", "susa")
            )
            repo.persistSave(state)
            val loaded = repo.loadSave()
            assertNotNull(loaded)
            assertEquals(5555L, loaded!!.gold)
            assertEquals(8, loaded.currentWave)
            assertTrue("persepolis" in loaded.conqueredTerritoryIds)
        } finally {
            db.close()
        }
    }

    @Test
    fun appNameMatchesShahanshah() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Shahanshah", context.getString(R.string.app_name))
    }
}
