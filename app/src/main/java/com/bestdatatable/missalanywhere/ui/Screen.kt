package com.bestdatatable.missalanywhere.ui

sealed interface Screen {
    data object Menu : Screen
    data class Content(val section: ReadingSection) : Screen
    data object Support : Screen
}
