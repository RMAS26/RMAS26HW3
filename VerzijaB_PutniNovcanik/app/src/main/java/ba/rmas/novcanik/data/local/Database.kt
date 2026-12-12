package ba.rmas.novcanik.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/** Jedan red kursne liste: 1 EUR = [perEur] jedinica valute [currency]. */
@Entity(tableName = "rates")
data class RateEntity(
    @PrimaryKey val currency: String,
    val perEur: Double,
    val date: String,
    val fetchedAt: Long,
)

@Dao
interface RatesDao {
    @Query("SELECT * FROM rates ORDER BY currency")
    fun observeAll(): Flow<List<RateEntity>>

    @Query("SELECT COUNT(*) FROM rates")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rates: List<RateEntity>)
}

@Database(entities = [RateEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ratesDao(): RatesDao
}
