package com.yuudev.peminjamanruangkelas.screen

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuudev.peminjamanruangkelas.network.RetrofitClient
import com.yuudev.peminjamanruangkelas.model.ApiResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.yuudev.peminjamanruangkelas.utils.SessionManager

// Palet warna resmi universitas 2026

@Composable
fun LoginAdminScreen(
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val session =
        SessionManager(context)

    // State tambahan untuk kontrol UI lokal (Show/Hide password & Animasi Loading)
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // State untuk memicu animasi masuk komponen UI
    var animateIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateIn = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(LightBlueBg, Color.White),
                    startY = 0f,
                    endY = 900f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // 1. HEADER PORTAL DENGAN ANIMASI FADE-IN
            item {
                AnimatedVisibility(
                    visible = animateIn,
                    enter = fadeIn(animationSpec = tween(600))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(NavyCampus.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = NavyCampus
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Portal Admin",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Sistem Peminjaman Ruang Kelas",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = NavyCampus
                        )
                        Text(
                            text = "Masuk untuk mengelola data peminjaman ruang kampus.",
                            fontSize = 12.sp,
                            color = TextGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            // 2. ELEVATED LOGIN CARD DENGAN ANIMASI SLIDE UP
            item {
                AnimatedVisibility(
                    visible = animateIn,
                    enter = fadeIn(animationSpec = tween(600)) + slideInVertically(
                        initialOffsetY = { it / 4 },
                        animationSpec = tween(600)
                    )
                ) {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Field Username
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text("Username Admin") },
                                placeholder = { Text("Masukkan username admin") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NavyCampus) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isLoading,
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NavyCampus,
                                    focusedLabelColor = NavyCampus,
                                    focusedLeadingIconColor = NavyCampus
                                )
                            )

                            // Field Password dengan Show/Hide toggle
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password") },
                                placeholder = { Text("Masukkan password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = NavyCampus) },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = null,
                                            tint = TextGray
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isLoading,
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NavyCampus,
                                    focusedLabelColor = NavyCampus,
                                    focusedLeadingIconColor = NavyCampus
                                )
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Tombol Login Modern (Otomatis Disabled & Loading saat ditekan)
                            Button(
                                onClick = {
                                    isLoading = true // Aktifkan loading indicator
                                    RetrofitClient.api.loginAdmin(
                                        username = username,
                                        password = password
                                    ).enqueue(object : Callback<ApiResponse> {
                                        override fun onResponse(
                                            call: Call<ApiResponse>,
                                            response: Response<ApiResponse>
                                        ) {
                                            isLoading = false // Matikan loading
                                            if (
                                                response.isSuccessful &&
                                                response.body()?.success == true
                                            ) {

                                                session.saveLogin()

                                                onLoginSuccess()

                                            } else {
                                                Toast.makeText(context, "Username atau Password salah", Toast.LENGTH_LONG).show()
                                            }
                                        }

                                        override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                                            isLoading = false // Matikan loading
                                            Toast.makeText(context, t.message, Toast.LENGTH_LONG).show()
                                        }
                                    })
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                enabled = !isLoading && username.isNotEmpty() && password.isNotEmpty(),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyCampus,
                                    disabledContainerColor = NavyCampus.copy(alpha = 0.6f)
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Masuk Portal",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. CARD INFORMASI SISTEM (FOOTER HINT)
            item {
                AnimatedVisibility(
                    visible = animateIn,
                    enter = fadeIn(animationSpec = tween(800))
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = NavyCampus.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = NavyCampus,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Sistem hanya dapat diakses oleh administrator kampus.",
                                fontSize = 11.sp,
                                color = NavyCampus,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}