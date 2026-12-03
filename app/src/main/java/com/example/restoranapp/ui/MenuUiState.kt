package com.example.restoranapp.ui

import com.example.restoranapp.data.model.MenuItem

data class MenuUiState(
    val isLoading: Boolean = false,
    val menuList: List<MenuItem> = emptyList(),
    val error: String? = null
)
