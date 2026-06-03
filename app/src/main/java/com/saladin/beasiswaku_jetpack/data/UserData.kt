package com.saladin.beasiswaku_jetpack.data

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val name: String,
    val role: String?,
    val email: String,

    // Beri tanda tanya (?) pada SEMUA kolom di bawah ini agar aman jika kosong
    @SerializedName("avatarResId")
    val avatarResId: Int?,

    @SerializedName("avatar_url")
    val avatarUrl: String?,

    @SerializedName("email_verified_at")
    val emailVerifiedAt: String?,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?
)