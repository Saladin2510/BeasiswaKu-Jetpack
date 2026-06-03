package com.saladin.beasiswaku_jetpack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage

// IMPORT BARU UNTUK RETROFIT & MARKDOWN PLUGIN
import com.saladin.beasiswaku_jetpack.R
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.invoke
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(navController: NavController, articleId: String) {
    val context = LocalContext.current

    var title by remember { mutableStateOf("Memuat...") }
    var content by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    var author by remember { mutableStateOf("Admin Beasiswaku") }
    var dateText by remember { mutableStateOf("Baru saja") }

    // ==========================================
    // MENGAMBIL DATA DETAIL DARI LARAVEL
    // ==========================================
    LaunchedEffect(articleId) {
        kotlinx.coroutines.Dispatchers.IO.invoke {
            try {
                val response = RetrofitClient.api.getDetailArtikel(articleId)

                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val data = response.body()?.data
                        if (data != null) {
                            title = data.title
                            content = data.content
                            imageUrl = data.imageUrl ?: ""
                        }
                    } else {
                        title = "Artikel tidak ditemukan"
                        Toast.makeText(context, "Gagal memuat artikel", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    title = "Terjadi Kesalahan Jaringan"
                    Toast.makeText(context, "Error Jaringan: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tips & Trik", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = PrimaryRed)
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
                .verticalScroll(rememberScrollState())
        ) {
            // Banner Gambar Besar
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(20.dp)) {
                // Judul Artikel
                Text(
                    text = title,
                    fontFamily = poppinsFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Info Penulis dan Tanggal
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Surface(
                        color = PrimaryRed.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = author,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 10.sp,
                            fontFamily = poppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryRed
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = dateText,
                        fontSize = 10.sp,
                        fontFamily = poppinsFontFamily,
                        color = Color.Gray
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp), thickness = 1.dp, color = Color(0xFFF0F0F0))

                // ==========================================
                // PLUGIN MARKDOWN: MERENDER HEADING & LIST
                // ==========================================
                MarkdownText(
                    markdown = content,
                    fontResource = R.font.poppins_regular, // Menggunakan font bawaanmu
                    style = androidx.compose.ui.text.TextStyle(
                        color = Color.DarkGray,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Justify
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}