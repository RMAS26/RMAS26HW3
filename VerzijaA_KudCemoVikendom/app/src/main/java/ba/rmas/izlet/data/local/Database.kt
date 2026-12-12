package ba.rmas.izlet.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import ba.rmas.izlet.model.ForecastDay
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "forecast", primaryKeys = ["placeId", "date"])
data class ForecastEntity(
    val placeId: Long,
    val date: String,
    val weatherCode: Int,
    val tempMax: Double,
    val tempMin: Double,
    val precipitation: Double,
    val windMax: Double,
    val fetchedAt: Long,
) {
    fun toModel() = ForecastDay(placeId, date, weatherCode, tempMax, tempMin, precipitation, windMax, fetchedAt)
}

@Dao
interface ForecastDao {
    @Query("SELECT * FROM forecast ORDER BY placeId, date")
    fun observeAll(): Flow<List<ForecastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ForecastEntity>)

    @Query("DELETE FROM forecast WHERE placeId = :placeId")
    suspend fun deleteForPlace(placeId: Long)
}

@Database(entities = [ForecastEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun forecastDao(): ForecastDao
}
