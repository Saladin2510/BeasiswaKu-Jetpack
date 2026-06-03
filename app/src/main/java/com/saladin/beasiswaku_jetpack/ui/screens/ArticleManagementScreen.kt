package com.saladin.beasiswaku_jetpack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.saladin.beasiswaku_jetpack.data.Article
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleManagementScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope() // PENGGANTI FIREBASE
    val articleList = remember { mutableStateListOf<Article>() }
    var articleToDelete by remember { mutableStateOf<Article?>(null) }

    // ==========================================
    // 1. MENGAMBIL DATA DARI LARAVEL (READ)
    // ==========================================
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
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    Toast.makeText(context, "Gagal memuat artikel", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Artikel", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = PrimaryRed)
                    }
                }
            )
        },
        containerColor = Color.White
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(articleList) { article ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.LightGray)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = article.imageUrl,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = article.title, modifier = Modifier.weight(1f), fontSize = 14.sp, fontFamily = poppinsFontFamily, maxLines = 2)

                        // Tombol Aksi
                        IconButton(onClick = { navController.navigate("edit_article/${article.id}") }) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF1976D2))
                        }
                        IconButton(onClick = { articleToDelete = article }) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = PrimaryRed)
                        }
                    }
                }
            }
        }

        // ==========================================
        // 2. MENGHAPUS DATA KE LARAVEL (DELETE)
        // ==========================================
        if (articleToDelete != null) {
            AlertDialog(
                onDismissRequest = { articleToDelete = null },
                title = { Text("Hapus Artikel?", fontWeight = FontWeight.Bold, fontFamily = poppinsFontFamily) },
                text = { Text("Yakin ingin menghapus '${articleToDelete?.title}'?", fontFamily = poppinsFontFamily) },
                confirmButton = {
                    TextButton(onClick = {
                        val id = articleToDelete?.id ?: return@TextButton

                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val response = RetrofitClient.api.hapusArtikel(id)

                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    if (response.isSuccessful) {
                                        Toast.makeText(context, "Artikel Terhapus", Toast.LENGTH_SHORT).show()
                                        articleList.removeAll { it.id == id } // Langsung hapus dari layar
                                    } else {
                                        Toast.makeText(context, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                                    }
                                    articleToDelete = null // Tutup pop-up
                                }
                            } catch (e: Exception) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                                    articleToDelete = null
                                }
                            }
                        }
                    }) { Text("Hapus", color = PrimaryRed, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { articleToDelete = null }) { Text("Batal", color = Color.Gray) } }
            )
        }
    }
}