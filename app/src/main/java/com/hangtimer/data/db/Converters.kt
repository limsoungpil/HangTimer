package com.hangtimer.data.db

import androidx.room.TypeConverter
import com.hangtimer.data.model.GripType

class Converters {
    @TypeConverter
    fun fromGripType(gripType: GripType): String {
        return gripType.name
    }

    @TypeConverter
    fun toGripType(value: String): GripType {
        return GripType.valueOf(value)
    }
}
