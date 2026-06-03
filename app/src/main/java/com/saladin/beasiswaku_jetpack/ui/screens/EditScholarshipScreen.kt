package com.saladin.beasiswaku_jetpack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScholarshipScreen(navController: NavController, scholarshipId: String) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dateRange by remember { mutableStateOf("") }
    var linkUrl by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val categories = listOf("Pemerintah", "Swasta", "Kampus")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    // --- MENGAMBIL DATA LAMA DARI LARAVEL SAAT HALAMAN DIBUKA ---
    LaunchedEffect(scholarshipId) {
        kotlinx.coroutines.Dispatchers.IO.invoke {
            try {
                // Tembak API untuk mengambil 1 beasiswa spesifik
                val response = RetrofitClient.api.getDetailBeasiswa(scholarshipId)

                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val data = response.body()?.data
                        if (data != null) {
                            // Masukkan data dari MySQL ke dalam kolom-kolom teks form
                            title = data.title
                            description = data.description
                            dateRange = data.date
                            linkUrl = data.linkUrl ?: ""
                            imageUrl = data.imageUrl ?: ""

                            if (categories.contains(data.category)) {
                                selectedCategory = data.category
                            }
                        }
                    } else {
                        Toast.makeText(context, "Gagal mengambil data", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    Toast.makeText(context, "Error Jaringan: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Beasiswa", fontFamily = poppinsFontFamily) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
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

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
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
                        // KODE BARU: MENGIRIM PERUBAHAN KE LARAVEL
                        // ==========================================
                        val beasiswaUpdate = Scholarship(
                            id = scholarshipId, // Pastikan Data Class kamu sudah mensupport id string/integer
                            title = title,
                            category = selectedCategory,
                            description = description,
                            date = dateRange,
                            imageUrl = imageUrl,
                            linkUrl = linkUrl
                        )

                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val response = RetrofitClient.api.updateBeasiswa(scholarshipId, beasiswaUpdate)

                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    if (response.isSuccessful) {
                                        isLoading = false
                                        Toast.makeText(context, "Perubahan berhasil disimpan ke MySQL!", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    } else {
                                        isLoading = false
                                        android.util.Log.e("API_ERROR", "Gagal Edit: ${response.errorBody()?.string()}")
                                        Toast.makeText(context, "Gagal memperbarui data", Toast.LENGTH_SHORT).show()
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
                if (isLoading) CircularProgressIndicator(color = Color.White) else Text("Simpan Perubahan", fontFamily = poppinsFontFamily)
            }
        }
    }
}