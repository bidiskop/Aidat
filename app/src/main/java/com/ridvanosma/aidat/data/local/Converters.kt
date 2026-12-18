package com.ridvanosma.aidat.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun fromCollectionType(value: CollectionType): String = value.name
    @TypeConverter fun toCollectionType(value: String): CollectionType = CollectionType.valueOf(value)
}
