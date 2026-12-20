package com.example.krealearn.data.api

import com.example.krealearn.data.model.KelasKreator
import com.example.krealearn.data.model.Pengguna
import com.example.krealearn.data.model.Progres
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface KreaApiService {

    // ===== PENGGUNA (daftar & login) =====
    @Headers("Accept-Profile: mobile")
    @GET("pengguna")
    suspend fun getPengguna(
        @Header("apikey") apiKey: String,
        @Query("email") emailFilter: String,
        @Query("select") columns: String = "*"
    ): List<Pengguna>

    @Headers("Content-Profile: mobile")
    @POST("pengguna")
    suspend fun addPengguna(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("pengguna")
    suspend fun editPengguna(
        @Header("apikey") apiKey: String,
        @Query("email") emailFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // ===== PROGRES BELAJAR =====
    @Headers("Accept-Profile: mobile")
    @GET("progres")
    suspend fun getProgres(
        @Header("apikey") apiKey: String,
        @Query("email") emailFilter: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<Progres>

    @Headers("Content-Profile: mobile")
    @POST("progres")
    suspend fun addProgres(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("progres")
    suspend fun editProgres(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // ===== KELAS BUATAN KREATOR (CRUD) =====
    @Headers("Accept-Profile: mobile")
    @GET("kelas_kreator")
    suspend fun getKelasKreator(
        @Header("apikey") apiKey: String,
        @Query("email_kreator") emailFilter: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<KelasKreator>

    @Headers("Content-Profile: mobile")
    @POST("kelas_kreator")
    suspend fun addKelasKreator(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("kelas_kreator")
    suspend fun editKelasKreator(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("kelas_kreator")
    suspend fun deleteKelasKreator(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}
