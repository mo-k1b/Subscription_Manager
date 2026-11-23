package com.example.submanager.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.submanager.data.db.UserDao
import com.example.submanager.data.entity.UserEntity
import com.example.submanager.data.security.PasswordUtils
import com.example.submanager.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.regex.Pattern

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val errorMessage: String? = null,
    val showSuccessBanner: Boolean = false,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false
)

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val birthdate: String = "", // ISO yyyy-MM-dd
    val gender: String = "", // "male" or "female"
    val showDatePicker: Boolean = false,
    val genderExpanded: Boolean = false,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val isRegisterSuccess: Boolean = false
)

class AuthViewModel(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val emailPattern = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")

    // Login logic
    fun onLoginEmailChanged(email: String) {
        _loginState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onLoginPasswordChanged(password: String) {
        _loginState.update { it.copy(password = password, errorMessage = null) }
    }

    fun toggleLoginPasswordVisibility() {
        _loginState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun setRegistrationSuccessBanner(show: Boolean) {
        _loginState.update { it.copy(showSuccessBanner = show) }
    }

    fun clearLoginError() {
        _loginState.update { it.copy(errorMessage = null) }
    }

    fun login(onSuccess: (Long) -> Unit) {
        val currentState = _loginState.value
        val emailClean = currentState.email.lowercase().trim()
        val passwordInput = currentState.password

        if (emailClean.isEmpty() || passwordInput.isEmpty()) {
            _loginState.update { it.copy(errorMessage = "Invalid email or password") }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            val user = userDao.findByEmail(emailClean)
            if (user != null && PasswordUtils.verifyPassword(passwordInput, user.password)) {
                sessionManager.saveUserId(user.id)
                _loginState.update { it.copy(isLoading = false, isLoggedIn = true) }
                onSuccess(user.id)
            } else {
                _loginState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Invalid email or password"
                    )
                }
            }
        }
    }

    // Register logic
    fun onRegisterNameChanged(name: String) {
        _registerState.update { it.copy(name = name, errorMessage = null) }
    }

    fun onRegisterEmailChanged(email: String) {
        _registerState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onRegisterPasswordChanged(password: String) {
        _registerState.update { it.copy(password = password, errorMessage = null) }
    }

    fun toggleRegisterPasswordVisibility() {
        _registerState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onRegisterBirthdateChanged(birthdate: String) {
        _registerState.update { it.copy(birthdate = birthdate, errorMessage = null) }
    }

    fun onRegisterGenderChanged(gender: String) {
        _registerState.update { it.copy(gender = gender, errorMessage = null) }
    }

    fun setDatePickerVisible(show: Boolean) {
        _registerState.update { it.copy(showDatePicker = show) }
    }

    fun setGenderDropdownExpanded(expanded: Boolean) {
        _registerState.update { it.copy(genderExpanded = expanded) }
    }

    fun register(onSuccess: () -> Unit) {
        val state = _registerState.value
        val nameClean = state.name.trim()
        val emailClean = state.email.lowercase().trim()
        val passwordInput = state.password
        val birthdateClean = state.birthdate.trim()
        val genderClean = state.gender.lowercase().trim()

        if (nameClean.isEmpty() || emailClean.isEmpty() || passwordInput.isEmpty() || birthdateClean.isEmpty() || genderClean.isEmpty()) {
            _registerState.update { it.copy(errorMessage = "All fields are required") }
            return
        }

        if (!emailPattern.matcher(emailClean).matches()) {
            _registerState.update { it.copy(errorMessage = "Invalid email format") }
            return
        }

        if (passwordInput.length < 8) {
            _registerState.update { it.copy(errorMessage = "Password must be at least 8 characters") }
            return
        }

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, errorMessage = null) }
            val existingUser = userDao.findByEmail(emailClean)
            if (existingUser != null) {
                _registerState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Email already exists."
                    )
                }
                return@launch
            }

            val hashedPassword = PasswordUtils.hashPassword(passwordInput)
            val newUser = UserEntity(
                name = nameClean,
                email = emailClean,
                password = hashedPassword,
                birthdate = birthdateClean,
                gender = genderClean,
                created_at = System.currentTimeMillis()
            )

            userDao.insert(newUser)
            _registerState.update {
                it.copy(
                    isLoading = false,
                    isRegisterSuccess = true
                )
            }
            onSuccess()
        }
    }

    fun resetRegisterState() {
        _registerState.value = RegisterUiState()
    }
}
