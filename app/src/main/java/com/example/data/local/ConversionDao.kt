package com.example.data.local

import androidx.room.*
import com.example.model.ConversionRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversionDao {
    @Query("SELECT * FROM conversion_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<ConversionRecord>>

    @Query("SELECT * FROM conversion_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavorites(): Flow<List<ConversionRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ConversionRecord): Long

    @Update
    suspend fun updateRecord(record: ConversionRecord)

    @Delete
    suspend fun deleteRecord(record: ConversionRecord)

    @Query("DELETE FROM conversion_history WHERE isFavorite = 0")
    suspend fun clearHistoryExceptFavorites()

    @Query("DELETE FROM conversion_history")
    suspend fun clearAllHistory()

    @Query("UPDATE conversion_history SET isFavorite = :isFav WHERE id = :id")
    suspend fun toggleFavorite(id: Long, isFav: Boolean)
}
