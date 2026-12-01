package com.lizina.vkapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lizina.vkapp.data.local.dao.AppDetailsDao
import com.lizina.vkapp.data.local.entity.AppDetailsEntity

@Database(entities = [AppDetailsEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}