package com.saladin.beasiswaku_jetpack.ui.screens

import android.graphics.RenderEffect
import android.graphics.Shader
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import coil.compose.AsyncImage
import kotlin.math.absoluteValue
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text

// IMPORT PROJECT KAMU
import com.saladin.beasiswaku_jetpack.R
import com.saladin.beasiswaku_jetpack.data.Article
import com.saladin.beasiswaku_jetpack.data.Testimonial
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import com.saladin.beasiswaku_jetpack.data.AuthPreferences
import com.saladin.beasiswaku_jetpack.ui.theme.BeasiswaKuJetpackTheme
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch

val PrimaryRed = Color(0xFFD32F2F)
val LightPinkBackground = Color(0xFFFFEBEA)



@Composable
fun HomeScreen(navController: NavController) {
    val scrollState = rememberScrollState()

    // --- VARIABEL UNTUK DRAWER (MENU HAMBURGER) ---
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Panggil Brankas Token
    val authPrefs = remember { AuthPreferences(context) }

    // ==========================================
    // LOGIKA PENARIKAN DATA PROFIL LACI (LARAVEL)
    // ==========================================
    val isGuest = RetrofitClient.authToken == null // Tamu = Tidak punya Token!

    var userName by remember { mutableStateOf(if (isGuest) "Tamu" else "Memuat...") }
    var displayEmail by remember { mutableStateOf(if (isGuest) "Masuk untuk simpan beasiswa" else "Memuat...") }
    var userAvatarUrl by remember { mutableStateOf<String?>(null) }
    var userAvatarRes by remember { mutableStateOf<Int?>(R.drawable.onboarding_1) }

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    // Jalankan efek ini setiap kali laci dibuka atau halaman dimuat
    LaunchedEffect(drawerState.isOpen) {
        if (!isGuest && drawerState.isOpen) {
            kotlinx.coroutines.Dispatchers.IO.invoke {
                try {
                    val response = RetrofitClient.api.getMe()
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        if (response.isSuccessful && response.body()?.status == "success") {
                            val userData = response.body()?.data
                            if (userData != null) {
                                userName = userData.name
                                displayEmail = userData.email

                                // PERBAIKAN: Tangkap URL Google dan Avatar Bawaannya di sini!
                                userAvatarUrl = userData.avatarUrl
                                userAvatarRes = userData.avatarResId
                            }
                        }
                    }
                } catch (e: Exception) { /* Abaikan jika error jaringan ringan */ }
            }
        }
    }

    // Komponen Pembungkus Laci
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
                modifier = Modifier.width(280.dp) // Lebar laci
            ) {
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

                // --- PROFIL AKUN USER ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        // PERBAIKAN: Prioritaskan URL Google, jika null pakai avatarRes, jika null lagi pakai default
                        val finalAvatarModel: Any = userAvatarUrl ?: userAvatarRes ?: R.drawable.onboarding_1

                        AsyncImage(
                            model = finalAvatarModel,
                            contentDescription = "User Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(id = R.drawable.onboarding_1),
                            error = painterResource(id = R.drawable.onboarding_1)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userName,
                            fontFamily = poppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.Black,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = displayEmail,
                            fontFamily = poppinsFontFamily,
                            fontSize = 10.sp,
                            color = Color.Gray,
                            maxLines = 1
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray)
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Profil Saya", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        if (isGuest) {
                            Toast.makeText(context, "Login dulu yuk untuk mengatur Profil!", Toast.LENGTH_SHORT).show()
                        } else {
                            navController.navigate("profile")
                        }
                    },
                    icon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Beasiswa Tersimpan", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        if (isGuest) {
                            Toast.makeText(context, "Login dulu yuk untuk melihat beasiswa tersimpan!", Toast.LENGTH_SHORT).show()
                        } else {
                            navController.navigate("saved_scholarships")
                        }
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
                    onClick = { /* TODO: Pindah ke setting */ },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray)

                // ==========================================
                // LOGIKA LOGOUT MENGGUNAKAN LARAVEL SANCTUM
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
                                    // Beritahu server Laravel untuk menghancurkan Token ini
                                    RetrofitClient.api.logout()
                                }
                            } catch (e: Exception) { /* Abaikan jika tidak ada sinyal, tetap logout lokal */ }

                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                // 1. Hapus token dari Brankas
                                authPrefs.clearToken()

                                // 2. Cabut ID Card dari Satpam Retrofit
                                RetrofitClient.authToken = null

                                Toast.makeText(context, "Berhasil Log Out", Toast.LENGTH_SHORT).show()
                                navController.navigate("signin") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    },
                    icon = { Icon(Icons.AutoMirrored.Outlined.ExitToApp, contentDescription = null, tint = PrimaryRed) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.header_motif),
                    contentDescription = "Background Pattern",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                )

                HomeHeader(
                    onMenuClick = { coroutineScope.launch { drawerState.open() } }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(bottom = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    HeroBanner(onNavigate = { navController.navigate("scholarship_list") })
                    Spacer(modifier = Modifier.height(24.dp))

                    SectionTitle(redText = "Kategori", blackText = " Beasiswa")
                    Spacer(modifier = Modifier.height(12.dp))
                    CategoryList(navController = navController)

                    Spacer(modifier = Modifier.height(24.dp))

                    SectionTitle(redText = "Sedang", blackText = " Trending 🔥")
                    Spacer(modifier = Modifier.height(12.dp))
                    TrendingScholarshipsCarousel(navController = navController)
                    Spacer(modifier = Modifier.height(24.dp))

                    SectionTitle(redText = "Tips", blackText = " & Trik")
                    Spacer(modifier = Modifier.height(12.dp))
                    TipsAndTricksCarousel(navController = navController)

                    Spacer(modifier = Modifier.height(24.dp))

                    SectionTitle(redText = "Testi", blackText = "moni")
                    Spacer(modifier = Modifier.height(12.dp))
                    TestimonialCarousel()
                }
            }
        }
    }
}

