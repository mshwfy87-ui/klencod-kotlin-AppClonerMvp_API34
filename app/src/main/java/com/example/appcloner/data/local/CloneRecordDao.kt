package com.example.appcloner.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.appcloner.data.local.entity.CloneLogEntity
import com.example.appcloner.data.local.entity.CloneRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CloneRecordDao {
    @Query("SELECT * FROM clone_records ORDER BY createdAtMillis DESC")
    fun observeAllRecords(): Flow<List<CloneRecordEntity>>

    @Insert
    suspend fun insertRecord(record: CloneRecordEntity): Long

    @Query("UPDATE clone_records SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Insert
    suspend fun insertLog(log: CloneLogEntity)

    @Query("SELECT * FROM clone_logs WHERE recordId = :recordId ORDER BY timestampMillis ASC")
    fun observeLogsForRecord(recordId: Long): Flow<List<CloneLogEntity>>
}
