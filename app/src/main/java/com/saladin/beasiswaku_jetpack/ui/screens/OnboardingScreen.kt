package com.saladin.beasiswaku_jetpack.ui.screens

import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saladin.beasiswaku_jetpack.R
import com.saladin.beasiswaku_jetpack.ui.theme.BeasiswaKuJetpackTheme
import kotlinx.coroutines.launch

// 1. SETUP FONT POPPINS (Pastikan file font ada di folder res/font/)
val poppinsFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

data class OnboardingItem(
    val imageRes: Int,
    val title: String,
    val description: String
)

val onboardingPages = listOf(
    OnboardingItem(
        imageRes = R.drawable.onboarding_1,
        title = "Akses Mudah dalam Genggaman",
        description = "Nggak perlu ribet cari info sana-sini. Semua beasiswa internal maupun eksternal sudah terangkum rapi khusus buat kamu."
    ),
    OnboardingItem(
        imageRes = R.drawable.onboarding_2,
        title = "Pantau Progres & Raih Juara",
        description = "Submit berkas hingga pantau hasil seleksi secara real-time. Mulai perjalananmu sekarang dan jadi generasi juara!"
    ),
    OnboardingItem(
        imageRes = R.drawable.onboarding_3,
        title = "Kejar Mimpimu Tanpa Batas",
        description = "Jangan biarkan biaya menghalangi prestasimu. Temukan berbagai peluang beasiswa yang tepat untuk melangkah lebih jauh."
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onBack: () -> Unit // Tambahan Callback untuk tombol kembali
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val coroutineScope = rememberCoroutineScope()

    // Panggil Context untuk keperluan penyimpanan lokal (SharedPrefs)
    val context = LocalContext.current

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- REVISI: BAGIAN HEADER DENGAN TOMBOL BACK & TEKS CUSTOM ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tombol Kembali
            IconButton(onClick = {
                if (pagerState.currentPage > 0) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                    }
                } else {
                    onBack() // Kembali ke layar sebelumnya / keluar
                }
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color(0xFFD32F2F) // Warna ikon merah
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Teks "Beasiswaku" (Merah & Hitam)
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(brush = redGradientBrush)) {
                        append("Beasisw") // Bagian Merah
                    }
                    withStyle(style = SpanStyle(color = Color.Black)) {
                        append("aku") // Bagian Hitam
                    }
                },
                fontFamily = poppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Spacer dummy agar teks Beasiswaku benar-benar di tengah
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // --- Bagian Pager Konten ---
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(4f)
        ) { position ->
            OnboardingPageLayout(item = onboardingPages[position])
        }

        Spacer(modifier = Modifier.weight(0.5f))

        PagerIndicator(
            pageSize = onboardingPages.size,
            currentPage = pagerState.currentPage
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- Bagian Tombol Bawah dengan Gradient ---
        val isLastPage = pagerState.currentPage == onboardingPages.size - 1

        Button(
            onClick = {
                if (isLastPage) {
                    // Simpan status bahwa user sudah selesai Onboarding
                    val sharedPrefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                    sharedPrefs.edit().putBoolean("isFirstTime", false).apply()

                    onFinished()
                } else {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(50.dp),
            // Matikan warna default, hapus padding
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            // Bungkus dengan Box yang memiliki background Gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush = redGradientBrush),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isLastPage) "Mulai" else "Selanjutnya",
                    fontFamily = poppinsFontFamily,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun OnboardingPageLayout(item: OnboardingItem) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = item.imageRes),
            contentDescription = "Onboarding Image",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = item.title,
            fontFamily = poppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            textAlign = TextAlign.Center,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = item.description,
            fontFamily = poppinsFontFamily,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun PagerIndicator(pageSize: Int, currentPage: Int) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(pageSize) { iteration ->
            val isSelected = currentPage == iteration
            val width = animateDpAsState(
                targetValue = if (isSelected) 24.dp else 8.dp,
                label = "indicator_width"
            )

            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFFD32F2F) else Color.LightGray)
                    .width(width.value)
                    .height(8.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreenPreview() {
    BeasiswaKuJetpackTheme {
        OnboardingScreen(
            onFinished = {},
            onBack = {}
        )
    }
}