package com.bharatseva.hub.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "catalog_items")
data class CatalogEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val category: String,
    val state: String,
    val officialOwner: String,
    val packageId: String?,
    val url: String,
    val languages: String,
    val helpEnglish: String,
    val helpHindi: String,
    val status: String,
    val replacedBy: String?,
    val lastVerified: String,
    val sourceUrl: String
) {
    fun help(isHindi: Boolean): String = if (isHindi && helpHindi.isNotBlank()) helpHindi else helpEnglish
}

@Entity(tableName = "interactions")
data class InteractionEntity(
    @PrimaryKey val id: String,
    val favorite: Boolean = false,
    val openedAt: Long = 0L
)

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_items WHERE status = 'live' ORDER BY name COLLATE NOCASE")
    fun observeActive(): Flow<List<CatalogEntity>>

    @Query("SELECT * FROM catalog_items ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<CatalogEntity>>

    @Query("SELECT COUNT(*) FROM catalog_items")
    suspend fun countItems(): Int

    @Query("SELECT * FROM catalog_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CatalogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<CatalogEntity>)

    @Query("DELETE FROM catalog_items")
    suspend fun clearItems()

    @Query("SELECT * FROM interactions")
    fun observeInteractions(): Flow<List<InteractionEntity>>

    @Query("SELECT * FROM interactions WHERE id = :id LIMIT 1")
    suspend fun getInteraction(id: String): InteractionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveInteraction(interaction: InteractionEntity)
}

@Database(entities = [CatalogEntity::class, InteractionEntity::class], version = 1, exportSchema = false)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun dao(): CatalogDao
}
