package com.saladin.beasiswaku_jetpack.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// IMPORT GOOGLE SIGN IN
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

import com.saladin.beasiswaku_jetpack.R
import com.saladin.beasiswaku_jetpack.ui.theme.BeasiswaKuJetpackTheme

// IMPORT RETROFIT & BRANKAS TOKEN
import com.saladin.beasiswaku_jetpack.data.AuthPreferences
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.invoke

@Composable
fun SignUpScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToSignIn: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val authPrefs = remember { AuthPreferences(context) }

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    var isLoading by remember { mutableStateOf(false) }

    // ==========================================
    // --- 1. SETUP GOOGLE SIGN IN CLIENT ---
    // ==========================================
    val webClientId = "932974350742-i1qrugnagqqjituif3tan9dur4u2d7m1.apps.googleusercontent.com"

    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(webClientId)
        .requestEmail()
        .build()

    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    // ==========================================
    // --- 2. SETUP LAUNCHER PENANGKAP GOOGLE ---
    // ==========================================
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            val idToken = account.idToken

            if (idToken != null) {
                isLoading = true

                coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val response = RetrofitClient.api.googleLogin(mapOf("id_token" to idToken))

                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            isLoading = false
                            if (response.isSuccessful && response.body()?.status == "success") {
                                val token = response.body()?.token

                                if (token != null) {
                                    authPrefs.saveToken(token)
                                    RetrofitClient.authToken = token
                                    Toast.makeText(context, "Pendaftaran Google Berhasil!", Toast.LENGTH_SHORT).show()
                                    onNavigateToHome()
                                }
                            } else {
                                Toast.makeText(context, "Gagal verifikasi di server", Toast.LENGTH_SHORT).show()
                                Log.e("GOOGLE_AUTH", "Laravel Menolak: ${response.errorBody()?.string()}")
                            }
                        }
                    } catch (e: Exception) {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            isLoading = false
                            Toast.makeText(context, "Error Jaringan saat menghubungi server", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(context, "Token Google tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        } catch (e: ApiException) {
            Toast.makeText(context, "Pendaftaran Google dibatalkan: ${e.statusCode}", Toast.LENGTH_LONG).show()
            Log.e("GOOGLE_AUTH", "ApiException status code: ${e.statusCode}", e)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Image(
            painter = painterResource(id = R.drawable.header_motif),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(100.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(120.dp))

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
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Buat akunmu dalam hitungan detik dan\nmulai raih beasiswa impianmu",
                fontFamily = poppinsFontFamily,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(24.dp))

            AuthTextField(value = email, onValueChange = { email = it }, placeholder = "E-mail", icon = Icons.Outlined.Email)
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(value = username, onValueChange = { username = it }, placeholder = "Username", icon = Icons.Outlined.Person)
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(value = password, onValueChange = { password = it }, placeholder = "Password", icon = Icons.Outlined.Lock, isPassword = true)
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, placeholder = "Confirm Password", icon = Icons.Outlined.Lock, isPassword = true)

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (email.isBlank() || username.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
                        Toast.makeText(context, "Harap isi semua data!", Toast.LENGTH_SHORT).show()
                    } else if (password != confirmPassword) {
                        Toast.makeText(context, "Password tidak cocok!", Toast.LENGTH_SHORT).show()
                    } else if (password.length < 6) {
                        Toast.makeText(context, "Password minimal 6 karakter!", Toast.LENGTH_SHORT).show()
                    } else {
                        isLoading = true
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val requestData = mapOf("name" to username, "email" to email, "password" to password)
                                val response = RetrofitClient.api.register(requestData)

                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    isLoading = false
                                    if (response.isSuccessful && response.body()?.status == "success") {
                                        val token = response.body()?.token
                                        if (token != null) {
                                            authPrefs.saveToken(token)
                                            RetrofitClient.authToken = token
                                            Toast.makeText(context, "Akun berhasil dibuat!", Toast.LENGTH_SHORT).show()
                                            onNavigateToHome()
                                        }
                                    } else {
                                        Toast.makeText(context, "Pendaftaran gagal! Email mungkin sudah digunakan.", Toast.LENGTH_LONG).show()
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                // 1. Matikan warna background default (baik saat aktif maupun loading/disabled)
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                // 2. Hapus padding agar Box bisa memenuhi seluruh area Button
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(brush = redGradientBrush), // Pastikan 'redGradientBrush' sudah dideklarasikan di file ini
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(text = "Sign Up", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold)
                    }
                }

            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = TextFieldPink, thickness = 2.dp)
                Text(text = " or ", fontFamily = poppinsFontFamily, color = PrimaryRed, modifier = Modifier.padding(horizontal = 8.dp))
                HorizontalDivider(modifier = Modifier.weight(1f), color = TextFieldPink, thickness = 2.dp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { launcher.launch(googleSignInClient.signInIntent) },
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(12.dp),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = "Sign up with Google",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
                Text(text = "Already have an account? ", fontFamily = poppinsFontFamily, fontSize = 12.sp, color = Color.Gray)
                TextButton(onClick = onNavigateToSignIn, contentPadding = PaddingValues(0.dp)) {
                    Text(text = "Sign In", fontFamily = poppinsFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryRed)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpPreview() {
    BeasiswaKuJetpackTheme { SignUpScreen({}, {}) }
}