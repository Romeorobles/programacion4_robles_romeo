// presentation/viewmodel/UsersAdminViewModel.kt
package com.robles.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.robles.shopapp.domain.model.User
import com.robles.shopapp.domain.model.UserPayload
import com.robles.shopapp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject

enum class UserRoleFilter(val label: String) {
    ALL("Todos"),
    CLIENTS("Clientes"),
    STAFF("Staff"),
    ACTIVE("Activos"),
    INACTIVE("Inactivos"),
}

data class UsersAdminUiState(
    val users:      List<User>     = emptyList(),
    val isLoading:  Boolean        = false,
    val error:      String?        = null,
    val total:      Int            = 0,
    val search:     String         = "",
    val roleFilter: UserRoleFilter = UserRoleFilter.ALL,
    val page:       Int            = 1,
    val hasMore:    Boolean        = false,
    val isLoadingMore: Boolean     = false,
    val notice:     String?        = null,
)

sealed interface UserFormState {
    data object Idle                       : UserFormState
    data object Saving                     : UserFormState
    data class  Success(val msg: String)   : UserFormState
    data class  Error(val message: String) : UserFormState
}

@HiltViewModel
class UsersAdminViewModel @Inject constructor(
    private val repository: UserRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(UsersAdminUiState())
    val state: StateFlow<UsersAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<UserFormState>(UserFormState.Idle)
    val formState: StateFlow<UserFormState> = _formState.asStateFlow()

    // La búsqueda y los filtros los resuelve el servidor (la lista viene
    // paginada); aquí solo se ocultan los que dejan de cumplir el filtro
    // después de un cambio optimista.
    val filtered: StateFlow<List<User>> = _state
        .map { s ->
            s.users.filter { u ->
                when (s.roleFilter) {
                    UserRoleFilter.ALL      -> true
                    UserRoleFilter.CLIENTS  -> !u.isStaff
                    UserRoleFilter.STAFF    -> u.isStaff
                    UserRoleFilter.ACTIVE   -> u.isActive
                    UserRoleFilter.INACTIVE -> !u.isActive
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private var loadJob: Job? = null

    init { load() }

    fun load() = fetch(reset = true)

    fun loadMore() {
        val s = _state.value
        if (s.isLoading || s.isLoadingMore || !s.hasMore) return
        fetch(reset = false)
    }

    private fun fetch(reset: Boolean, waitMs: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(waitMs)
            _state.update {
                if (reset) it.copy(isLoading = true, isLoadingMore = false, error = null, page = 1)
                else it.copy(isLoadingMore = true)
            }
            val current = _state.value
            val result  = repository.getUsers(
                search   = current.search.trim().ifBlank { null },
                isStaff  = when (current.roleFilter) {
                    UserRoleFilter.STAFF   -> true
                    UserRoleFilter.CLIENTS -> false
                    else                   -> null
                },
                isActive = when (current.roleFilter) {
                    UserRoleFilter.ACTIVE   -> true
                    UserRoleFilter.INACTIVE -> false
                    else                    -> null
                },
                page     = current.page,
            )
            ensureActive() // una búsqueda más nueva reemplazó a esta
            result
                .onSuccess { (users, total) ->
                    _state.update { s ->
                        val all = if (reset) users else (s.users + users).distinctBy { it.id }
                        s.copy(
                            users         = all,
                            total         = total,
                            hasMore       = users.isNotEmpty() && all.size < total,
                            page          = s.page + 1,
                            isLoading     = false,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        if (reset) it.copy(isLoading = false, error = e.message)
                        else it.copy(isLoadingMore = false, hasMore = false, notice = e.message)
                    }
                }
        }
    }

    // Debounce: espera 300 ms sin teclear antes de consultar al servidor
    fun setSearch(query: String) {
        _state.update { it.copy(search = query) }
        fetch(reset = true, waitMs = 300)
    }

    fun setRoleFilter(filter: UserRoleFilter) {
        _state.update { it.copy(roleFilter = filter) }
        load()
    }

    fun clearNotice() = _state.update { it.copy(notice = null) }

    // Toggle staff — optimista
    fun toggleStaff(id: Int, isStaff: Boolean) {
        val user = _state.value.users.find { it.id == id } ?: return
        _state.update { s ->
            s.copy(users = s.users.map { u ->
                if (u.id == id) u.copy(isStaff = isStaff) else u
            })
        }
        viewModelScope.launch {
            repository.updateUser(id, UserPayload(
                username  = user.username,
                email     = user.email,
                firstName = user.firstName,
                lastName  = user.lastName,
                isStaff   = isStaff,
                isActive  = user.isActive,
            )).onFailure { e ->
                // Revertir
                _state.update { s ->
                    s.copy(users = s.users.map { u ->
                        if (u.id == id) u.copy(isStaff = !isStaff) else u
                    }, notice = "No se pudo cambiar el rol: ${e.message}")
                }
            }
        }
    }

    // Toggle activo — optimista
    fun toggleActive(id: Int) {
        val user = _state.value.users.find { it.id == id } ?: return
        val next = !user.isActive
        _state.update { s ->
            s.copy(users = s.users.map { u ->
                if (u.id == id) u.copy(isActive = next) else u
            })
        }
        viewModelScope.launch {
            repository.toggleActive(id)
                .onSuccess { serverActive ->
                    _state.update { s ->
                        s.copy(users = s.users.map { u ->
                            if (u.id == id) u.copy(isActive = serverActive) else u
                        })
                    }
                }
                .onFailure { e ->
                    // Revertir
                    _state.update { s ->
                        s.copy(users = s.users.map { u ->
                            if (u.id == id) u.copy(isActive = !next) else u
                        }, notice = "No se pudo cambiar el estado: ${e.message}")
                    }
                }
        }
    }

    fun createUser(payload: UserPayload) {
        _formState.value = UserFormState.Saving
        viewModelScope.launch {
            repository.createUser(payload)
                .onSuccess { created ->
                    _state.update { s ->
                        s.copy(users = listOf(created) + s.users, total = s.total + 1)
                    }
                    _formState.value = UserFormState.Success("Usuario creado")
                }
                .onFailure { e ->
                    _formState.value = UserFormState.Error(e.message ?: "Error al crear")
                }
        }
    }

    fun updateUser(id: Int, payload: UserPayload) {
        _formState.value = UserFormState.Saving
        viewModelScope.launch {
            repository.updateUser(id, payload)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(users = s.users.map { if (it.id == id) updated else it })
                    }
                    _formState.value = UserFormState.Success("Usuario actualizado")
                }
                .onFailure { e ->
                    _formState.value = UserFormState.Error(e.message ?: "Error al actualizar")
                }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            repository.deleteUser(id)
                .onSuccess {
                    _state.update { s ->
                        s.copy(users = s.users.filter { it.id != id }, total = s.total - 1)
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(notice = "No se pudo eliminar: ${e.message}") }
                }
        }
    }

    fun resetFormState() { _formState.value = UserFormState.Idle }
}
