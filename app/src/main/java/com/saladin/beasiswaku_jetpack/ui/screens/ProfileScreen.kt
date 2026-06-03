package com.saladin.beasiswaku_jetpack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.LightGray
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.saladin.beasiswaku_jetpack.R
import com.saladin.beasiswaku_jetpack.data.UpdateProfileRequest
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch

val avatarList = listOf(
    R.drawable.avatar1,
    R.drawable.avatar2
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var name by remember { mutableStateOf("Memuat...") }
    var email by remember { mutableStateOf("Memuat...") }

    // Status Foto Profil
    var selectedAvatarRes by remember { mutableStateOf<Int?>(avatarList[0]) }
    var uploadedAvatarUrl by remember { mutableStateOf<String?>(null) } // Dipertahankan untuk URL Google Account nanti

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    var isLoading by remember { mutableStateOf(false) }

    // ==========================================
    // 1. MENGAMBIL DATA PROFIL DARI LARAVEL
    // ==========================================
    LaunchedEffect(Unit) {
        if (RetrofitClient.authToken != null) {
            kotlinx.coroutines.Dispatchers.IO.invoke {
                try {
                    val response = RetrofitClient.api.getMe()
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        if (response.isSuccessful && response.body()?.status == "success") {
                            val userData = response.body()?.data
                            if (userData != null) {
                                name = userData.name
                                email = userData.email

                                // Cek apakah dia punya URL asli dari server (misal dari Google), jika tidak pakai Pixel Art
                                uploadedAvatarUrl = userData.avatarUrl
                                selectedAvatarRes = userData.avatarResId ?: if(userData.avatarUrl.isNullOrEmpty()) avatarList[0] else null
                            }
                        }
                    }
                } catch (e: Exception) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        Toast.makeText(context, "Gagal memuat profil", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(style = SpanStyle(brush = redGradientBrush)) {
                                append("Profil") // Bagian Merah
                            }
                            withStyle(style = SpanStyle(color = Color.Black)) {
                                append("Saya") // Bagian Hitam
                            }
                        },
                        fontFamily = poppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                    )},
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ==========================================
            // KOTAK FOTO PROFIL (TIDAK BISA UPLOAD LAGI)
            // ==========================================
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, PrimaryRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = PrimaryRed)
                } else if (!uploadedAvatarUrl.isNullOrEmpty()) {
                    // Tampilkan foto URL (misalnya dari Google Account nanti)
                    AsyncImage(
                        model = uploadedAvatarUrl,
                        contentDescription = "Avatar Google/URL",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(id = R.drawable.onboarding_1),
                        error = painterResource(id = R.drawable.onboarding_1)
                    )
                } else {
                    // Tampilkan Pixel Art Bawaan
                    Image(
                        painter = painterResource(id = selectedAvatarRes ?: avatarList[0]),
                        contentDescription = "Avatar Pixel Art",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email, onValueChange = {},
                label = { Text("Email (Tetap)") }, modifier = Modifier.fillMaxWidth(),
                readOnly = true, enabled = false, shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ---> GANTI TOMBOL MENJADI SEPERTI INI <---
            OutlinedButton(
                onClick = {
                    isLoading = true // Manfaatkan state loading yang sudah ada
                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.api.forgotPassword(mapOf("email" to email)) // Gunakan email yang sedang login
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                isLoading = false
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Link reset berhasil dikirim ke email Anda!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Gagal mengirim link. Coba lagi nanti.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                isLoading = false
                                Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PrimaryRed),
                enabled = !isLoading
            ) {
                Text("Kirim Link Reset Password ke Email", fontFamily = poppinsFontFamily, color = PrimaryRed, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text("Pilih Avatar Bawaan", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, color = PrimaryRed, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3), modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(avatarList) { avatar ->
                    val isSelected = selectedAvatarRes == avatar
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) LightGray else Color.Transparent)
                            .border(BorderStroke(if (isSelected) 3.dp else 1.dp, if (isSelected) PrimaryRed else Color.LightGray), RoundedCornerShape(12.dp))
                            .clickable {
                                selectedAvatarRes = avatar
                                uploadedAvatarUrl = null // Hapus tampilan foto Google jika user memilih pixel art
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(painter = painterResource(id = avatar), contentDescription = null, modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isSelected) 4.dp else 0.dp), contentScale = ContentScale.Crop)
                    }
                }
            }

            // ==========================================
            // 3. MENYIMPAN NAMA & AVATAR PIXEL ART KE LARAVEL
            // ==========================================
            Button(
                onClick = {
                    if (name.isEmpty()) {
                        Toast.makeText(context, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    } else {
                        isLoading = true
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val requestData = UpdateProfileRequest(
                                    name = name,
                                    avatarResId = selectedAvatarRes
                                )
                                val response = RetrofitClient.api.updateProfile(requestData)

                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    isLoading = false
                                    if (response.isSuccessful) {
                                        Toast.makeText(context, "Profil diperbarui!", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    } else {
                                        Toast.makeText(context, "Gagal memperbarui profil", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } catch (e: Exception) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    isLoading = false
                                    Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(brush = redGradientBrush),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = "Simpan Profil",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}