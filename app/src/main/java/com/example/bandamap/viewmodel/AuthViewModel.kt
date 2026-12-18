package com.example.bandamap.viewmodel

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Maneja todo lo relacionado con Firebase Authentication:
// registro, inicio de sesión, sesión activa y cierre de sesión.
class AuthViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // ---- Sesión ----

    fun haySesionActiva(): Boolean = auth.currentUser != null

    fun correoUsuario(): String = auth.currentUser?.email ?: ""

    fun cerrarSesion() {
        auth.signOut()
        _uiState.value = AuthUiState()
    }

    // ---- Campos del formulario ----

    fun onEmailChange(valor: String) = _uiState.update { it.copy(email = valor, error = null) }
    fun onPasswordChange(valor: String) = _uiState.update { it.copy(password = valor, error = null) }
    fun onConfirmarChange(valor: String) = _uiState.update { it.copy(confirmarPassword = valor, error = null) }

    fun limpiarFormulario() {
        _uiState.value = AuthUiState(email = _uiState.value.email)
    }

    // ---- Acciones ----

    fun iniciarSesion() {
        _uiState.update { it.copy(intentoEnviar = true) }
        val estado = _uiState.value
        if (estado.emailError != null || estado.passwordError != null) return

        _uiState.update { it.copy(cargando = true, error = null) }
        auth.signInWithEmailAndPassword(estado.email.trim(), estado.password)
            .addOnSuccessListener {
                _uiState.update { it.copy(cargando = false, autenticado = true) }
            }
            .addOnFailureListener { e ->
                _uiState.update { it.copy(cargando = false, error = traducirError(e)) }
            }
    }

    fun registrar() {
        _uiState.update { it.copy(intentoEnviar = true) }
        val estado = _uiState.value
        if (estado.emailError != null || estado.passwordError != null || estado.confirmarError != null) return

        _uiState.update { it.copy(cargando = true, error = null) }
        auth.createUserWithEmailAndPassword(estado.email.trim(), estado.password)
            .addOnSuccessListener {
                _uiState.update { it.copy(cargando = false, autenticado = true) }
            }
            .addOnFailureListener { e ->
                _uiState.update { it.copy(cargando = false, error = traducirError(e)) }
            }
    }

    // Inicio de sesión con Google usando Credential Manager API (OAuth / Gmail)
    fun iniciarSesionConGoogle(context: Context) {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                // Nota: Asegúrate de configurar tu Web Client ID de Firebase Console en producción
                val serverClientId = "1035640129839-placeholder.apps.googleusercontent.com"

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(serverClientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(context)
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential is androidx.credentials.CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

                    auth.signInWithCredential(firebaseCredential)
                        .addOnSuccessListener {
                            _uiState.update { it.copy(cargando = false, autenticado = true) }
                        }
                        .addOnFailureListener { e ->
                            _uiState.update { it.copy(cargando = false, error = traducirError(e)) }
                        }
                } else {
                    _uiState.update { it.copy(cargando = false, error = "No se pudo obtener credenciales de Google") }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "Google Sign-In: ${e.localizedMessage ?: "Configura tu Web Client ID en Firebase"}"
                    )
                }
            }
        }
    }

    private fun traducirError(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil (mínimo 6 caracteres)"
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese correo"
        is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo"
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
        is FirebaseNetworkException -> "Sin conexión a internet"
        else -> "Ocurrió un error: ${e.localizedMessage ?: "inténtalo de nuevo"}"
    }
}
