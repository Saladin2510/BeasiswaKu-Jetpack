package com.saladin.beasiswaku_jetpack.ui.screens

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

// IMPORT PROJECT KAMU
import com.saladin.beasiswaku_jetpack.R
import com.saladin.beasiswaku_jetpack.data.AuthPreferences
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current
    val authPrefs = remember { AuthPreferences(context) }

    val sharedPrefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
    val isFirstTime = sharedPrefs.getBoolean("isFirstTime", true)

    // Definisikan warna gradient dari Figma/Palet (D03939 ke 6A1D1D)
    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    LaunchedEffect(Unit) {
        delay(1500)

        val token = authPrefs.getToken.first()

        if (isFirstTime) {
            navController.navigate("onboarding") {
                popUpTo("splash") { inclusive = true }
            }
        } else if (token != null) {
            RetrofitClient.authToken = token
            navController.navigate("home") {
                popUpTo("splash") { inclusive = true }
            }
        } else {
            navController.navigate("signin") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 1. LOGO BEASISWA
            Image(
                // Ganti 'logo_beasiswaku' dengan nama file PNG kamu tanpa ekstensi .png
                painter = painterResource(id = R.drawable.logo_beasiswaku),
                contentDescription = "Logo BeasiswaKu",
                modifier = Modifier.size(150.dp) // Ubah angka ini untuk mengatur besar/kecil logo
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. TEKS DENGAN GRADIENT
            Text(
                text = buildAnnotatedString {
                    // Gunakan brush untuk efek gradient
                    withStyle(style = SpanStyle(brush = redGradientBrush)) {
                        append("Beasisw")
                    }
                    withStyle(style = SpanStyle(color = Color.Black)) {
                        append("aku")
                    }
                },
                fontFamily = poppinsFontFamily, // Pastikan poppinsFontFamily sudah di-import/didefinisikan di projectmu
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp // Sedikit dibesarkan agar lebih proporsional dengan logo
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 3. INDIKATOR LOADING
            CircularProgressIndicator(color = Color(0xFFD03939))
        }
    }
}