@Composable
fun HomeHeader(onMenuClick: () -> Unit) {

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu", tint = PrimaryRed)
        }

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
            fontSize = 20.sp
        )

        IconButton(onClick = { /*TODO Notifikasi*/ }) {
            Icon(imageVector = Icons.Outlined.Notifications, contentDescription = "Notifikasi", tint = PrimaryRed)
        }
    }
}

@Composable
fun HeroBanner(onNavigate: () -> Unit) {

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(LightPinkBackground)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(0.6f)
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = PrimaryRed)) { append("Hi ") }
                    withStyle(style = SpanStyle(color = Color.Black)) { append("Stematel!") }
                },
                fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("KIP-Kuliah, Beasiswa Unggulan, Beasiswa ADik", fontFamily = poppinsFontFamily, fontSize = 12.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigate,
                // 1. Matikan warna background default
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(20.dp),
                // 2. Hapus padding di Button agar Box bisa memenuhi seluruh area melengkung
                contentPadding = PaddingValues(0.dp)
            ) {
                // 3. Bungkus teks dengan Box untuk memberikan background gradient
                Box(
                    modifier = Modifier
                        .background(brush = redGradientBrush)
                        // 4. Pindahkan padding ke sini agar ukuran tombol tetap sama seperti sebelumnya
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Mulai Sekarang",
                        fontFamily = poppinsFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Image(
            painter = painterResource(id = R.drawable.hero_img),
            contentDescription = "Hero Illustration",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .height(130.dp)
                .padding(end = 8.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun SectionTitle(redText: String, blackText: String) {
    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    Text(
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(brush = redGradientBrush)) { append(redText) }
            withStyle(style = SpanStyle(color = Color.Black)) { append(blackText) }
        },
        fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp
    )
}

// 1. Buat Data Class untuk menampung data (Judul, Deskripsi, dan ID Gambar)
data class CategoryItem(val title: String, val description: String, val imageRes: Int, val type: String)

@Composable
fun CategoryList(navController: NavController) {
    val categories = listOf(
        CategoryItem("Beasiswa Pemerintah", "KIP-Kuliah, Beasiswa Unggulan, Beasiswa ADik", R.drawable.img_pemerintah, "Pemerintah"),
        CategoryItem("Beasiswa Swasta/Yayasan", "Beasiswa BCA, Beasiswa Tanoto Foundation, Djarum Beasiswa Plus", R.drawable.img_swasta, "Swasta"),
        CategoryItem("Beasiswa Kampus", "Jalur Prestasi Rapor, Jalur Influencer/Content Creator, Jalur Hafiz Quran", R.drawable.img_kampus, "Kampus")
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        categories.forEach { category ->
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    // 3. TAMBAHKAN Aksi Clickable di sini!
                    .clickable { navController.navigate("scholarship_list/${category.type}") },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, PrimaryRed),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
            ) {
                // 3. Gunakan Row untuk menata elemen secara horizontal (kiri-kanan)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically // Pusatkan gambar dan teks secara vertikal
                ) {
                    // 4. Bungkus teks di dalam Column dan beri weight(1f)
                    // weight(1f) berfungsi agar teks mengambil sisa ruang kosong dan tidak mendorong gambar keluar layar
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = category.title,
                            fontFamily = poppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp, // Sedikit diperbesar agar mirip desain
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = category.description,
                            fontFamily = poppinsFontFamily,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            lineHeight = 18.sp // Tambahkan jarak antar baris agar lebih rapi
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp)) // Jarak antara teks dan gambar

                    // 5. Tambahkan komponen Image di sebelah kanan
                    Image(
                        painter = painterResource(id = category.imageRes),
                        contentDescription = category.title,
                        modifier = Modifier.size(80.dp), // Sesuaikan ukuran gambar dengan kebutuhanmu
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}

@Composable
fun TipsAndTricksCarousel(navController: NavController) {
    val articleList = remember { mutableStateListOf<Article>() }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.Dispatchers.IO.invoke {
            try {
                val response = RetrofitClient.api.getSemuaArtikel()
                if (response.isSuccessful && response.body()?.status == "success") {
                    val data = response.body()?.data
                    if (data != null) {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            articleList.clear()
                            articleList.addAll(data)
                        }
                    }
                }
            } catch (e: Exception) { /* Handle error */ }
        }
    }

    if (articleList.isNotEmpty()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(articleList) { article ->
                OutlinedCard(
                    modifier = Modifier
                        .width(200.dp)
                        .height(140.dp)
                        .clickable { navController.navigate("article_detail/${article.id}") },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, PrimaryRed),
                    colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = article.imageUrl, contentDescription = "Banner Artikel", contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(80.dp).background(Color.LightGray),
                            placeholder = painterResource(id = R.drawable.onboarding_1), error = painterResource(id = R.drawable.onboarding_1)
                        )
                        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(article.title, fontFamily = poppinsFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, color = Color.Black, maxLines = 2)
                        }
                    }
                }
            }
        }
    } else {
        Text("Belum ada tips & trik terbaru.", fontFamily = poppinsFontFamily, color = Color.Gray, modifier = Modifier.fillMaxWidth().padding(16.dp), textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TestimonialCarousel() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val testimonialList = remember { mutableStateListOf<Testimonial>() }
    var showDialog by remember { mutableStateOf(false) }
    var inputKomentar by remember { mutableStateOf("") }
    var inputRating by remember { mutableStateOf(5) }
    var isSubmitting by remember { mutableStateOf(false) }
    var testimonialToDelete by remember { mutableStateOf<Testimonial?>(null) }

    val isGuest = RetrofitClient.authToken == null

    // State lokal untuk menampung data user
    var myUid by remember { mutableStateOf("") }
    var myName by remember { mutableStateOf("Pengguna") }
    var myAvatar by remember { mutableStateOf<Int?>(null) }
    var myAvatarUrl by remember { mutableStateOf<String?>(null) } // TAMBAHAN: Untuk URL Google
    var isAdmin by remember { mutableStateOf(false) }

    // Ambil semua testimoni
    LaunchedEffect(Unit) {
        kotlinx.coroutines.Dispatchers.IO.invoke {
            try {
                val response = RetrofitClient.api.getSemuaTestimoni()
                if (response.isSuccessful && response.body()?.status == "success") {
                    val data = response.body()?.data
                    if (data != null) {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            testimonialList.clear()
                            testimonialList.addAll(data)
                        }
                    }
                }
            } catch (e: Exception) { }
        }
    }

    // Ambil data profil user jika bukan tamu
    LaunchedEffect(isGuest) {
        if (!isGuest) {
            kotlinx.coroutines.Dispatchers.IO.invoke {
                try {
                    val meRes = RetrofitClient.api.getMe()
                    if (meRes.isSuccessful && meRes.body()?.status == "success") {
                        val user = meRes.body()?.data
                        if (user != null) {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                myUid = user.id.toString()
                                myName = user.name
                                myAvatar = user.avatarResId
                                myAvatarUrl = user.avatarUrl // TAMBAHAN: Tangkap URL Google-nya!
                                isAdmin = user.email == "admin@beasiswaku.com"
                            }
                        }
                    }
                } catch (e: Exception) { }
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (testimonialList.isNotEmpty()) {
            val pagerState = rememberPagerState(pageCount = { testimonialList.size })
            val cardShape = RoundedCornerShape(12.dp)

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 72.dp),
                pageSpacing = 16.dp
            ) { page ->
                val testimonial = testimonialList[page]

                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val offsetAbsolute = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)
                val scale = 1f - (offsetAbsolute * 0.15f)
                val blurRadius = offsetAbsolute * 20f

                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            shape = cardShape
                            clip = true
                            if (blurRadius > 0.1f && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                renderEffect = android.graphics.RenderEffect.createBlurEffect(
                                    blurRadius, blurRadius, android.graphics.Shader.TileMode.DECAL
                                ).asComposeRenderEffect()
                            }
                        },
                    shape = cardShape,
                    border = BorderStroke(2.dp, PrimaryRed),
                    colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.padding(12.dp).fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // PERBAIKAN: Prioritaskan photoUrl (Google) daripada avatarResId
                            val avatarModel: Any = testimonial.photoUrl ?: testimonial.avatarResId ?: R.drawable.onboarding_1
                            AsyncImage(
                                model = avatarModel, contentDescription = "Profile",
                                modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.LightGray),
                                contentScale = ContentScale.Crop,
                                placeholder = painterResource(id = R.drawable.onboarding_1), error = painterResource(id = R.drawable.onboarding_1)
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = testimonial.userName, fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black, maxLines = 1)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "\"${testimonial.text}\"", fontFamily = poppinsFontFamily, fontSize = 11.sp, textAlign = TextAlign.Center, color = Color.DarkGray, maxLines = 3)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(text = "⭐".repeat(testimonial.rating), fontSize = 16.sp)
                        }

                        if (!isGuest && (testimonial.uid == myUid || isAdmin)) {
                            IconButton(
                                onClick = { testimonialToDelete = testimonial },
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(28.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus Testimoni", tint = PrimaryRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        } else {
            Text("Belum ada testimoni. Jadilah yang pertama!", fontFamily = poppinsFontFamily, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                if (isGuest) {
                    Toast.makeText(context, "Login dulu yuk untuk memberikan ulasan!", Toast.LENGTH_SHORT).show()
                } else {
                    showDialog = true
                }
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryRed),
            border = BorderStroke(1.dp, PrimaryRed)
        ) {
            Text("Tulis Pengalamanmu", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold)
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Ulas Beasiswaku", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Berapa bintang untuk aplikasi ini?", fontSize = 12.sp)
                    Row(modifier = Modifier.padding(vertical = 8.dp)) {
                        for (i in 1..5) {
                            Text(
                                text = "⭐", fontSize = 24.sp,
                                modifier = Modifier.padding(4.dp).alpha(if (i <= inputRating) 1f else 0.3f).clickable { inputRating = i }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = inputKomentar, onValueChange = { inputKomentar = it },
                        label = { Text("Komentar kamu...") }, modifier = Modifier.fillMaxWidth().height(100.dp), shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputKomentar.isNotBlank()) {
                            isSubmitting = true

                            val testData = Testimonial(
                                id = "",
                                uid = myUid,
                                userName = myName,
                                text = inputKomentar,
                                rating = inputRating,
                                photoUrl = myAvatarUrl, // PERBAIKAN: Kirim URL Google ke Database Laravel!
                                avatarResId = myAvatar
                            )

                            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                try {
                                    val response = RetrofitClient.api.tambahTestimoni(testData)
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        isSubmitting = false
                                        if (response.isSuccessful) {
                                            showDialog = false
                                            inputKomentar = ""
                                            inputRating = 5
                                            Toast.makeText(context, "Terima kasih atas ulasannya!", Toast.LENGTH_SHORT).show()
                                            response.body()?.data?.let { newTestimoni ->
                                                testimonialList.add(0, newTestimoni)
                                            }
                                        } else {
                                            Toast.makeText(context, "Gagal mengirim ulasan", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                } catch (e: Exception) {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        isSubmitting = false
                                        Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    enabled = !isSubmitting
                ) { Text("Kirim", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal", color = Color.Gray) } }
        )
    }

    if (testimonialToDelete != null) {
        AlertDialog(
            onDismissRequest = { testimonialToDelete = null },
            title = { Text("Hapus Ulasan?", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("Apakah kamu yakin ingin menghapus ulasan ini secara permanen?", fontFamily = poppinsFontFamily, fontSize = 14.sp) },
            confirmButton = {
                TextButton(onClick = {
                    val id = testimonialToDelete?.id ?: return@TextButton
                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.api.hapusTestimoni(id)
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Ulasan dihapus", Toast.LENGTH_SHORT).show()
                                    testimonialList.removeAll { it.id == id }
                                } else {
                                    Toast.makeText(context, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                                }
                                testimonialToDelete = null
                            }
                        } catch (e: Exception) {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                                testimonialToDelete = null
                            }
                        }
                    }
                }) { Text("Ya, Hapus", color = PrimaryRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { testimonialToDelete = null }) { Text("Batal", color = Color.Gray) } }
        )
    }
}

@Composable
fun TrendingScholarshipsCarousel(navController: NavController) {
    val context = LocalContext.current
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    val trendingList = remember { mutableStateListOf<Scholarship>() }
    var isLoading by remember { mutableStateOf(true) }

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.Dispatchers.IO.invoke {
            try {
                // MEMANGGIL ENDPOINT BARU: GET /api/beasiswa/popular
                val response = RetrofitClient.api.getPopularBeasiswa()

                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val data = response.body()?.data
                        if (data != null) {
                            trendingList.clear()
                            trendingList.addAll(data)
                        }
                    } else {
                        Toast.makeText(context, "Gagal memuat beasiswa populer", Toast.LENGTH_SHORT).show()
                    }
                    isLoading = false
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    isLoading = false
                    // Silently fail if network error so it doesn't annoy the user
                }
            }
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryRed)
        }
    } else if (trendingList.isNotEmpty()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(trendingList) { scholarship ->
                OutlinedCard(
                    modifier = Modifier
                        .width(260.dp) // Sedikit lebih lebar dari kartu Tips
                        .clickable {
                            // Asumsikan ada rute untuk melihat detail beasiswa,
                            // Atau bisa gunakan URI Handler untuk buka linkUrl-nya
                            try {
                                uriHandler.openUri(scholarship.linkUrl)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Link tidak valid", Toast.LENGTH_SHORT).show()
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, PrimaryRed),
                    colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box {
                            AsyncImage(
                                model = scholarship.imageUrl,
                                contentDescription = "Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(100.dp).background(Color(0xFFF0F0F0)),
                                placeholder = painterResource(id = R.drawable.onboarding_1),
                                error = painterResource(id = R.drawable.onboarding_1)
                            )
                            // Badge Popular
                            Surface(
                                shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                                color = PrimaryRed,
                                modifier = Modifier.align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = "🔥 Populer",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = scholarship.title,
                                fontFamily = poppinsFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = scholarship.category,
                                fontFamily = poppinsFontFamily,
                                fontSize = 11.sp,
                                color = PrimaryRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    } else {
        Text(
            text = "Belum ada beasiswa yang trending saat ini.",
            fontFamily = poppinsFontFamily,
            color = Color.Gray,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    BeasiswaKuJetpackTheme {
        HomeScreen(navController = rememberNavController())
    }
}