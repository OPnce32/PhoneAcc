package com.example.phoneacc.feature.home

data class HomeState(
    val isListening: Boolean = false,
    val lastPartial: String? = null,
    val history: List<String> = emptyList(),
    val errorMessage: String? = null
)
