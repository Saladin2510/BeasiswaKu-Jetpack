package com.saladin.beasiswaku_jetpack.data.api

import com.saladin.beasiswaku_jetpack.data.Article
import com.saladin.beasiswaku_jetpack.data.ArticleResponse
import com.saladin.beasiswaku_jetpack.data.AuthResponse
import com.saladin.beasiswaku_jetpack.data.BeasiswaResponse
import com.saladin.beasiswaku_jetpack.data.SingleArticleResponse
import com.saladin.beasiswaku_jetpack.data.SingleBeasiswaResponse
import com.saladin.beasiswaku_jetpack.data.SingleTestimonialResponse
import com.saladin.beasiswaku_jetpack.data.Testimonial
import com.saladin.beasiswaku_jetpack.data.TestimonialResponse
import com.saladin.beasiswaku_jetpack.data.UpdateProfileRequest
import com.saladin.beasiswaku_jetpack.data.WishlistListResponse
import com.saladin.beasiswaku_jetpack.data.WishlistResponse
import com.saladin.beasiswaku_jetpack.ui.screens.Scholarship

// Pastikan package dan import di bagian atas tetap ada ya!

interface BeasiswaApi {

    // ==========================================
    // --- CRUD BEASISWA LIST (SUDAH DIUPDATE) ---
    // ==========================================
    @retrofit2.http.GET("api/beasiswa")
    suspend fun getSemuaBeasiswa(
        @retrofit2.http.Query("search") search: String? = null,
        @retrofit2.http.Query("category") category: String? = null
    ): retrofit2.Response<BeasiswaResponse>
    // ^-- Perhatikan penambahan dua baris @Query di atas

    @retrofit2.http.POST("api/beasiswa")
    suspend fun tambahBeasiswa(@retrofit2.http.Body scholarship: Scholarship): retrofit2.Response<SingleBeasiswaResponse>

    @retrofit2.http.DELETE("api/beasiswa/{id}")
    suspend fun hapusBeasiswa(@retrofit2.http.Path("id") id: String): retrofit2.Response<SingleBeasiswaResponse>

    @retrofit2.http.GET("api/beasiswa/{id}")
    suspend fun getDetailBeasiswa(@retrofit2.http.Path("id") id: String): retrofit2.Response<SingleBeasiswaResponse>

    @retrofit2.http.PUT("api/beasiswa/{id}")
    suspend fun updateBeasiswa(
        @retrofit2.http.Path("id") id: String,
        @retrofit2.http.Body scholarship: Scholarship
    ): retrofit2.Response<SingleBeasiswaResponse>

    // ==========================================
    // --- CRUD ARTIKEL ---
    // ==========================================
    @retrofit2.http.GET("api/artikel")
    suspend fun getSemuaArtikel(): retrofit2.Response<ArticleResponse>

    @retrofit2.http.POST("api/artikel")
    suspend fun tambahArtikel(@retrofit2.http.Body artikel: Article): retrofit2.Response<SingleArticleResponse>

    @retrofit2.http.GET("api/artikel/{id}")
    suspend fun getDetailArtikel(@retrofit2.http.Path("id") id: String): retrofit2.Response<SingleArticleResponse>

    @retrofit2.http.PUT("api/artikel/{id}")
    suspend fun updateArtikel(@retrofit2.http.Path("id") id: String, @retrofit2.http.Body artikel: Article): retrofit2.Response<SingleArticleResponse>

    @retrofit2.http.DELETE("api/artikel/{id}")
    suspend fun hapusArtikel(@retrofit2.http.Path("id") id: String): retrofit2.Response<SingleArticleResponse>

    // ==========================================
    // --- CRUD TESTIMONIAL ---
    // ==========================================
    @retrofit2.http.GET("api/testimonial")
    suspend fun getSemuaTestimoni(): retrofit2.Response<TestimonialResponse>

    @retrofit2.http.POST("api/testimonial")
    suspend fun tambahTestimoni(@retrofit2.http.Body testimonial: Testimonial): retrofit2.Response<SingleTestimonialResponse>

    @retrofit2.http.DELETE("api/testimonial/{id}")
    suspend fun hapusTestimoni(@retrofit2.http.Path("id") id: String): retrofit2.Response<SingleTestimonialResponse>

    // ==========================================
    // --- WHISHLIST ---
    // ==========================================
    @retrofit2.http.POST("api/wishlist/toggle")
    suspend fun toggleWishlist(
        @retrofit2.http.Query("user_uid") uid: String,
        @retrofit2.http.Query("scholarship_id") scholarshipId: String
    ): retrofit2.Response<WishlistResponse> // <-- Tambahkan retrofit2.Response di sini

    @retrofit2.http.GET("api/wishlist/{uid}")
    suspend fun getWishlist(
        @retrofit2.http.Path("uid") uid: String
    ): retrofit2.Response<WishlistListResponse>

    // ==========================================
    // RUTE AUTHENTICATION (LOGIN, REGISTER, LOGOUT)
    // ==========================================
    @retrofit2.http.POST("api/login")
    suspend fun login(@retrofit2.http.Body request: Map<String, String>): retrofit2.Response<AuthResponse>

    @retrofit2.http.POST("api/register")
    suspend fun register(@retrofit2.http.Body request: Map<String, String>): retrofit2.Response<AuthResponse>

    // Login menggunakan Google ID Token
    @retrofit2.http.POST("api/auth/google")
    suspend fun googleLogin(@retrofit2.http.Body request: Map<String, String>): retrofit2.Response<AuthResponse>

    @retrofit2.http.POST("api/logout")
    suspend fun logout(): retrofit2.Response<Map<String, String>>

    @retrofit2.http.GET("api/me")
    suspend fun getMe(): retrofit2.Response<AuthResponse>

    @retrofit2.http.POST("api/profile/update")
    suspend fun updateProfile(
        @retrofit2.http.Body request: UpdateProfileRequest
    ): retrofit2.Response<AuthResponse>

    @retrofit2.http.POST("api/check-email")
    suspend fun checkEmail(@retrofit2.http.Body request: Map<String, String>): retrofit2.Response<AuthResponse>

    @retrofit2.http.GET("api/beasiswa/search")
    suspend fun searchBeasiswa(@retrofit2.http.Query("q") query: String): retrofit2.Response<BeasiswaResponse>

    @retrofit2.http.GET("api/beasiswa/popular")
    suspend fun getPopularBeasiswa(): retrofit2.Response<BeasiswaResponse>

    @retrofit2.http.POST("api/forgot-password")
    suspend fun forgotPassword(
        @retrofit2.http.Body request: Map<String, String>
    ): retrofit2.Response<Map<String, String>>

    @retrofit2.http.POST("api/reset-password")
    suspend fun resetPassword(
        @retrofit2.http.Body request: Map<String, String>
    ): retrofit2.Response<Map<String, String>>

    @retrofit2.http.POST("api/fcm-token")
    suspend fun sendFcmToken(
        @retrofit2.http.Body request: Map<String, String>
    ): retrofit2.Response<Map<String, String>>
}