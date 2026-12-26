package com.joel.resolutions.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ResolutionDao {
    @Query("SELECT * FROM resolutions ORDER BY targetDate ASC") fun observeResolutions(): Flow<List<Resolution>>
    @Query("SELECT * FROM check_ins ORDER BY day DESC") fun observeCheckIns(): Flow<List<CheckIn>>
    @Query("SELECT * FROM resolutions ORDER BY id ASC") suspend fun getAllResolutions(): List<Resolution>
    @Query("SELECT * FROM check_ins ORDER BY day ASC") suspend fun getAllCheckIns(): List<CheckIn>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertResolutions(resolutions: List<Resolution>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertCheckIns(checkIns: List<CheckIn>)
    @Query("DELETE FROM resolutions") suspend fun clearResolutions()
    @Query("DELETE FROM check_ins") suspend fun clearCheckIns()
    @Transaction
    suspend fun restoreBackup(resolutions: List<Resolution>, checkIns: List<CheckIn>) {
        clearCheckIns()
        clearResolutions()
        if (resolutions.isNotEmpty()) insertResolutions(resolutions)
        if (checkIns.isNotEmpty()) insertCheckIns(checkIns)
    }
    @Insert suspend fun addResolution(resolution: Resolution): Long
    @Update suspend fun updateResolution(resolution: Resolution)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveCheckIn(checkIn: CheckIn)
    @Query("DELETE FROM check_ins WHERE resolutionId = :id") suspend fun deleteCheckIns(id: Long)
    @Query("DELETE FROM resolutions WHERE id = :id") suspend fun deleteResolutionRow(id: Long)
    @Transaction
    suspend fun deleteResolution(id: Long) {
        deleteCheckIns(id)
        deleteResolutionRow(id)
    }
}
