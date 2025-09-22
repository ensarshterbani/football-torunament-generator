package com.example.footballmatchresultsgenerator.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.footballmatchresultsgenerator.data.dao.CompetitionDao
import com.example.footballmatchresultsgenerator.data.dao.MatchDao
import com.example.footballmatchresultsgenerator.data.dao.TeamDao
import com.example.footballmatchresultsgenerator.data.model.Competition
import com.example.footballmatchresultsgenerator.data.model.Match
import com.example.footballmatchresultsgenerator.data.model.Team
import com.example.footballmatchresultsgenerator.data.util.Converters

@Database(
    entities = [Competition::class, Team::class, Match::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun competitionDao(): CompetitionDao
    abstract fun teamDao(): TeamDao
    abstract fun matchDao(): MatchDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "football_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
