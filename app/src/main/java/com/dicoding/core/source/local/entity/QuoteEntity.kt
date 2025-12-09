package com.dicoding.core.source.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_quotes")
data class QuoteEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,

    @ColumnInfo(name = "body")
    val body: String,

    @ColumnInfo(name = "author")
    val author: String,

    @ColumnInfo(name = "timestamp_saved")
    val timestampSaved: Long = System.currentTimeMillis(),
)