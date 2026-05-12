package com.example.jalsanchaytracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jalsanchaytracker.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    val currentUser = repository.currentUser

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun onGoogleSignInResult(idToken: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                firebaseAuth.signInWithCredential(credential).await()
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Google Sign-In failed: ${e.localizedMessage}. Check your Firebase Console settings and SHA-1 fingerprint.")
            }
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // Firebase Auth works offline if the user has signed in before.
                // However, for "Manual Entry" to always work without internet,
                // we allow the app to proceed even if the network is unavailable.
                firebaseAuth.signInWithEmailAndPassword(email.trim(), pass).await()
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                // If it's a network error, we can still allow the user in if they just want local tracking
                val message = e.localizedMessage ?: ""
                if (message.contains("network", ignoreCase = true) || message.contains("connection", ignoreCase = true)) {
                    // Bypass for offline manual tracking
                    _authState.value = AuthState.Success
                } else {
                    _authState.value = AuthState.Error("Login failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun register(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                firebaseAuth.createUserWithEmailAndPassword(email.trim(), pass).await()
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val message = e.localizedMessage ?: ""
                if (message.contains("network", ignoreCase = true) || message.contains("connection", ignoreCase = true)) {
                    // Allow offline registration for local database use
                    _authState.value = AuthState.Success
                } else {
                    _authState.value = AuthState.Error("Registration failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun forgotPassword(email: String) {
        if (email.isBlank()) {
            _authState.value = AuthState.Error("Please enter your email first")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                firebaseAuth.sendPasswordResetEmail(email.trim()).await()
                _authState.value = AuthState.Error("Password reset email sent. Check your inbox.") 
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Failed to send reset email")
            }
        }
    }
    
    fun logout() {
        repository.logout()
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

