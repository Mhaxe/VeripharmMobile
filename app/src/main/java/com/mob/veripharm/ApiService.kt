package com.mob.veripharm

// ApiService.kt
import retrofit2.Call
import retrofit2.http.*

data class LoginRequest(val username: String, val password: String)
data class LoginResponse(val token: String)
data class VerificationResponse(val valid: Boolean, val message: String)

interface ApiService {
    @POST("api/login/")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @GET("api/verify/{code}/")
    fun verifyCode(
        @Path("code") code: String,
        @Header("Authorization") token: String
    ): Call<VerificationResponse>
}
