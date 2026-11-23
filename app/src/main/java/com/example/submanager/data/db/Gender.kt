package com.example.submanager.data.db

enum class Gender(val value: String) {
    MALE("male"),
    FEMALE("female");

    companion object {
        fun fromValue(value: String): Gender {
            return entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: MALE
        }
    }
}
