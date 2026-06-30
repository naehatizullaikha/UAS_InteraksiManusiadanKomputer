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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TimeToLeave
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuudev.peminjamanruangkelas.model.ApiResponse
import com.yuudev.peminjamanruangkelas.model.Peminjaman
import com.yuudev.peminjamanruangkelas.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import com.yuudev.peminjamanruangkelas.utils.SessionManager
import com.yuudev.peminjamanruangkelas.navigation.Screen
import android.widget.Toast
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.delay
import com.yuudev.peminjamanruangkelas.utils.formatTanggal
import androidx.compose.foundation.BorderStroke
// Palet warna resmi dashboard akademik universitas 2026


private val ColorSuccess = Color(0xFF2E7D32)
private val ColorPending = Color(0xFFF57C00)
private val ColorError = Color(0xFFD32F2F)

@Composable
fun AdminScreen(
    navController: NavController
) {

    var data by remember {
        mutableStateOf<List<Peminjaman>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }
    val context = LocalContext.current

    val session =
        SessionManager(context)
    var backPressedOnce by remember {
        mutableStateOf(false)
    }
    fun loadData() {
        loading = true
        RetrofitClient.api
            .getPeminjaman()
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

    LaunchedEffect(Unit) {
        loadData()
    }

    val menunggu = data.filter { it.status == "Menunggu" }
    val disetujui = data.filter { it.status == "Disetujui" }
    val ditolak = data.filter { it.status == "Ditolak" }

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

            delay(2000)

            backPressedOnce = false

        }

    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(LightBlueBg, Color.White),
                    startY = 0f,
                    endY = 700f
                )
            )
    ) {
        if (loading) {
            // STATE: LOADING INDIKATOR MODERN
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = NavyCampus, strokeWidth = 4.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Memuat data pengajuan...",
                    fontSize = 14.sp,
                    color = TextGray,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // 1. HEADER DASHBOARD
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
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    modifier = Modifier.size(30.dp),
                                    tint = NavyCampus
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = "Dashboard Admin",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )

                                    Text(
                                        text = "Sistem Peminjaman Ruang Kelas",
                                        fontSize = 13.sp,
                                        color = NavyCampus
                                    )

                                }

                                OutlinedButton(

                                    onClick = {

                                        session.logout()

                                        navController.navigate(
                                            Screen.Home.route
                                        ) {
                                            popUpTo(0)
                                        }

                                    },

                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = NavyCampus
                                    ),

                                    border = BorderStroke(
                                        1.dp,
                                        NavyCampus.copy(alpha = 0.3f)
                                    ),

                                    shape = RoundedCornerShape(16.dp)

                                ) {

                                    Text("Logout")

                                }

                            }

                        }
                    }
                }

                // 2. STATISTIK HORIZONTAL RINGKAS
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            StatCardAdmin(modifier = Modifier.weight(1f), title = "Total Masuk", value = data.size.toString(), color = NavyCampus)
                            StatCardAdmin(modifier = Modifier.weight(1f), title = "Menunggu", value = menunggu.size.toString(), color = ColorPending)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            StatCardAdmin(modifier = Modifier.weight(1f), title = "Disetujui", value = disetujui.size.toString(), color = ColorSuccess)
                            StatCardAdmin(modifier = Modifier.weight(1f), title = "Ditolak", value = ditolak.size.toString(), color = ColorError)
                        }
                    }
                }

                // 3. EMPTY STATE JIKA TIDAK ADA DATA SAMA SEKALI
                if (data.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Assignment, contentDescription = null, tint = TextGray.copy(alpha = 0.4f), modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Belum Ada Pengajuan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Text("Data peminjaman akan muncul di sini.", fontSize = 12.sp, color = TextGray)
                        }
                    }
                }

                // 4. SECTION STATUS: MENUNGGU
                if (menunggu.isNotEmpty()) {
                    item { SectionHeaderAdmin(title = "Menunggu Verification", count = menunggu.size, color = ColorPending) }
                    items(menunggu) { item ->
                        AnimatedItemWrapper { CardPeminjaman(item = item, loadData = { loadData() }) }
                    }
                }

                // 5. SECTION STATUS: DISETUJUI
                if (disetujui.isNotEmpty()) {
                    item { SectionHeaderAdmin(title = "Telah Disetujui", count = disetujui.size, color = ColorSuccess) }
                    items(disetujui) { item ->
                        AnimatedItemWrapper { CardPeminjaman(item = item, loadData = { loadData() }) }
                    }
                }

                // 6. SECTION STATUS: DITOLAK
                if (ditolak.isNotEmpty()) {
                    item { SectionHeaderAdmin(title = "Ditolak Akademik", count = ditolak.size, color = ColorError) }
                    items(ditolak) { item ->
                        AnimatedItemWrapper { CardPeminjaman(item = item, loadData = { loadData() }) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardPeminjaman(
    item: Peminjaman,
    loadData: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Row Atas: Informasi Ruangan & Badge Status Terintegrasi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = NavyCampus, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = item.ruangan, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }

                // M3 Status Indicator Badge
                val (badgeBg, badgeText, badgeIcon) = when (item.status) {
                    "Disetujui" -> Triple(ColorSuccess.copy(alpha = 0.1f), ColorSuccess, Icons.Default.CheckCircle)
                    "Ditolak" -> Triple(ColorError.copy(alpha = 0.1f), ColorError, Icons.Default.Cancel)
                    else -> Triple(ColorPending.copy(alpha = 0.1f), ColorPending, Icons.Default.Schedule)
                }

                AssistChip(
                    onClick = {},
                    label = { Text(item.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeText) },
                    leadingIcon = { Icon(badgeIcon, contentDescription = null, tint = badgeText, modifier = Modifier.size(14.dp)) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = badgeBg),
                    shape = RoundedCornerShape(10.dp),
                    border = null
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = LightBlueBg, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Baris Info Detail Mahasiswa (Gunakan Ikon)
            InfoRowItem(icon = Icons.Default.Person, label = "Mahasiswa", value = item.nama)
            InfoRowItem(icon = Icons.Default.Badge, label = "NIM Pemohon", value = item.nim)
            InfoRowItem(
                icon = Icons.Default.CalendarMonth,
                label = "Tanggal Pakai",
                value = formatTanggal(item.tanggal)
            )
            InfoRowItem(icon = Icons.Default.AccessTime, label = "Sesi Waktu", value = item.jam)

            // Panel Aksi Manajemen Admin (Hanya muncul jika status Menunggu)
            if (item.status == "Menunggu") {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tombol Setujui (Approve)
                    Button(
                        onClick = {
                            RetrofitClient.api.approvePeminjaman(item.id)
                                .enqueue(object : Callback<ApiResponse> {
                                    override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) { loadData() }
                                    override fun onFailure(call: Call<ApiResponse>, t: Throwable) {}
                                })
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorSuccess),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Setujui", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    // Tombol Tolak (Reject)
                    Button(
                        onClick = {
                            RetrofitClient.api.rejectPeminjaman(item.id)
                                .enqueue(object : Callback<ApiResponse> {
                                    override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) { loadData() }
                                    override fun onFailure(call: Call<ApiResponse>, t: Throwable) {}
                                })
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorError),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tolak", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRowItem(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TextGray, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "$label : ", fontSize = 13.sp, color = TextGray)
        Text(text = value, fontSize = 13.sp, color = TextDark, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun StatCardAdmin(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextGray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionHeaderAdmin(title: String, count: Int, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Badge(
            containerColor = color.copy(alpha = 0.15f),
            contentColor = color,
            modifier = Modifier.padding(end = 4.dp)
        ) {
            Text(
                text = " $count Pengajuan ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.mdpiTextPadding())
            )
        }
    }
}

// Extension untuk padding internal text di dalam Badge M3
private fun Int.mdpiTextPadding() = 3.dp

@Composable
fun AnimatedItemWrapper(content: @Composable () -> Unit) {
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(400)) + slideInVertically(
            initialOffsetY = { it / 4 },
            animationSpec = tween(400)
        )
    ) {
        content()
    }
}