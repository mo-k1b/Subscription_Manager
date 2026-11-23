package com.example.submanager.data.db

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromGender(gender: Gender?): String? = gender?.value

    @TypeConverter
    fun toGender(value: String?): Gender? = value?.let { Gender.fromValue(it) }

    @TypeConverter
    fun fromDurationUnit(unit: DurationUnit?): String? = unit?.value

    @TypeConverter
    fun toDurationUnit(value: String?): DurationUnit? = value?.let { DurationUnit.fromValue(it) }

    @TypeConverter
    fun fromSubStatus(status: SubStatus?): String? = status?.value

    @TypeConverter
    fun toSubStatus(value: String?): SubStatus? = value?.let { SubStatus.fromValue(it) }
}
