package com.example.footballmatchresultsgenerator.data.util

import androidx.room.TypeConverter
import com.example.footballmatchresultsgenerator.data.model.CompetitionType
import com.example.footballmatchresultsgenerator.data.model.MatchFormat

class Converters {
    @TypeConverter
    fun fromCompetitionType(value: CompetitionType): String {
        return value.name
    }

    @TypeConverter
    fun toCompetitionType(value: String): CompetitionType {
        return CompetitionType.valueOf(value)
    }
    
    @TypeConverter
    fun fromMatchFormat(value: MatchFormat): String {
        return value.name
    }

    @TypeConverter
    fun toMatchFormat(value: String): MatchFormat {
        return MatchFormat.valueOf(value)
    }
}
