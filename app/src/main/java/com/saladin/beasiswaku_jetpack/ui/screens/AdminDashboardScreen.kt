package com.saladin.beasiswaku_jetpack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.List // <--- Import icon baru
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AdminDashboardScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val adminEmail = auth.currentUser?.email ?: "Admin"

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF9F9F9)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(text = "Dashboard Admin", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = PrimaryRed)
        Text(text = "Login sebagai: $adminEmail", fontFamily = poppinsFontFamily, fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(48.dp))

        // Tombol 1: Tambah Beasiswa
        Button(
            onClick = { navController.navigate("add_scholarship") }, // Navigasi ke halaman form tambah
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Outlined.AddCircleOutline, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Tambah List Beasiswa", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ==========================================
        // --- TOMBOL BARU: TAMBAH ARTIKEL ---
        // ==========================================
        Button(
            onClick = { navController.navigate("add_article") }, // Rute navigasi baru
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Outlined.EditNote, contentDescription = null, tint = Color.White) // Gunakan icon EditNote atau sejenisnya
            Spacer(modifier = Modifier.width(12.dp))
            Text("Tambah Artikel Tips & Trik", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold)
        }
        // ==========================================

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("article_management") },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            border = BorderStroke(1.dp, PrimaryRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.List, contentDescription = null, tint = PrimaryRed)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Lihat & Kelola Artikel", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryRed   )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ==========================================
        // --- TAMBAHAN BARU: TOMBOL LIHAT LIST ---
        // ==========================================
        Button(
            onClick = { navController.navigate("scholarship_list") }, // Navigasi ke halaman list beasiswa
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            border = BorderStroke(1.dp, PrimaryRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Outlined.List, contentDescription = null, tint = PrimaryRed)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Lihat & Hapus Beasiswa", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryRed)
        }
        // ==========================================

        Spacer(modifier = Modifier.height(16.dp))

        // Tombol 3: Kirim Notifikasi
        Button(
            onClick = { /* TODO: Buka form notifikasi */ },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            border = BorderStroke(1.dp, PrimaryRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = PrimaryRed)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Kirim Notifikasi Terkini", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryRed)
        }

        Spacer(modifier = Modifier.weight(1f))

        // Tombol Logout Admin
        OutlinedButton(
            onClick = {
                auth.signOut()
                navController.navigate("signin") { popUpTo(0) { inclusive = true } }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Icon(Icons.AutoMirrored.Outlined.ExitToApp, contentDescription = null, tint = Color.DarkGray)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out", fontFamily = poppinsFontFamily, color = Color.DarkGray, fontWeight = FontWeight.Bold)
        }
    }
}