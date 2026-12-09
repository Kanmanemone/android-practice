package com.example.lintbasics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lintbasics.data.FakeMessageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: FakeMessageRepository = FakeMessageRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<DemoUiState>(DemoUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun loadMessage() {
        viewModelScope.launch {
            _uiState.value = DemoUiState.Ready(repository.loadMessage())
        }
    }
}
