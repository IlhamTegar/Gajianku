package com.zeichi01.gajianku.ui.theme

enum class AppThemeMode(val displayName: String) {
    DEVICE("Perangkat"),
    LIGHT("Light"),
    DARK("Dark"),
    P3R("Persona 3 Reload"),
    PIKACHU("Pikachu");

    companion object {
        fun fromStorage(value: String?): AppThemeMode =
            entries.firstOrNull { it.name == value } ?: DEVICE
    }
}
