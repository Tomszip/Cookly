package com.example.coockly.data.remote

import com.example.coockly.data.remote.dto.MealDto
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton (object): builds Retrofit only once and shares it with the whole app.
 * "by lazy" creates it the first time someone uses it, not when the app starts.
 */
object RetrofitClient {

    private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/" // "1" = free public key

    /** Gson with our custom reader for meals registered. */
    private val gson = GsonBuilder()
        .registerTypeAdapter(MealDto::class.java, MealDtoDeserializer())
        .create()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson)) // JSON -> Kotlin objects
            .build()
    }

    /** Retrofit generates the implementation of the interface at runtime. */
    val api: MealApi by lazy {
        retrofit.create(MealApi::class.java)
    }
}
