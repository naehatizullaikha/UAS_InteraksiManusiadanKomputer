package com.yuudev.peminjamanruangkelas.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuudev.peminjamanruangkelas.model.Statistik
import com.yuudev.peminjamanruangkelas.network.RetrofitClient
import androidx.compose.foundation.layout.safeDrawingPadding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke

// Definisi Palet Warna Premium
val NavyCampus = Color(0xFE0D47A1)
val LightBlueBg = Color(0xFFF0F4F8)
val TextDark = Color(0xFF1A2530)
val TextGray = Color(0xFF627282)

@Composable
fun HomeScreen(
    onPeminjaman: () -> Unit,
    onRiwayat: () -> Unit,
    onAdmin: () -> Unit
) {

    var statistik by remember {
        mutableStateOf(Statistik())
    }
    var backPressedOnce by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        RetrofitClient.api
            .getStatistik()
            .enqueue(object : Callback<Statistik> {

                override fun onResponse(
                    call: Call<Statistik>,
                    response: Response<Statistik>
                ) {

                    if (response.isSuccessful) {
                        statistik = response.body() ?: Statistik()
                    }
                }

                override fun onFailure(
                    call: Call<Statistik>,
                    t: Throwable
                ) {
                }
            })
    }
    val context = LocalContext.current

    BackHandler {

        if(backPressedOnce){

            (context as android.app.Activity)
                .finish()

        }else{

            backPressedOnce = true

            Toast.makeText(
                context,
                "Tekan sekali lagi untuk keluar",
                Toast.LENGTH_SHORT
            ).show()

        }

    }
    LaunchedEffect(backPressedOnce){

        if(backPressedOnce){

            kotlinx.coroutines.delay(2000)

            backPressedOnce = false

        }

    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        LightBlueBg,
                        Color.White
                    )
                )
            )
    ) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            item {
                HeaderSection()
            }

            item {
                InfoBannerSection()
            }

            item {
                MenuSection(
                    onPeminjaman = onPeminjaman,
                    onRiwayat = onRiwayat,
                    onAdmin = onAdmin
                )
            }

            item {
                StatsSection(
                    statistik = statistik
                )
            }

            item {
                FooterSection()
            }
        }
    }
}

@Composable
fun HeaderSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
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
                    contentDescription = "Icon Kampus",
                    modifier = Modifier.size(32.dp),
                    tint = NavyCampus
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Peminjaman Ruang Kelas",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = "Universitas / Kampus Digital",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = NavyCampus
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Kelola peminjaman ruang dengan mudah dan cepat.",
                    fontSize = 12.sp,
                    color = TextGray,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun InfoBannerSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NavyCampus.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Jadwal",
                tint = NavyCampus,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Pastikan ruang yang dipilih tersedia pada jadwal yang diinginkan.",
                fontSize = 13.sp,
                color = NavyCampus,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun MenuSection(
    onPeminjaman: () -> Unit,
    onRiwayat: () -> Unit,
    onAdmin: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Button(
            onClick = onPeminjaman,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NavyCampus
            ),
            shape = RoundedCornerShape(20.dp)
        ) {

            Icon(
                Icons.Default.Add,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text("Ajukan Peminjaman")

        }

        OutlinedButton(
            onClick = onRiwayat,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = NavyCampus
            ),
            border = BorderStroke(
                1.dp,
                NavyCampus.copy(alpha = 0.4f)
            )
        ) {

            Icon(
                Icons.Default.History,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text("Riwayat Peminjaman")

        }
        OutlinedButton(
            onClick = onAdmin,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = NavyCampus
            ),
            border = BorderStroke(
                1.dp,
                NavyCampus.copy(alpha = 0.4f)
            )
        ) {

            Icon(
                Icons.Default.School,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text("Dashboard Admin")

        }

    }

}

@Composable
fun StatsSection(
    statistik: Statistik
){
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Ikhtisar Hari Ini",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Total Ruang",
                value = statistik.totalRuang.toString(),
                icon = Icons.Default.Home,
                color = NavyCampus
            )

            StatCard(
                modifier = Modifier.weight(1f),
                title = "Tersedia",
                value = statistik.tersedia.toString(),
                icon = Icons.Default.MeetingRoom,
                color = Color(0xFF2E7D32)
            )

            StatCard(
                modifier = Modifier.weight(1f),
                title = "Pengajuan",
                value = statistik.pengajuan.toString(),
                icon = Icons.Default.Info,
                color = Color(0xFFE65100)
            )
        }
    }
}

@Composable
fun StatCard(
modifier: Modifier = Modifier, // Perhatikan titik dua (:), bukan sama dengan (=)
title: String,
value: String,
icon: ImageVector,
color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text(text = title, fontSize = 11.sp, color = TextGray, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun FooterSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.School,
            contentDescription = null,
            tint = TextGray.copy(alpha = 0.5f),
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = "Sistem Peminjaman Ruang Kelas",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextGray
        )
        Text(
            text = "Teknik Informatika",
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = TextGray.copy(alpha = 0.8f)
        )
    }
}

// Wrapper Komponen untuk Animasi Klik Lembut (Scale Effect)
@Composable
fun AnimatedButton(
    onClick: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "ButtonScale")

    Box(
        modifier = Modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        content(
            Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    pressed = true
                    onClick()
                    pressed = false
                }
            )
        )
    }
}