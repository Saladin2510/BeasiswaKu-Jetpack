package com.saladin.beasiswaku_jetpack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.FirebaseApp
import com.saladin.beasiswaku_jetpack.navigation.AppNavigation
import com.saladin.beasiswaku_jetpack.ui.theme.BeasiswaKuJetpackTheme // Sesuaikan dengan nama theme bawaan project-mu

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- TAMBAHKAN BARIS INI UNTUK MENYALAKAN FIREBASE ---
        FirebaseApp.initializeApp(this)
        // ------------------------------------------------------

        setContent {
            val context = LocalContext.current

            // 1. Meminta Izin Notifikasi untuk Android 13 (Tiramisu) ke atas
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                    contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    if (isGranted) android.util.Log.d("FCM", "Izin diberikan")
                }

                LaunchedEffect(Unit) {
                    if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            // 2. Mengambil Token FCM HP Kamu
            LaunchedEffect(Unit) {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val token = task.result
                        // Kita print token-nya ke Logcat agar bisa di-copy
                        android.util.Log.d("FCM_TOKEN_SAYA", "TOKEN: $token")
                    }
                }
            }

            // ==========================================
            // 3. KODE BARU: BERLANGGANAN TOPIK PENGUMUMAN
            // ==========================================
            LaunchedEffect(Unit) {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("pengumuman")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            android.util.Log.d("FCM_TOPIC", "Berhasil langganan topik pengumuman")
                        } else {
                            android.util.Log.e("FCM_TOPIC", "Gagal langganan topik")
                        }
                    }
            }
            // ==========================================

            BeasiswaKuJetpackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    // UBAH BARIS INI: Paksa warna background menjadi putih
                    color = Color.White
                ) {
                    AppNavigation()
                }
            }
        }
    }
}