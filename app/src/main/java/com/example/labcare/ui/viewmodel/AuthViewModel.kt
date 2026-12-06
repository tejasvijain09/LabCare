package com.example.labcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.labcare.data.repository.AuthRepository
import com.example.labcare.model.SessionUser
import com.example.labcare.model.UserRole
import com.example.labcare.utils.AppBranding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val emailInput: String = "",
    val passwordInput: String = "",
    val nameInput: String = "",
    val phoneInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedInUser: SessionUser? = null
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser = authRepository.currentUser

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(emailInput = email, errorMessage = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(passwordInput = password, errorMessage = null) }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(nameInput = name, errorMessage = null) }
    }

    fun onPhoneChanged(phone: String) {
        _uiState.update { it.copy(phoneInput = phone, errorMessage = null) }
    }

    fun fillDemoPatientCredentials() {
        _uiState.update {
            it.copy(
                emailInput = AppBranding.DEMO_PATIENT_EMAIL,
                passwordInput = AppBranding.DEMO_PATIENT_PASSWORD,
                errorMessage = null
            )
        }
    }

    fun fillDemoStaffCredentials() {
        _uiState.update {
            it.copy(
                emailInput = AppBranding.DEMO_STAFF_EMAIL,
                passwordInput = AppBranding.DEMO_STAFF_PASSWORD,
                errorMessage = null
            )
        }
    }

    fun login(onSuccess: (UserRole) -> Unit) {
        val email = _uiState.value.emailInput
        val pass = _uiState.value.passwordInput

        if (email.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter both email and password.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.login(email, pass)
            result.onSuccess { session ->
                _uiState.update { it.copy(isLoading = false, loggedInUser = session) }
                onSuccess(session.role)
            }.onFailure { ex ->
                _uiState.update { it.copy(isLoading = false, errorMessage = ex.message ?: "Authentication failed.") }
            }
        }
    }

    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.nameInput.isBlank() || state.emailInput.isBlank() || state.phoneInput.isBlank() || state.passwordInput.isBlank()) {
            _uiState.update { it.copy(errorMessage = "All registration fields are required.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.registerPatient(
                fullName = state.nameInput,
                email = state.emailInput,
                phone = state.phoneInput,
                password = state.passwordInput
            )
            result.onSuccess { session ->
                _uiState.update { it.copy(isLoading = false, loggedInUser = session) }
                onSuccess()
            }.onFailure { ex ->
                _uiState.update { it.copy(isLoading = false, errorMessage = ex.message ?: "Registration failed.") }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        authRepository.logout()
        _uiState.value = AuthUiState()
        onLoggedOut()
    }
}

class AuthViewModelFactory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
