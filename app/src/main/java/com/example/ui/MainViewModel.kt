package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.model.AppConfig
import com.example.model.UserPreferences
import com.example.network.SheetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class HomeState {
    object Loading : HomeState()
    object NeedsSetup : HomeState()
    data class Success(val config: AppConfig) : HomeState()
    data class Error(val message: String) : HomeState()
}

class MainViewModel(private val userPreferences: UserPreferences) : ViewModel() {

    private val _homeState = MutableStateFlow<HomeState>(HomeState.Loading)
    val homeState: StateFlow<HomeState> = _homeState.asStateFlow()
    
    private val _noticeDismissed = MutableStateFlow(false)
    val noticeDismissed: StateFlow<Boolean> = _noticeDismissed.asStateFlow()

    init {
        checkSetupAndLoad()
    }

    fun dismissNotice() {
        _noticeDismissed.value = true
    }

    private fun checkSetupAndLoad() {
        viewModelScope.launch {
            _homeState.value = HomeState.Loading
            val savedUrl = userPreferences.csvUrlFlow.first()
            if (savedUrl.isNullOrBlank()) {
                _homeState.value = HomeState.NeedsSetup
            } else {
                loadConfig(savedUrl)
            }
        }
    }

    fun saveSetupAndLoad(url: String) {
        viewModelScope.launch {
            _homeState.value = HomeState.Loading
            userPreferences.saveCsvUrl(url)
            loadConfig(url)
        }
    }

    fun retry() {
        checkSetupAndLoad()
    }

    private suspend fun loadConfig(url: String) {
        val result = SheetRepository.fetchConfig(url)
        result.onSuccess { config ->
            _homeState.value = HomeState.Success(config)
            com.example.ads.AdManager.adsEnabled = config.showAds
        }.onFailure {
            _homeState.value = HomeState.Error(it.message ?: "Unknown Error occurred loading config")
        }
    }
}

class MainViewModelFactory(private val userPreferences: UserPreferences) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(userPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
