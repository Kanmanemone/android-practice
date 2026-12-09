package com.example.lintbasics

sealed interface DemoUiState {
    data object Loading : DemoUiState
    data class Ready(val message: String) : DemoUiState
}
