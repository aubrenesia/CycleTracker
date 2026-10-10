package com.codepath.cycletracker

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleEntryDao {


    @Query("SELECT * FROM cycle_entries ORDER BY dateMillis DESC")
    fun getAll(): Flow<List<CycleEntry>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CycleEntry)

    @Delete
    suspend fun delete(entry: CycleEntry)
}
