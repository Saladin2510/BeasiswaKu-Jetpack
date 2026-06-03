package com.saladin.beasiswaku_jetpack.data

import com.saladin.beasiswaku_jetpack.ui.screens.Scholarship

data class SingleBeasiswaResponse(
    val status: String,
    val message: String?,
    val data: Scholarship?
)