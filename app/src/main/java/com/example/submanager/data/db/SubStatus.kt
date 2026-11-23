package com.example.submanager.data.db

enum class SubStatus(val value: String) {
    ACTIVE("active"),
    CANCELED("canceled"),
    ENDED("ended");

    companion object {
        fun fromValue(value: String): SubStatus {
            return entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: ACTIVE
        }
    }
}
