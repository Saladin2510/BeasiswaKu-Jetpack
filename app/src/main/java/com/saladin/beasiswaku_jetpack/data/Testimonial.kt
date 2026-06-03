package com.saladin.beasiswaku_jetpack.data

data class Testimonial(
    val id: String = "",
    val uid: String,
    val userName: String,
    val text: String,
    val rating: Int = 5,
    val photoUrl: String? = null,
    val avatarResId: Int? = null
)