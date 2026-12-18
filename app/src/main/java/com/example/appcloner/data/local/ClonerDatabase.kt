package com.example.appcloner.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.appcloner.data.local.entity.CloneLogEntity
import com.example.appcloner.data.local.entity.CloneRecordEntity

@Database(
    entities = [CloneRecordEntity::class, CloneLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ClonerDatabase : RoomDatabase() {
    abstract fun cloneRecordDao(): CloneRecordDao
}
