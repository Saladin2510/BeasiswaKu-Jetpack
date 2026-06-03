package com.saladin.beasiswaku_jetpack.data

import com.saladin.beasiswaku_jetpack.ui.screens.Scholarship

data class BeasiswaResponse(
    val status: String,
    val data: List<Scholarship>
)