package com.saladin.beasiswaku_jetpack.data

data class WishlistListResponse(
    val status: String,
    val data: List<String> // Laravel akan mengembalikan [ "1", "3", "5" ]
)