package com.saladin.beasiswaku_jetpack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.saladin.beasiswaku_jetpack.R

// IMPORT RETROFIT (Pastikan import Scholarship juga jika ada di folder data)
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.invoke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScholarshipsScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // HAPUS FIREBASE, KITA PAKAI LARAVEL
    val isGuest = RetrofitClient.authToken == null
    var myUid by remember { mutableStateOf("") }

    val savedList = remember { mutableStateListOf<Scholarship>() }
    var isLoading by remember { mutableStateOf(true) }

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    // ==========================================
    // 1. MENGAMBIL UID USER DARI LARAVEL
    // ==========================================
    LaunchedEffect(Unit) {
        if (isGuest) {
            isLoading = false
        } else {
            kotlinx.coroutines.Dispatchers.IO.invoke {
                try {
                    val meRes = RetrofitClient.api.getMe()
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        if (meRes.isSuccessful && meRes.body()?.status == "success") {
                            myUid = meRes.body()?.data?.id.toString()
                        } else {
                            isLoading = false
                            Toast.makeText(context, "Sesi habis, silakan login ulang", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        isLoading = false
                        Toast.makeText(context, "Error Jaringan saat memuat profil", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // ==========================================
    // 2. MENGAMBIL DATA WISHLIST (Jika Uid sudah dapat)
    // ==========================================
    LaunchedEffect(myUid) {
        if (myUid.isNotEmpty()) {
            kotlinx.coroutines.Dispatchers.IO.invoke {
                try {
                    // Pastikan pemanggilan getSemuaBeasiswa sesuai dengan parameter di API-mu
                    // Jika di api-mu butuh parameter null, tulis getSemuaBeasiswa(null, null)
                    val allScholarshipsRes = RetrofitClient.api.getSemuaBeasiswa(null, null)
                    val wishlistRes = RetrofitClient.api.getWishlist(myUid)

                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        if (allScholarshipsRes.isSuccessful && wishlistRes.isSuccessful) {
                            val allBeasiswa = allScholarshipsRes.body()?.data ?: emptyList()
                            val savedIds = wishlistRes.body()?.data?.map { it.toString() } ?: emptyList()

                            val filteredList = allBeasiswa.filter { savedIds.contains(it.id) }

                            savedList.clear()
                            savedList.addAll(filteredList)
                        } else {
                            Toast.makeText(context, "Gagal memuat data", Toast.LENGTH_SHORT).show()
                        }
                        isLoading = false
                    }
                } catch (e: Exception) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        isLoading = false
                        Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Beasiswa Tersimpan", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, color = PrimaryRed) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = PrimaryRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryRed)
            }
        } else if (isGuest) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Kamu belum login!", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, color = Color.Black)
                Text("Login dulu yuk untuk melihat daftar simpananmu.", fontFamily = poppinsFontFamily, color = Color.Gray, textAlign = TextAlign.Center)
            }
        } else if (savedList.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Belum ada beasiswa disimpan", fontFamily = poppinsFontFamily, color = Color.Gray)
            }
        } else {
            val uriHandler = LocalUriHandler.current

            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(savedList) { scholarship ->
                    ScholarshipCardSaved(
                        scholarship = scholarship,
                        redGradientBrush = redGradientBrush,
                        onOpenUrl = { uriHandler.openUri(scholarship.linkUrl) },
                        onUnsave = {
                            // ==========================================
                            // LOGIKA HAPUS DARI LARAVEL (TOGGLE)
                            // ==========================================
                            if (myUid.isNotEmpty()) {
                                coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                    try {
                                        val response = RetrofitClient.api.toggleWishlist(myUid, scholarship.id)

                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            if (response.isSuccessful) {
                                                Toast.makeText(context, "Dihapus dari simpanan", Toast.LENGTH_SHORT).show()
                                                savedList.remove(scholarship) // Langsung hilang dari layar
                                            } else {
                                                Toast.makeText(context, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    } catch (e: Exception) {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ScholarshipCardSaved(scholarship: Scholarship, redGradientBrush: Brush, onOpenUrl: () -> Unit, onUnsave: () -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PrimaryRed),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp)) {
                // Kolom Kiri
                Column(modifier = Modifier.weight(0.4f)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, PrimaryRed),
                        color = PrimaryRed.copy(alpha = 0.05f)
                    ) {
                        Text(
                            text = scholarship.date,
                            fontFamily = poppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.sp,
                            lineHeight = 13.sp,
                            color = PrimaryRed,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    AsyncImage(
                        model = scholarship.imageUrl,
                        contentDescription = "Gambar Beasiswa",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF0F0F0)),
                        placeholder = painterResource(id = R.drawable.onboarding_1),
                        error = painterResource(id = R.drawable.onboarding_1)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Kolom Kanan
                Column(modifier = Modifier.weight(0.6f)) {
                    Text(
                        text = scholarship.title,
                        fontFamily = poppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black,
                        maxLines = 2,
                        modifier = Modifier.padding(end = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = scholarship.description, fontFamily = poppinsFontFamily, fontSize = 11.sp, color = Color.DarkGray, maxLines = 3)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Tombol Selengkapnya dengan Gradient (Biar seragam dengan layar lain)
                    Button(
                        onClick = onOpenUrl,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxHeight().background(brush = redGradientBrush).padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Selengkapnya", fontFamily = poppinsFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Tombol Unsave
            IconButton(
                onClick = onUnsave,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.BookmarkRemove,
                    contentDescription = "Hapus dari Simpanan",
                    tint = PrimaryRed,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}