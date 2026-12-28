package com.example.todoapp.converters

import androidx.room3.ColumnTypeConverter
import java.util.Date

object Converters {

    @ColumnTypeConverter
    fun fromDate(date: Date?): Long? {
        return date?.time
    }

    @ColumnTypeConverter
    fun toDate(timestamp: Long?): Date? {
        return timestamp?.let { Date(it) }
    }
}