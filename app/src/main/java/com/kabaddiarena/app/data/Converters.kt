package com.kabaddiarena.app.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun toActionType(value: String): ActionType = ActionType.valueOf(value)

    @TypeConverter
    fun fromActionType(value: ActionType): String = value.name
}
