package com.saladin.beasiswaku_jetpack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient

import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScholarshipScreen(navController: NavController) {
    val context = LocalContext.current
    // Tambahkan ini untuk menjalankan pemanggilan API Laravel
    val coroutineScope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dateRange by remember { mutableStateOf("") }
    var linkUrl by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // --- STATE UNTUK DROPDOWN KATEGORI ---
    val categories = listOf("Pemerintah", "Swasta", "Kampus")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Beasiswa", fontFamily = poppinsFontFamily) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        // Menggunakan ikon AutoMirrored agar peringatan kuning hilang
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Beasiswa") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))

            // --- DROPDOWN PILIH KATEGORI ---
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true, // Supaya Admin tidak mengetik manual
                    label = { Text("Kategori Beasiswa") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(text = category, fontFamily = poppinsFontFamily) },
                            onClick = {
                                selectedCategory = category
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = dateRange, onValueChange = { dateRange = it }, label = { Text("Periode (Cth: 2 Mei - 8 Mei)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Link Gambar Poster (URL)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = linkUrl, onValueChange = { linkUrl = it }, label = { Text("Link Website Resmi (URL)") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (title.isBlank() || description.isBlank() || imageUrl.isBlank()) {
                        Toast.makeText(context, "Harap lengkapi semua data!", Toast.LENGTH_SHORT).show()
                    } else {
                        isLoading = true
                        // ==========================================
                        // KODE BARU: MENGIRIM DATA KE LARAVEL
                        // ==========================================
                        // 1. Bungkus data inputan Admin ke dalam Data Class Scholarship
                        val beasiswaBaru = Scholarship(
                            id = "",
                            title = title,
                            category = selectedCategory, // Pakai kategori dari dropdown
                            description = description,
                            date = dateRange,
                            imageUrl = imageUrl,
                            linkUrl = linkUrl
                        )

                        // 2. Jalankan proses tembak API di latar belakang menggunakan Coroutine
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val response = RetrofitClient.api.tambahBeasiswa(beasiswaBaru)

                                // Kembali ke thread UI untuk menampilkan Toast dan pindah halaman
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    if (response.isSuccessful) {
                                        isLoading = false
                                        Toast.makeText(context, "Berhasil dipublikasikan ke MySQL!", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    } else {
                                        isLoading = false
                                        android.util.Log.e("API_ERROR", "Gagal Simpan: ${response.errorBody()?.string()}")
                                        Toast.makeText(context, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } catch (e: Exception) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    isLoading = false
                                    android.util.Log.e("API_ERROR", "Error Jaringan: ${e.message}")
                                    Toast.makeText(context, "Terjadi kesalahan jaringan", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        // ==========================================
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White) else Text("Posting Sekarang", fontFamily = poppinsFontFamily)
            }
        }
    }
}
