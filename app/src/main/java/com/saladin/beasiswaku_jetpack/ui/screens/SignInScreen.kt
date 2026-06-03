package com.saladin.beasiswaku_jetpack.ui.screens

import android.content.Context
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// IMPORT GOOGLE SIGN IN
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

// IMPORT PROJECT KAMU
import com.saladin.beasiswaku_jetpack.R
import com.saladin.beasiswaku_jetpack.ui.theme.BeasiswaKuJetpackTheme
import com.saladin.beasiswaku_jetpack.data.AuthPreferences
import com.saladin.beasiswaku_jetpack.data.api.RetrofitClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.invoke

val TextFieldPink = Color(0xFFFCE4E4)

@Composable
fun SignInScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE)

    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var isSendingResetLink by remember { mutableStateOf(false) }

    // Panggil Brankas Token kita
    val authPrefs = remember { AuthPreferences(context) }
    val coroutineScope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val redGradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFD03939), // 0%
                Color(0xFF6A1D1D)  // 100%
            )
        )
    }

    LaunchedEffect(Unit) {
        email = sharedPreferences.getString("saved_email", "") ?: ""
        rememberMe = sharedPreferences.getBoolean("is_remembered", false)
    }

    // ==========================================
    // --- 1. SETUP GOOGLE SIGN IN CLIENT ---
    // ==========================================
    // PASTIKAN INI ADALAH WEB CLIENT ID DARI FIREBASE CONSOLE KAMU
    val webClientId = "932974350742-i1qrugnagqqjituif3tan9dur4u2d7m1.apps.googleusercontent.com"

    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(webClientId)
        .requestEmail()
        .build()

    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    // ==========================================
    // --- 2. SETUP LAUNCHER PENANGKAP HASIL GOOGLE ---
    // ==========================================
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            val idToken = account.idToken // Ini "KTP Digital" dari Google

            if (idToken != null) {
                isLoading = true

                // Kirim ID Token ke Laravel
                coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val response = RetrofitClient.api.googleLogin(mapOf("id_token" to idToken))

                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            isLoading = false
                            if (response.isSuccessful && response.body()?.status == "success") {
                                val token = response.body()?.token
                                val emailG = response.body()?.data?.email
                                val userRole = response.body()?.data?.role

                                if (token != null) {
                                    authPrefs.saveToken(token)
                                    RetrofitClient.authToken = token

                                    // 2. UBAH LOGIKA IF-NYA
                                    if (userRole == "admin") {
                                        Toast.makeText(context, "Selamat datang, Admin!", Toast.LENGTH_SHORT).show()
                                        onNavigateToAdmin()
                                    } else {
                                        Toast.makeText(context, "Login Google Berhasil!", Toast.LENGTH_SHORT).show()
                                        onNavigateToHome()
                                    }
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
            Toast.makeText(context, "Login Google dibatalkan: ${e.statusCode}", Toast.LENGTH_LONG).show()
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
            Spacer(modifier = Modifier.height(100.dp))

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
                text = "Siap jemput peluang hari ini?\nLogin dulu yuk buat cek info beasiswa terbaru",
                fontFamily = poppinsFontFamily,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(32.dp))

            AuthTextField(value = email, onValueChange = { email = it }, placeholder = "Email", icon = Icons.Outlined.Email)
            Spacer(modifier = Modifier.height(16.dp))
            AuthTextField(value = password, onValueChange = { password = it }, placeholder = "Password", icon = Icons.Outlined.Lock, isPassword = true)

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(checkedColor = PrimaryRed)
                    )
                    Text(text = "Remember me", fontFamily = poppinsFontFamily, fontSize = 11.sp, color = Color.Gray)
                }

                TextButton(
                    onClick = { showForgotPasswordDialog = true }, // Tampilkan dialog
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Lupa Password?",
                        fontFamily = poppinsFontFamily,
                        color = PrimaryRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // =========================================================
            // EKSEKUSI TOMBOL SIGN IN BIASA
            // =========================================================
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Email dan Password tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    } else {
                        isLoading = true
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val response = RetrofitClient.api.login(mapOf("email" to email, "password" to password))

                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    isLoading = false
                                    if (response.isSuccessful && response.body()?.status == "success") {
                                        val token = response.body()?.token

                                        // 1. TAMBAHKAN BARIS INI UNTUK MENGAMBIL ROLE
                                        val userRole = response.body()?.data?.role

                                        if (token != null) {
                                            authPrefs.saveToken(token)
                                            RetrofitClient.authToken = token

                                            val editor = sharedPreferences.edit()
                                            if (rememberMe) {
                                                editor.putString("saved_email", email)
                                                editor.putBoolean("is_remembered", true)
                                            } else {
                                                editor.clear()
                                            }
                                            editor.apply()

                                            // 2. UBAH LOGIKA IF-NYA MENJADI SEPERTI INI
                                            if (userRole == "admin") {
                                                Toast.makeText(context, "Selamat datang, Admin!", Toast.LENGTH_SHORT).show()
                                                onNavigateToAdmin()
                                            } else {
                                                Toast.makeText(context, "Login Berhasil!", Toast.LENGTH_SHORT).show()
                                                onNavigateToHome()
                                            }
                                        }
                                    } else {
                                        Toast.makeText(context, "Email atau Password salah!", Toast.LENGTH_SHORT).show()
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
                // 3. Bungkus dengan Box yang diberi modifier background gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(brush = redGradientBrush), // Pastikan 'redGradientBrush' sudah dideklarasikan di file ini
                    contentAlignment = Alignment.Center
                ) {
                    // 4. Masukkan kondisi loading dan text di dalam Box
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = "Sign In",
                            fontFamily = poppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = TextFieldPink, thickness = 2.dp)
                Text(text = " or ", fontFamily = poppinsFontFamily, color = PrimaryRed, modifier = Modifier.padding(horizontal = 16.dp))
                HorizontalDivider(modifier = Modifier.weight(1f), color = TextFieldPink, thickness = 2.dp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // =========================================================
            // EKSEKUSI TOMBOL GOOGLE
            // =========================================================
            OutlinedButton(
                onClick = {
                    // Panggil Launcher untuk memunculkan pilihan akun Google
                    launcher.launch(googleSignInClient.signInIntent)
                },
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(12.dp),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = "Sign in with Google",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    coroutineScope.launch {
                        authPrefs.clearToken()
                        RetrofitClient.authToken = null
                        Toast.makeText(context, "Masuk sebagai Tamu", Toast.LENGTH_SHORT).show()
                        onNavigateToHome()
                    }
                }
            ) {
                Text(
                    text = "Lanjutkan sebagai Tamu",
                    fontFamily = poppinsFontFamily,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
                Text(text = "Don't have an account? ", fontFamily = poppinsFontFamily, fontSize = 12.sp, color = Color.Gray)
                TextButton(onClick = onNavigateToSignUp, contentPadding = PaddingValues(0.dp)) {
                    Text(text = "Sign Up", fontFamily = poppinsFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryRed)
                }
            }
        }
    }

    // =========================================================
    // DIALOG LUPA PASSWORD
    // =========================================================
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = {
                Text(text = "Reset Password", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("Masukkan email yang terdaftar. Kami akan mengirimkan link reset password ke email Anda.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        label = { Text("Alamat Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (resetEmail.isBlank()) {
                            Toast.makeText(context, "Email tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        } else {
                            isSendingResetLink = true
                            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                try {
                                    val response = RetrofitClient.api.forgotPassword(mapOf("email" to resetEmail))
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        isSendingResetLink = false
                                        if (response.isSuccessful) {
                                            Toast.makeText(context, "Link terkirim! Cek kotak masuk/spam email Anda.", Toast.LENGTH_LONG).show()
                                            showForgotPasswordDialog = false
                                            resetEmail = "" // Kosongkan lagi
                                        } else {
                                            Toast.makeText(context, "Email tidak terdaftar di sistem kami.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                } catch (e: Exception) {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        isSendingResetLink = false
                                        Toast.makeText(context, "Error Jaringan", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    enabled = !isSendingResetLink
                ) {
                    if (isSendingResetLink) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text("Kirim Link", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text("Batal", color = Color.Gray)
                }
            }
        )
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    isPassword: Boolean = false
) {
    var passwordVisible by remember { mutableStateOf(false) }

    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, fontFamily = poppinsFontFamily, fontSize = 14.sp, color = PrimaryRed.copy(alpha = 0.7f)) },
        leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = PrimaryRed) },
        trailingIcon = {
            if (isPassword) {
                val image = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = "Toggle Password", tint = PrimaryRed)
                }
            }
        },
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text),
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = TextFieldPink,
            unfocusedContainerColor = TextFieldPink,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = PrimaryRed
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}