package com.saladin.beasiswaku_jetpack.ui.screens // Sesuaikan package ini dengan struktur foldermu!

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.saladin.beasiswaku_jetpack.R
import kotlinx.coroutines.launch

@Composable
fun AboutUsScreen(navController: NavController) {
    val primaryRed = Color(0xFFD32F2F)
    val lightRed = Color(0xFFEF9A9A)
    val scrollState = rememberScrollState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val isGuest = false // Dummy sementara, ganti dengan logika aslimu

    var userName by remember { mutableStateOf(if (isGuest) "Tamu" else "Memuat...") }
    var displayEmail by remember { mutableStateOf(if (isGuest) "Masuk untuk simpan beasiswa" else "Memuat...") }
    var userAvatarUrl by remember { mutableStateOf<String?>(null) }
    var userAvatarRes by remember { mutableStateOf<Int?>(R.drawable.onboarding_1) }

    val redGradientBrush = remember {
        Brush.linearGradient(colors = listOf(Color(0xFFD03939), Color(0xFF6A1D1D)))
    }

    LaunchedEffect(drawerState.isOpen) {
        if (!isGuest && drawerState.isOpen) {
            // Tempat memanggil API getMe()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.White, modifier = Modifier.width(280.dp)) {
                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(brush = redGradientBrush)) { append("Beasisw") }
                        withStyle(style = SpanStyle(color = Color.Black)) { append("aku") }
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray)

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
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
                        Text(text = userName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black, maxLines = 1)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = displayEmail, fontSize = 10.sp, color = Color.Gray, maxLines = 1)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray)
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Profil Saya", fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        if (isGuest) Toast.makeText(context, "Login dulu yuk!", Toast.LENGTH_SHORT).show()
                        else navController.navigate("profile")
                    },
                    icon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Beasiswa Tersimpan", fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        if (isGuest) Toast.makeText(context, "Login dulu yuk!", Toast.LENGTH_SHORT).show()
                        else navController.navigate("saved_scholarships")
                    },
                    icon = { Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Tentang Kami", fontWeight = FontWeight.SemiBold) },
                    selected = true,
                    onClick = { coroutineScope.launch { drawerState.close() } },
                    icon = { Icon(Icons.Outlined.Info, contentDescription = null, tint = Color.DarkGray) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray)

                NavigationDrawerItem(
                    label = { Text("Log Out", fontWeight = FontWeight.Bold, color = primaryRed) },
                    selected = false,
                    onClick = { /* Logika Logout */ },
                    icon = { Icon(Icons.AutoMirrored.Outlined.ExitToApp, contentDescription = null, tint = primaryRed) },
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
            // HEADER DENGAN MOTIF & TOMBOL BACK
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.header_motif),
                    contentDescription = "Background Pattern",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(86.dp)
                )

                // MEMANGGIL LIST HEADER (Back di kiri, Menu di kanan)
                ListHeader(
                    onBackClick = { navController.navigateUp() },
                    onMenuClick = { coroutineScope.launch { drawerState.open() } }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, primaryRed),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.Black)) { append("Tujuan & ") }
                                withStyle(SpanStyle(color = primaryRed)) { append("Manfaat") }
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Platform informasi beasiswa akurat yang menyediakan daftar program dalam dan luar negeri, panduan pendaftaran, hingga tips seleksi. Kami hadir untuk membantu pelajar dan mahasiswa memaksimalkan peluang pendidikan melalui akses informasi yang jelas dan terintegrasi.",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            lineHeight = 16.sp,
                            textAlign = TextAlign.Justify
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.Black)) { append("Anggota ") }
                        withStyle(SpanStyle(color = primaryRed)) { append("Tim") }
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamMemberCard(role = "Database", name = "Rizky", imageRes = R.drawable.foto_1, redColor = primaryRed, lightRed = lightRed)
                    TeamMemberCard(role = "Database", name = "Erlano", imageRes = R.drawable.foto_2, redColor = primaryRed, lightRed = lightRed)
                }

                Spacer(modifier = Modifier.height(16.dp))

                TeamMemberCard(role = "API / BE", name = "Saladin", imageRes = R.drawable.foto_3, redColor = primaryRed, lightRed = lightRed)

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamMemberCard(role = "Design", name = "Kamila", imageRes = R.drawable.foto_4, redColor = primaryRed, lightRed = lightRed)
                    TeamMemberCard(role = "Design", name = "Mischa", imageRes = R.drawable.foto_5, redColor = primaryRed, lightRed = lightRed)
                }
            }
        }
    }
}

@Composable
fun TeamMemberCard(role: String, name: String, imageRes: Int, redColor: Color, lightRed: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(130.dp)
    ) {
        Box(
            modifier = Modifier
                .width(115.dp)
                .height(145.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(colors = listOf(Color.White, lightRed.copy(alpha = 0.4f), redColor.copy(alpha = 0.9f))))
                .border(width = 1.dp, color = lightRed.copy(alpha = 0.5f), shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, lightRed.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = "Foto $name",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = role.uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, redColor),
            color = Color.White,
            modifier = Modifier.offset(y = (-16).dp).width(110.dp).height(28.dp),
            shadowElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}

