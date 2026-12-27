package com.example.bibleanywhere.ui

sealed interface Screen {
    data object Menu : Screen
    data class Content(val section: ReadingSection) : Screen
}
