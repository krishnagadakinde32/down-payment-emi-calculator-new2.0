package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedCalculationDao {
  @Query("SELECT * FROM saved_calculations ORDER BY createdAtMillis DESC")
  fun observeAll(): Flow<List<SavedCalculationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: SavedCalculationEntity): Long

  @Query("DELETE FROM saved_calculations WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM saved_calculations")
  suspend fun deleteAll()
}
