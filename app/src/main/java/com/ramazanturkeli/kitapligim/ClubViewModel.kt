package com.ramazanturkeli.kitapligim

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClubUiState(
    val userEmail: String? = null,
    val posts: List<ClubBookPost> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null
)

class ClubViewModel(
    private val repo: FirebaseClubRepository = FirebaseClubRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ClubUiState(userEmail = repo.currentUserEmail())
    )
    val uiState: StateFlow<ClubUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.userEmail != null) {
            loadPosts()
        }
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)
            val result = repo.signUp(email, password)
            _uiState.value = if (result.isSuccess) {
                loadPosts()
                _uiState.value.copy(
                    userEmail = repo.currentUserEmail(),
                    isLoading = false,
                    message = "Kayıt başarılı."
                )
            } else {
                _uiState.value.copy(
                    isLoading = false,
                    message = result.exceptionOrNull()?.localizedMessage ?: "Kayıt başarısız."
                )
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)
            val result = repo.signIn(email, password)
            _uiState.value = if (result.isSuccess) {
                loadPosts()
                _uiState.value.copy(
                    userEmail = repo.currentUserEmail(),
                    isLoading = false,
                    message = "Giriş yapıldı."
                )
            } else {
                _uiState.value.copy(
                    isLoading = false,
                    message = result.exceptionOrNull()?.localizedMessage ?: "Giriş başarısız."
                )
            }
        }
    }

    fun signOut() {
        repo.signOut()
        _uiState.value = ClubUiState(userEmail = null, message = "Çıkış yapıldı.")
    }

    fun addPost(title: String, author: String, comment: String) {
        if (title.isBlank() || author.isBlank()) {
            _uiState.value = _uiState.value.copy(message = "Kitap adı ve yazar zorunlu.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)
            val result = repo.addBookPost(title, author, comment)
            if (result.isSuccess) {
                loadPosts()
                _uiState.value = _uiState.value.copy(isLoading = false, message = "Paylaşım eklendi.")
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    message = result.exceptionOrNull()?.localizedMessage ?: "Eklenemedi."
                )
            }
        }
    }

    fun loadPosts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = repo.getBookPosts()
            _uiState.value = if (result.isSuccess) {
                _uiState.value.copy(posts = result.getOrDefault(emptyList()), isLoading = false)
            } else {
                _uiState.value.copy(
                    isLoading = false,
                    message = result.exceptionOrNull()?.localizedMessage ?: "Listelenemedi."
                )
            }
        }
    }
}