package com.yuudev.peminjamanruangkelas.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.yuudev.peminjamanruangkelas.network.RetrofitClient
import com.yuudev.peminjamanruangkelas.model.ApiResponse
import com.yuudev.peminjamanruangkelas.model.Ruangan
import androidx.compose.material3.ExperimentalMaterial3Api
import android.app.DatePickerDialog
import java.util.Calendar
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.CheckCircle
// Palet warna resmi universitas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeminjamanScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    var nama by remember { mutableStateOf("") }
    var nim by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var jamMulai by remember {
        mutableStateOf("")
    }

    var jamSelesai by remember {
        mutableStateOf("")
    }
    var keperluan by remember { mutableStateOf("") }
    var isLoading by remember {
        mutableStateOf(false)
    }

    var showSuccessDialog by remember {
        mutableStateOf(false)
    }
    var expanded by remember { mutableStateOf(false) }

    var selectedRuangan by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    var ruanganList by remember { mutableStateOf<List<Ruangan>>(emptyList()) }

    LaunchedEffect(Unit) {
        RetrofitClient.api
            .getRuangan()
            .enqueue(object : Callback<List<Ruangan>> {
                override fun onResponse(
                    call: Call<List<Ruangan>>,
                    response: Response<List<Ruangan>>
                ) {
                    if (response.isSuccessful) {
                        ruanganList = response.body() ?: emptyList()
                    }
                }
                override fun onFailure(call: Call<List<Ruangan>>, t: Throwable) {}
            })
    }

    // Background Gradient Elegan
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 48.dp,
                bottom = 20.dp
            ),

            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 1. HEADER KAMPUS PREMIUM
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
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = NavyCampus
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Peminjaman Ruang Kelas",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Text(
                                text = "Sistem Reservasi Ruang Perkuliahan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = NavyCampus
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Silakan isi data peminjaman dengan lengkap.",
                                fontSize = 11.sp,
                                color = TextGray
                            )
                        }
                    }
                }
            }

            // 2. BANNER INFORMASI JADWAL
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavyCampus.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = NavyCampus,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Pastikan ruangan yang dipilih tersedia pada jadwal yang diinginkan.",
                            fontSize = 12.sp,
                            color = NavyCampus,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // 3. ELEVATED CARD FORM INPUT
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Input Nama
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            label = { Text("Nama Lengkap") },
                            placeholder = { Text("Masukkan nama lengkap Anda") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NavyCampus) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyCampus, focusedLabelColor = NavyCampus)
                        )

                        // Input NIM
                        OutlinedTextField(
                            value = nim,
                            onValueChange = { nim = it },
                            label = { Text("NIM") },
                            placeholder = { Text("Masukkan NIM mahasiswa") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = NavyCampus) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyCampus, focusedLabelColor = NavyCampus)
                        )

                        // Dropdown Ruangan Modern
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = selectedRuangan,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pilih Ruangan") },
                                placeholder = { Text("Pilih kelas yang tersedia") },
                                leadingIcon = { Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = NavyCampus) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NavyCampus,
                                    focusedLabelColor = NavyCampus
                                )
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                ruanganList.forEach { item ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = TextGray, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(item.nama, color = TextDark, fontWeight = FontWeight.Medium)
                                            }
                                        },
                                        onClick = {
                                            selectedRuangan = item.nama
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Input Tanggal
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            OutlinedTextField(
                                value = tanggal,
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text("Tanggal") },

                                leadingIcon = {
                                    Icon(
                                        Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = NavyCampus
                                    )
                                },

                                modifier = Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(16.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {

                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day ->

                                                tanggal =
                                                    String.format(
                                                        "%04d-%02d-%02d",
                                                        year,
                                                        month + 1,
                                                        day
                                                    )

                                            },
                                            calendar.get(Calendar.YEAR),
                                            calendar.get(Calendar.MONTH),
                                            calendar.get(Calendar.DAY_OF_MONTH)
                                        ).show()

                                    }
                            )

                        }

                        // Input Jam
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            OutlinedTextField(
                                value = jamMulai,
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,

                                label = {
                                    Text("Jam Mulai")
                                },

                                leadingIcon = {
                                    Icon(
                                        Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = NavyCampus
                                    )
                                },

                                modifier = Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(16.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {

                                        TimePickerDialog(
                                            context,
                                            { _, hour, minute ->

                                                jamMulai =
                                                    String.format(
                                                        "%02d:%02d",
                                                        hour,
                                                        minute
                                                    )

                                            },
                                            7,
                                            0,
                                            true
                                        ).show()

                                    }
                            )

                        }
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            OutlinedTextField(
                                value = jamSelesai,
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,

                                label = {
                                    Text("Jam Selesai")
                                },

                                leadingIcon = {
                                    Icon(
                                        Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = NavyCampus
                                    )
                                },

                                modifier = Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(16.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {

                                        TimePickerDialog(
                                            context,
                                            { _, hour, minute ->

                                                jamSelesai =
                                                    String.format(
                                                        "%02d:%02d",
                                                        hour,
                                                        minute
                                                    )

                                            },
                                            9,
                                            0,
                                            true
                                        ).show()

                                    }
                            )

                        }

                        // Input Keperluan
                        OutlinedTextField(
                            value = keperluan,
                            onValueChange = { keperluan = it },
                            label = { Text("Keperluan") },
                            placeholder = { Text("Contoh: Kuliah Pengganti / Rapat") },
                            leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = NavyCampus) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyCampus, focusedLabelColor = NavyCampus)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // TOMBOL KIRIM MODERN
                        Button(
                            onClick = {
                                isLoading = true
                                RetrofitClient.api.simpanPeminjaman(
                                    nama = nama,
                                    nim = nim,
                                    ruangan = selectedRuangan,
                                    tanggal = tanggal,
                                    jam = "$jamMulai - $jamSelesai",
                                    keperluan = keperluan
                                ).enqueue(object : Callback<ApiResponse> {
                                    override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                                        if (response.isSuccessful) {
                                            val result = response.body()
                                            if(result?.success == true){

                                                isLoading = false

                                                showSuccessDialog = true

                                            } else {

                                                isLoading = false

                                                Toast.makeText(
                                                    context,
                                                    result?.message ?: "Gagal",
                                                    Toast.LENGTH_LONG
                                                ).show()

                                            }
                                        }
                                    }
                                    override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                                        isLoading = false
                                        Toast.makeText(context, t.message, Toast.LENGTH_LONG).show()
                                    }
                                })
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyCampus),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                if(isLoading){

                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )

                                }else{

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                       /* Icon(
                                            Icons.Default.Send,
                                            contentDescription = null
                                        )*/

                                        Spacer(
                                            modifier = Modifier.width(8.dp)
                                        )

                                        Text(
                                            "Kirim Permohonan"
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
    if(showSuccessDialog){

        AlertDialog(

            onDismissRequest = {},

            confirmButton = {

                Button(

                    onClick = {

                        showSuccessDialog = false

                        navController.popBackStack()

                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyCampus
                    ),

                    shape = RoundedCornerShape(14.dp)

                ) {

                    Text("Lihat Riwayat")

                }

            },

            icon = {

                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(56.dp)
                )

            },

            title = {

                Text(
                    text = "Pengajuan Berhasil Dikirim",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

            },

            text = {

                Column {

                    Text(
                        text =
                            "Permohonan peminjaman ruangan telah berhasil dikirim ke Admin Akademik."
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor =
                                Color(0xFFE8F5E9)
                        )
                    ) {

                        Text(
                            text =
                                "Status awal: Menunggu Persetujuan",
                            modifier = Modifier.padding(12.dp),
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.SemiBold
                        )

                    }

                }

            },

            shape = RoundedCornerShape(24.dp)

        )

    }
}