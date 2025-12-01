package dev.ameen4455.echojournal.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(audioUri: EntryEntity)

    @Delete
    suspend fun delete(audioUri: EntryEntity)

    @Query("SELECT * FROM entries")
    fun getAllEntries(): Flow<List<EntryEntity>>
}