package com.saladin.beasiswaku_jetpack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

// IMPORT YANG DIBUTUHKAN UNTUK LARAVEL
import com.saladin.beasiswaku_jetpack.data.Article // Sesuaikan dengan folder tempat ArticleResponse-mu berada
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.invoke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditArticleScreen(navController: NavController, articleId: String) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope() // PENGGANTI FIREBASE

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // ==========================================
    // 1. MENGAMBIL DATA LAMA DARI LARAVEL
    // ==========================================
    LaunchedEffect(articleId) {
        kotlinx.coroutines.Dispatchers.IO.invoke {
            try {
                // Tembak API untuk ambil detail 1 artikel
                val response = RetrofitClient.api.getDetailArtikel(articleId)

                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val data = response.body()?.data
                        if (data != null) {
                            title = data.title
                            content = data.content
                            imageUrl = data.imageUrl
                        }
                    } else {
                        Toast.makeText(context, "Gagal memuat artikel", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Artikel", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = PrimaryRed)
                    }
                }
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("URL Gambar") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Isi Konten") }, modifier = Modifier.fillMaxWidth().height(250.dp))
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (title.isBlank() || content.isBlank() || imageUrl.isBlank()) {
                        Toast.makeText(context, "Data tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    } else {
                        isLoading = true

                        // ==========================================
                        // 2. MENGIRIM PERUBAHAN KE LARAVEL
                        // ==========================================
                        val updatedArticle = Article(
                            id = articleId,
                            title = title,
                            content = content,
                            imageUrl = imageUrl
                        )

                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val response = RetrofitClient.api.updateArtikel(articleId, updatedArticle)

                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    isLoading = false
                                    if (response.isSuccessful) {
                                        Toast.makeText(context, "Artikel berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    } else {
                                        Toast.makeText(context, "Gagal menyimpan perubahan", Toast.LENGTH_SHORT).show()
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
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White) else Text("Simpan Perubahan", fontFamily = poppinsFontFamily, color = Color.White)
            }
        }
    }
}