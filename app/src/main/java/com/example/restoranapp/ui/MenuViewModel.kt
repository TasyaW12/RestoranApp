
package com.example.restoranapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.api.RetrofitClient
import com.example.restoranapp.data.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MenuViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(MenuUiState())

    val uiState: StateFlow<MenuUiState> = _uiState

    private val repository =
        MenuRepository(RetrofitClient.apiService)

    fun loadMenu() {

        viewModelScope.launch {

            _uiState.value = MenuUiState(
                isLoading = true
            )

            try {
                val response = repository.getMenu()

                if (response.isSuccessful) {

                    val menu = response.body()?.data

                    _uiState.value = MenuUiState(
                        isLoading = false,
                        menuList = menu ?: emptyList(),
                        error = if (menu.isNullOrEmpty())
                            "Belum ada menu makanan aktif."
                        else null
                    )

                } else {

                    _uiState.value = MenuUiState(
                        error = when (response.code()) {
                            401 -> "Server meminta Basic Auth (HTTP 401)."
                            403 -> "Akses ke server ditolak (HTTP 403)."
                            404 -> "Endpoint menu tidak ditemukan."
                            else -> "Gagal mengambil menu. HTTP ${response.code()}"
                        }
                    )
                }

            } catch (e: Exception) {

                _uiState.value = MenuUiState(
                    error = "Koneksi gagal: ${e.message}"
                )
            }
        }
    }
}
