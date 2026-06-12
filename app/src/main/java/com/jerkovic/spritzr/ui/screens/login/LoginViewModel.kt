package com.jerkovic.spritzr.ui.screens

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

class LoginViewModel : ViewModel() {

    // Get the Firebase Auth instance
    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun loginUser(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(error = "Please enter both email and password.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        // Actually call Firebase!
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = task.exception?.localizedMessage ?: "Login failed."
                        )
                    }
                }
            }
    }

    // A quick register function we can hook up to the text at the bottom!
    fun registerUser(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(error = "Please enter an email and password to register.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = task.exception?.localizedMessage ?: "Registration failed."
                        )
                    }
                }
            }
    }

    fun resetState() {
        _uiState.update { it.copy(isSuccess = false, error = null) }
    }
}