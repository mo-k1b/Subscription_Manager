package com.example.submanager.data.db

enum class DurationUnit(val value: String) {
    DAYS("days"),
    MONTHS("months"),
    YEARS("years");

    companion object {
        fun fromValue(value: String): DurationUnit {
            return entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: MONTHS
        }
    }
}
