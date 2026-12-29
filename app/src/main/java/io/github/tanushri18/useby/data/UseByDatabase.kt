package io.github.tanushri18.useby.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update
import androidx.room.Upsert
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryDao {
    @Query("SELECT * FROM pantry_items WHERE status = 'ACTIVE' ORDER BY useBy, name")
    fun observeActive(): Flow<List<PantryItem>>

    @Query("SELECT * FROM pantry_items WHERE status != 'ACTIVE' ORDER BY finishedOn DESC, id DESC")
    fun observeFinished(): Flow<List<PantryItem>>

    @Query("SELECT * FROM pantry_items WHERE id = :id")
    fun observe(id: Long): Flow<PantryItem?>

    @Insert
    suspend fun insert(item: PantryItem)

    @Update
    suspend fun update(item: PantryItem)

    @Query("UPDATE pantry_items SET status = :status, finishedOn = :finishedOn WHERE id = :id")
    suspend fun setStatus(id: Long, status: ItemStatus, finishedOn: LocalDate?)

    @Query("DELETE FROM pantry_items WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE barcode = :barcode")
    suspend fun get(barcode: String): Product?

    @Upsert
    suspend fun save(product: Product)
}

class Converters {
    @TypeConverter
    fun toDate(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun fromDate(date: LocalDate?): Long? = date?.toEpochDay()
}

@Database(entities = [PantryItem::class, Product::class], version = 1)
@TypeConverters(Converters::class)
abstract class UseByDatabase : RoomDatabase() {
    abstract fun pantryDao(): PantryDao
    abstract fun productDao(): ProductDao
}
