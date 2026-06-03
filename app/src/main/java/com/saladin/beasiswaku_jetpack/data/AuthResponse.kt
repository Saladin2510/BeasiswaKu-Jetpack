package com.saladin.beasiswaku_jetpack.data

data class AuthResponse(
    val status: String,
    val message: String,
    val data: User?,
    val token: String?
)