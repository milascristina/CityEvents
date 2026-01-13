package com.example.cityevents.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityevents.data.EventRepository
import com.example.cityevents.model.UserCredentials
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val loginError: String? = null,
    val isLoginSuccessful: Boolean = false
)

class LoginViewModel(private val repository: EventRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun updateUsername(username: String) {
        _uiState.update { it.copy(username = username, loginError = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, loginError = null) }
    }

    // În LoginViewModel.kt, în funcția login()
    fun login() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val success = repository.login(UserCredentials(uiState.value.username, uiState.value.password))
                if (success) {
                    _uiState.update { it.copy(isLoginSuccessful = true, isLoading = false) }
                } else {
                    // LOG pentru eșec (date greșite sau 401)
                    android.util.Log.e("LOGIN_DEBUG", "Serverul a refuzat cererea (401)")
                    _uiState.update { it.copy(loginError = "Date incorecte", isLoading = false) }
                }
            } catch (e: Exception) {
                // LOG pentru eroare de rețea (nu vede serverul)
                android.util.Log.e("LOGIN_DEBUG", "Eroare conexiune: ${e.message}")
                _uiState.update { it.copy(loginError = "Nu pot contacta serverul", isLoading = false) }
            }
        }
    }
}