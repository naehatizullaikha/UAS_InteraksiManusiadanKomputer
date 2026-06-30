package com.yuudev.peminjamanruangkelas.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuudev.peminjamanruangkelas.model.Peminjaman
import com.yuudev.peminjamanruangkelas.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.PictureAsPdf
import com.yuudev.peminjamanruangkelas.utils.formatTanggal

// Palet warna resmi universitas 2026

private val ColorSuccess = Color(0xFF2E7D32)
private val ColorPending = Color(0xFFF57C00)
private val ColorError = Color(0xFFD32F2F)

@Composable
fun RiwayatScreen() {
    val context = LocalContext.current
    var data by remember {
        mutableStateOf<List<Peminjaman>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {
        RetrofitClient.api.getPeminjaman()
            .enqueue(object : Callback<List<Peminjaman>> {
                override fun onResponse(
                    call: Call<List<Peminjaman>>,
                    response: Response<List<Peminjaman>>
                ) {
                    loading = false
                    if (response.isSuccessful) {
                        data = response.body() ?: emptyList()
                    }
                }

                override fun onFailure(
                    call: Call<List<Peminjaman>>,
                    t: Throwable
                ) {
                    loading = false
                }
            })
    }

    // Perhitungan Statistik Dinamis dari Data API
    val totalPengajuan = data.size
    val disetujuiCount = data.count { it.status.equals("Disetujui", ignoreCase = true) }
    val menungguCount = data.count { !it.status.equals("Disetujui", ignoreCase = true) && !it.status.equals("Ditolak", ignoreCase = true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(LightBlueBg, Color.White),
                    startY = 0f,
                    endY = 800f
                )
            )
    ) {
        if (loading) {
            // STATE: LOADING MODERN
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = NavyCampus,
                    strokeWidth = 4.dp,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Memuat data peminjaman...",
                    fontSize = 14.sp,
                    color = TextGray,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 56.dp,
                    bottom = 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. HEADER CARD
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NavyCampus.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp),
                                    tint = NavyCampus
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Riwayat Peminjaman",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "Daftar seluruh pengajuan ruang kelas",
                                    fontSize = 13.sp,
                                    color = TextGray,
                                    fontWeight = FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // 2. STATISTIK RINGKAS CARD
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatItemCard(modifier = Modifier.weight(1f), title = "Total", value = totalPengajuan.toString(), color = NavyCampus)
                        StatItemCard(modifier = Modifier.weight(1f), title = "Disetujui", value = disetujuiCount.toString(), color = ColorSuccess)
                        StatItemCard(modifier = Modifier.weight(1f), title = "Menunggu", value = menungguCount.toString(), color = ColorPending)
                    }
                }

                // 3. LIST ITEM DATA / EMPTY STATE
                if (data.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assignment,
                                contentDescription = null,
                                tint = TextGray.copy(alpha = 0.4f),
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Belum Ada Riwayat",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Data peminjaman akan muncul di sini.",
                                fontSize = 13.sp,
                                color = TextGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(data) { item ->
                        var isVisible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { isVisible = true }

                        AnimatedVisibility(
                            visible = isVisible,
                            enter = fadeIn(animationSpec = tween(400)) + slideInVertically(
                                initialOffsetY = { it / 3 },
                                animationSpec = tween(400)
                            )
                        ) {
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MeetingRoom,
                                                contentDescription = null,
                                                tint = NavyCampus,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = item.ruangan,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextDark
                                            )
                                        }

                                        // Panggilan Status Badge Teroptimasi M3
                                        StatusBadge(status = item.status)
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = LightBlueBg, thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Info Mahasiswa
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = TextGray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.nama,
                                            fontSize = 14.sp,
                                            color = TextDark,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    // Info Tanggal
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            tint = TextGray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = formatTanggal(item.tanggal),
                                            fontSize = 13.sp,
                                            color = TextGray
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))

                                    if (
                                        item.status.equals(
                                            "Disetujui",
                                            ignoreCase = true
                                        ) &&
                                        item.linkSurat.isNotBlank()
                                    ) {

                                        Button(
                                            onClick = {

                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse(item.linkSurat)
                                                )

                                                context.startActivity(intent)

                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {

                                            Icon(
                                                imageVector =
                                                    Icons.Default.PictureAsPdf,
                                                contentDescription = null
                                            )

                                            Spacer(
                                                modifier = Modifier.width(8.dp)
                                            )

                                            Text("Lihat Surat")

                                        }

                                    }
                                    Row(
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {

                                        Icon(
                                            imageVector =
                                                Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = TextGray,
                                            modifier = Modifier.size(16.dp)
                                        )

                                        Spacer(
                                            modifier = Modifier.width(8.dp)
                                        )

                                        Text(
                                            text = item.jam,
                                            fontSize = 13.sp,
                                            color = TextGray
                                        )

                                    }
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = item.keperluan,
                                        fontSize = 13.sp,
                                        color = TextGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatItemCard(
    modifier: Modifier = Modifier, // Ganti tanda '=' pertama menjadi ':'
    title: String,
    value: String,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextGray
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusBadge(status: String) {
    val (chipColor, chipIcon, iconColor) = when {
        status.equals("Disetujui", ignoreCase = true) ->
            Triple(ColorSuccess.copy(alpha = 0.1f), Icons.Default.CheckCircle, ColorSuccess)
        status.equals("Ditolak", ignoreCase = true) ->
            Triple(ColorError.copy(alpha = 0.1f), Icons.Default.Cancel, ColorError)
        else ->
            Triple(ColorPending.copy(alpha = 0.1f), Icons.Default.Schedule, ColorPending)
    }

    ElevatedAssistChip(
        onClick = {},
        label = {
            Text(
                text = status,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = iconColor
            )
        },
        leadingIcon = {
            Icon(
                imageVector = chipIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(14.dp)
            )
        },
        colors = AssistChipDefaults.elevatedAssistChipColors(
            containerColor = chipColor
        ),
        shape = RoundedCornerShape(10.dp),
        border = null
    )
}