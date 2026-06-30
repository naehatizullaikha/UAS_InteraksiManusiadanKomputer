package com.yuudev.peminjamanruangkelas.network

import com.yuudev.peminjamanruangkelas.model.ApiResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query
import com.yuudev.peminjamanruangkelas.model.Peminjaman
import com.yuudev.peminjamanruangkelas.model.Ruangan
import com.yuudev.peminjamanruangkelas.model.Statistik
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST


interface ApiService {

    @GET("exec")
    fun simpanPeminjaman(

        @Query("action") action:String = "simpanPeminjaman",

        @Query("nama") nama:String,

        @Query("nim") nim:String,

        @Query("ruangan") ruangan:String,

        @Query("tanggal") tanggal:String,

        @Query("jam") jam:String,

        @Query("keperluan") keperluan:String

    ): Call<ApiResponse>
    @GET("exec")
    fun getPeminjaman(

        @Query("action")
        action:String = "getPeminjaman"

    ): Call<List<Peminjaman>>
    @GET("exec")
    fun getRuangan(

        @Query("action")
        action:String = "getRuangan"

    ): Call<List<Ruangan>>


    @GET("exec")
    fun getStatistik(

        @Query("action")
        action:String = "getStatistik"

    ): Call<Statistik>
    @FormUrlEncoded
    @POST("exec?action=approvePeminjaman")
    fun approvePeminjaman(

        @Field("id")
        id:String

    ): Call<ApiResponse>
    @FormUrlEncoded
    @POST("exec?action=rejectPeminjaman")
    fun rejectPeminjaman(

        @Field("id")
        id:String

    ): Call<ApiResponse>

    @GET("exec")
    fun loginAdmin(

        @Query("action")
        action:String = "loginAdmin",

        @Query("username")
        username:String,

        @Query("password")
        password:String

    ): Call<ApiResponse>
}