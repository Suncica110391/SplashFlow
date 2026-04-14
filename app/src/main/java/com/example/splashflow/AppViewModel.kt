package com.example.splashflow

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class AppViewModel : ViewModel() {

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash

    fun finishSplash() {
        _showSplash.value = false
    }
    var soundEvent by mutableStateOf<String?>(null)
        private set

    fun playCorrectSound() {
        soundEvent = "correct"
    }

    fun playWrongSound() {
        soundEvent = "wrong"
    }

    fun soundPlayed() {
        soundEvent = null
    }
}