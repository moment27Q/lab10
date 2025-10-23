package com.cohaila.lab11.viewmodel
import com.cohaila.lab11.data.model.User
import androidx.lifecycle.ViewModel
import com.cohaila.lab11.data.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
sealed class UserUIState {
    object Loading : UserUIState()
    data class Success(val users: List<User>) : UserUIState()
    data class Error(val message: String) : UserUIState()
}


class UserViewModel : ViewModel() {

    private val repository = UserRepository()

    // StateFlow para el estado de la UI
    private val _uiState = MutableStateFlow<UserUIState>(UserUIState.Loading)
    val uiState: StateFlow<UserUIState> = _uiState

    // StateFlow para el texto de búsqueda
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Lista completa de usuarios (sin filtrar)
    private var allUsers: List<User> = emptyList()

    init {
        loadUsers()
    }

    /**
     * Cargar usuarios del repositorio
     */
    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UserUIState.Loading

            try {
                val users = repository.getUsers()
                allUsers = users
                _uiState.value = UserUIState.Success(users)
            } catch (e: Exception) {
                _uiState.value = UserUIState.Error(
                    e.message ?: "Error desconocido al cargar usuarios"
                )
            }
        }
    }

    /**
     * Actualizar query de búsqueda y filtrar usuarios
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        filterUsers(query)
    }

    /**
     * Filtrar usuarios por nombre, email, username o website
     */
    private fun filterUsers(query: String) {
        if (query.isEmpty()) {
            _uiState.value = UserUIState.Success(allUsers)
        } else {
            val filteredUsers = allUsers.filter { user ->
                user.name.contains(query, ignoreCase = true) ||
                        user.email.contains(query, ignoreCase = true) ||
                        user.username.contains(query, ignoreCase = true) ||
                        user.website.contains(query, ignoreCase = true)
            }
            _uiState.value = UserUIState.Success(filteredUsers)
        }
    }

    /**
     * Limpiar búsqueda
     */
    fun clearSearch() {
        updateSearchQuery("")
    }
}