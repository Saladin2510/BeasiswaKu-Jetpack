package com.saladin.beasiswaku_jetpack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.graphicsLayer

// IMPORT RETROFIT & BRANKAS KITA
import com.saladin.beasiswaku_jetpack.R
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import com.saladin.beasiswaku_jetpack.data.AuthPreferences
import com.saladin.beasiswaku_jetpack.ui.theme.BeasiswaKuJetpackTheme
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch

data class Scholarship(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val imageUrl: String,
    val category: String,
    val linkUrl: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScholarshipListScreen(navController: NavController, initialCategory: String = "Semua") {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val authPrefs = remember { AuthPreferences(context) }
    val uriHandler = LocalUriHandler.current

    val scholarshipList = remember { mutableStateListOf<Scholarship>() }
    var scholarshipToDelete by remember { mutableStateOf<Scholarship?>(null) }
    val savedScholarships = remember { mutableStateListOf<String>() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    val categories = listOf("Semua", "Pemerintah", "Swasta", "Kampus")

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var isLoading by remember { mutableStateOf(true) }

    // ==========================================
    // LOGIKA PROFIL DAN AUTH LARAVEL
    // ==========================================
    val isGuest = RetrofitClient.authToken == null

    var myUid by remember { mutableStateOf("") }
    var isAdmin by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf(if (isGuest) "Tamu" else "Memuat...") }
    var displayEmail by remember { mutableStateOf(if (isGuest) "Masuk untuk simpan beasiswa" else "Memuat...") }
    var userAvatarModel by remember { mutableStateOf<Any>(R.drawable.onboarding_1) }

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    // ==========================================
    // 1. MENGAMBIL DAFTAR BEASISWA DARI LARAVEL (DENGAN FILTER & SEARCH)
    // ==========================================
    // LaunchedEffect ini akan TERPICU ULANG setiap kali searchQuery atau selectedCategory berubah!
    LaunchedEffect(searchQuery, selectedCategory) {
        isLoading = true

        // Sedikit delay agar API tidak dibombardir saat user mengetik cepat (Debounce)
        if (searchQuery.isNotEmpty()) {
            delay(500)
        }

        kotlinx.coroutines.Dispatchers.IO.invoke {
            try {
                // Tembak API dan berikan "bisikan" dari Android
                val response = RetrofitClient.api.getSemuaBeasiswa(
                    search = if (searchQuery.isBlank()) null else searchQuery,
                    category = if (selectedCategory == "Semua") null else selectedCategory
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.status == "success") {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            scholarshipList.clear()
                            scholarshipList.addAll(body.data)
                            isLoading = false
                        }
                    }
                } else {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        isLoading = false
                    }
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    isLoading = false
                }
            }
        }
    }

    // 2. MENGAMBIL PROFIL USER SAAT INI (Jika Bukan Tamu)
    LaunchedEffect(isGuest) {
        if (!isGuest) {
            kotlinx.coroutines.Dispatchers.IO.invoke {
                try {
                    val response = RetrofitClient.api.getMe()
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        if (response.isSuccessful && response.body()?.status == "success") {
                            val user = response.body()?.data
                            if (user != null) {
                                myUid = user.id.toString()
                                userName = user.name
                                displayEmail = user.email
                                isAdmin = user.email == "admin@beasiswaku.com"

                                // ==================================================
                                // PERUBAHAN DI SINI: LOGIKA PRIORITAS AVATAR GOOGLE
                                // ==================================================
                                if (!user.avatarUrl.isNullOrEmpty()) {
                                    // 1. Jika punya URL foto dari Google, pakai itu!
                                    userAvatarModel = user.avatarUrl

                                } else if (user.avatarResId != null) {
                                    // 2. Jika tidak punya foto Google tapi punya Avatar Pixel Art, pakai itu.
                                    userAvatarModel = user.avatarResId

                                }
                                // ==================================================
                                com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                                    if (!task.isSuccessful) {
                                        android.util.Log.w("FCM", "Gagal mengambil token FCM", task.exception)
                                        return@addOnCompleteListener
                                    }

                                    // Dapatkan token baru dari Google
                                    val fcmToken = task.result
                                    android.util.Log.d("FCM", "FCM Token HP ini: $fcmToken")

                                    // Kirim token tersebut ke endpoint Laravel buatanmu
                                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                        try {
                                            val tokenRequest = mapOf("fcm_token" to fcmToken)
                                            val tokenResponse = RetrofitClient.api.sendFcmToken(tokenRequest)
                                            if (tokenResponse.isSuccessful) {
                                                android.util.Log.d("FCM", "Sukses! Token berhasil disimpan di Laravel.")
                                            }
                                        } catch (e: Exception) {
                                            android.util.Log.e("FCM", "Gagal mengirim token ke Laravel", e)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        Toast.makeText(context, "Terjadi Error: ${e.message}", Toast.LENGTH_LONG).show()
                        android.util.Log.e("PROFIL_ERROR", "Detail Error: ", e)
                    }
                }
            }
        }
    }

    // 3. MENGAMBIL DAFTAR WISHLIST (Bergantung pada myUid yang didapat di langkah 2)
    LaunchedEffect(myUid) {
        if (myUid.isNotEmpty() && !isGuest) {
            kotlinx.coroutines.Dispatchers.IO.invoke {
                try {
                    val response = RetrofitClient.api.getWishlist(myUid)
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val ids = response.body()?.data ?: emptyList()
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            savedScholarships.clear()
                            savedScholarships.addAll(ids.map { it.toString() })
                        }
                    }
                } catch (e: Exception) { /* Abaikan jika error jaringan */ }
            }
        }
    }

    // VARIABEL filteredList DIHAPUS. Kita langsung gunakan scholarshipList dari API!

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.White, modifier = Modifier.width(280.dp)) {
                Spacer(modifier = Modifier.height(32.dp))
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
                    fontSize = 24.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray)

                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.LightGray), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = userAvatarModel,
                            contentDescription = "User Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            // INI PENYEBABNYA: Jika Coil gagal memuat URL, dia akan kembali ke gambar ini
                            placeholder = painterResource(id = R.drawable.onboarding_1),
                            error = painterResource(id = R.drawable.onboarding_1)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = userName, fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black, maxLines = 1)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = displayEmail, fontFamily = poppinsFontFamily, fontSize = 10.sp, color = Color.Gray, maxLines = 1)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray)
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Profil Saya", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        if (isGuest) Toast.makeText(context, "Login dulu yuk untuk mengatur Profil!", Toast.LENGTH_SHORT).show()
                        else navController.navigate("profile")
                    },
                    icon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Beasiswa Tersimpan", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        if (isGuest) Toast.makeText(context, "Login dulu yuk untuk melihat beasiswa tersimpan!", Toast.LENGTH_SHORT).show()
                        else navController.navigate("saved_scholarships")
                    },
                    icon = { Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Tentang Kami", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold) },
                    selected = false, // Bisa diatur dinamis jika butuh state active
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate("about_us")
                    },
                    icon = { Icon(Icons.Outlined.Info, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Pengaturan", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = { /* TODO */ },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray)

                // ==========================================
                // LOGIKA LOGOUT MENGGUNAKAN LARAVEL
                // ==========================================
                NavigationDrawerItem(
                    label = { Text("Log Out", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, color = PrimaryRed) },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }

                        // ==================================================
                        // 1. TAMBAHKAN 3 BARIS INI UNTUK LOGOUT DARI GOOGLE
                        // ==================================================
                        val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN).build()
                        val googleClient = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)
                        googleClient.signOut()
                        // ==================================================

                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                if (!isGuest) {
                                    RetrofitClient.api.logout()
                                }
                            } catch (e: Exception) { /* Abaikan jika offline */ }

                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                authPrefs.clearToken()
                                RetrofitClient.authToken = null
                                Toast.makeText(context, "Berhasil Log Out", Toast.LENGTH_SHORT).show()
                                navController.navigate("signin") { popUpTo(0) { inclusive = true } }
                            }
                        }
                    },
                    icon = { Icon(Icons.AutoMirrored.Outlined.ExitToApp, contentDescription = null, tint = PrimaryRed) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)
                )
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
            Box(modifier = Modifier.fillMaxWidth().background(Color.White)) {
                Image(painter = painterResource(id = R.drawable.header_motif), contentDescription = "Background", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(86.dp))
                ListHeader(onBackClick = { navController.navigateUp() }, onMenuClick = { coroutineScope.launch { drawerState.open() } })
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery, onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari beasiswa impianmu...", fontFamily = poppinsFontFamily, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = PrimaryRed) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, unfocusedBorderColor = Color.LightGray, focusedContainerColor = Color(0xFFF9F9F9), unfocusedContainerColor = Color(0xFFF9F9F9)),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        val isSelected = selectedCategory == category

                        Box(
                            modifier = Modifier
                                // 1. Clip memastikan efek klik (ripple) mengikuti bentuk melengkung
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedCategory = category }
                                // 2. Berikan warna border. Saat terpilih, border dibuat transparan agar menyatu dengan gradient
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.Transparent else Color.LightGray,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                // 3. Gunakan conditional background untuk Gradient (saat dipilih) atau Putih (saat tidak)
                                .then(
                                    if (isSelected) {
                                        Modifier.background(brush = redGradientBrush)
                                    } else {
                                        Modifier.background(color = Color.White)
                                    }
                                )
                        ) {
                            Text(
                                text = category,
                                fontFamily = poppinsFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else Color.DarkGray,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = Color.Black)) { append("Beasiswa ") }
                        withStyle(style = SpanStyle(brush = redGradientBrush)) { append(if (selectedCategory == "Semua") "Terbaru" else selectedCategory) }
                    },
                    fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Indikator Loading
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryRed)
                }
            } else {
                // GUNAKAN scholarshipList (BUKAN filteredList LAGI)
                LazyColumn(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(scholarshipList) { scholarship ->
                        OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, PrimaryRed), colors = CardDefaults.outlinedCardColors(containerColor = Color.White)) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(16.dp)) {
                                    Column(modifier = Modifier.weight(0.4f)) {
                                        Surface(shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, PrimaryRed), color = PrimaryRed.copy(alpha = 0.05f)) {
                                            Text(text = scholarship.date, fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 9.sp, lineHeight = 13.sp, color = PrimaryRed, modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp), textAlign = TextAlign.Center)
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        AsyncImage(model = scholarship.imageUrl, contentDescription = "Gambar Beasiswa", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF0F0F0)), placeholder = painterResource(id = R.drawable.onboarding_1), error = painterResource(id = R.drawable.onboarding_1))
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(0.6f)) {
                                        Text(text = scholarship.title, fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, maxLines = 2, modifier = Modifier.padding(end = 24.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = scholarship.description, fontFamily = poppinsFontFamily, fontSize = 11.sp, color = Color.DarkGray, maxLines = 3)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Button(
                                                onClick = { uriHandler.openUri(scholarship.linkUrl) },
                                                // 1. Buat warna dasar menjadi transparan
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                                shape = RoundedCornerShape(20.dp),
                                                // 2. Hapus padding bawaan tombol
                                                contentPadding = PaddingValues(0.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                // 3. Bungkus teks dalam Box dengan gradient
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxHeight() // Penuhi tinggi 32.dp yang di-set di Button
                                                        .background(brush = redGradientBrush)
                                                        .padding(horizontal = 12.dp), // Pindahkan padding horizontal ke Box
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Selengkapnya",
                                                        fontFamily = poppinsFontFamily,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                            if (isAdmin) {
                                                Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(onClick = { navController.navigate("edit_scholarship/${scholarship.id}") }, modifier = Modifier.size(28.dp)) {
                                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF1976D2), modifier = Modifier.size(18.dp))
                                                    }
                                                    IconButton(onClick = { scholarshipToDelete = scholarship }, modifier = Modifier.size(28.dp)) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = PrimaryRed, modifier = Modifier.size(18.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // ==========================================
                                // 4. LOGIKA TOMBOL HATI (MENGGUNAKAN ID LARAVEL)
                                // ==========================================
                                val isFav = savedScholarships.contains(scholarship.id)

                                IconButton(
                                    onClick = {
                                        if (isGuest) {
                                            Toast.makeText(context, "Login dulu yuk untuk menyimpan beasiswa!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            val uid = myUid.ifEmpty { return@IconButton } // Mencegah error jika ID belum termuat

                                            if (isFav) savedScholarships.remove(scholarship.id) else savedScholarships.add(scholarship.id)

                                            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                try {
                                                    val response = RetrofitClient.api.toggleWishlist(uid, scholarship.id)

                                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                        if (!response.isSuccessful) {
                                                            if (isFav) savedScholarships.add(scholarship.id) else savedScholarships.remove(scholarship.id)
                                                            Toast.makeText(context, "Gagal mengupdate wishlist", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                } catch (e: Exception) {
                                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                        if (isFav) savedScholarships.add(scholarship.id) else savedScholarships.remove(scholarship.id)
                                                        Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Simpan Beasiswa",
                                        modifier = Modifier
                                            .size(22.dp)
                                            // 1. Buat layer grafis terpisah agar efek masking bisa berjalan
                                            .graphicsLayer(alpha = 0.99f)
                                            // 2. Gambar gradient di atas konten icon
                                            .drawWithCache {
                                                onDrawWithContent {
                                                    drawContent() // Gambar bentuk icon-nya terlebih dahulu
                                                    drawRect(
                                                        brush = redGradientBrush,
                                                        blendMode = BlendMode.SrcAtop // SrcAtop memastikan gradient hanya mewarnai bagian icon (tidak mewarnai background yang transparan)
                                                    )
                                                }
                                            },
                                        // 3. Ubah tint menjadi Putih (atau Unspecified) agar tidak bertabrakan dengan warna gradient
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                    if (scholarshipList.isEmpty()) {
                        item { Text(text = "Yah, beasiswa tidak ditemukan :(", fontFamily = poppinsFontFamily, color = Color.Gray, modifier = Modifier.fillMaxWidth().padding(top = 32.dp), textAlign = TextAlign.Center) }
                    }
                }
            }
        }

        if (scholarshipToDelete != null) {
            AlertDialog(
                onDismissRequest = { scholarshipToDelete = null },
                title = { Text("Hapus Beasiswa?", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold) },
                text = { Text("Apakah kamu yakin ingin menghapus '${scholarshipToDelete?.title}'?", fontFamily = poppinsFontFamily) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val id = scholarshipToDelete?.id ?: return@TextButton
                            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                try {
                                    val response = RetrofitClient.api.hapusBeasiswa(id)
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        if (response.isSuccessful) {
                                            Toast.makeText(context, "Beasiswa dihapus", Toast.LENGTH_SHORT).show()
                                            scholarshipList.removeAll { it.id == id }
                                        } else {
                                            Toast.makeText(context, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                                        }
                                        scholarshipToDelete = null
                                    }
                                } catch (e: Exception) {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                                        scholarshipToDelete = null
                                    }
                                }
                            }
                        }
                    ) { Text("Hapus", color = PrimaryRed, fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { scholarshipToDelete = null }) { Text("Batal", color = Color.Gray, fontFamily = poppinsFontFamily) } }
            )
        }
    }
}

@Composable
fun ListHeader(onBackClick: () -> Unit, onMenuClick: () -> Unit) {

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 20.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBackClick) { Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryRed) }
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
            fontSize = 20.sp
        )
        IconButton(onClick = onMenuClick) { Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu", tint = PrimaryRed) }
    }
}

@Preview(showBackground = true)
@Composable
fun ScholarshipListPreview() {
    BeasiswaKuJetpackTheme {
        ScholarshipListScreen(navController = rememberNavController())
    }
}