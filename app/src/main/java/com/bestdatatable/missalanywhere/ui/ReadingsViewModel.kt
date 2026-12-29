package com.bestdatatable.missalanywhere.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestdatatable.missalanywhere.data.AppLanguage
import com.bestdatatable.missalanywhere.data.ReadingsRepository
import com.bestdatatable.missalanywhere.data.settings.AppPreferences
import com.bestdatatable.missalanywhere.data.settings.FontSizeLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReadingsViewModel(
    private val repository: ReadingsRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _fontSizeLevel = MutableStateFlow(preferences.loadFontSize())
    val fontSizeLevel: StateFlow<FontSizeLevel> = _fontSizeLevel.asStateFlow()

    fun setFontSizeLevel(level: FontSizeLevel) {
        _fontSizeLevel.value = level
        preferences.saveFontSize(level)
    }

    private val _selectedLanguage = MutableStateFlow(preferences.loadLanguage())
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _uiState = MutableStateFlow<ReadingsUiState>(ReadingsUiState.Loading)
    val uiState: StateFlow<ReadingsUiState> = _uiState.asStateFlow()

    private val _screen = MutableStateFlow<Screen>(Screen.Menu)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _selectedDate = MutableStateFlow(repository.today())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    /** True while the selected date is "today" -- so a day rollover should follow along. */
    private var followingToday = true
    private var loadedForDate: LocalDate? = null

    init {
        load(repository.today(), _selectedLanguage.value)
    }

    fun today(): LocalDate = repository.today()

    /** Call when the screen returns to the foreground; follows a new day if still on "today". */
    fun onResume() {
        if (!followingToday) return
        val today = repository.today()
        if (today != loadedForDate) {
            load(today, _selectedLanguage.value)
        }
    }

    fun selectDate(date: LocalDate) {
        followingToday = date == repository.today()
        load(date, _selectedLanguage.value)
    }

    fun selectLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
        preferences.saveLanguage(language)
        load(_selectedDate.value, language)
    }

    fun retry() = load(_selectedDate.value, _selectedLanguage.value)

    fun openReading(section: ReadingSection) {
        _screen.value = Screen.Content(section)
    }

    fun openSupport() {
        _screen.value = Screen.Support
    }

    fun backToMenu() {
        _screen.value = Screen.Menu
    }

    private fun load(date: LocalDate, language: AppLanguage) {
        _screen.value = Screen.Menu
        _selectedDate.value = date
        // Set before the coroutine suspends so a resume effect firing right after
        // the initial load (same composition pass) doesn't trigger a second fetch.
        loadedForDate = date
        _uiState.value = ReadingsUiState.Loading
        viewModelScope.launch {
            runCatching { repository.loadReadings(date, language.feedCode) }
                .onSuccess { _uiState.value = ReadingsUiState.Success(it) }
                .onFailure {
                    loadedForDate = null
                    _uiState.value = ReadingsUiState.Error
                }
        }
    }
}
