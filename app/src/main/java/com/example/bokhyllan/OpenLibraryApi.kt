package com.example.bokhyllan


import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType


// Representerar svaret från Open Library API.
@Serializable
data class BookSearchResponse(
    val docs: List<ApiBook> = emptyList()
)

// Representerar en bok som hämtas från API:t.
@Serializable
data class ApiBook(
    val key: String = "",
    val title: String = "",

    @SerialName("author_name")
    val authors: List<String> = emptyList(),

    @SerialName("cover_i")
    val coverId: Int? = null,

    @SerialName("first_publish_year")
    val publishYear: Int? = null
)

// Bestämmer hur appen kommunicerar med Open Library API.
interface OpenLibraryApi {

    // Söker efter böcker baserat på användarens text.
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 10,
        @Query("fields") fields: String =
            "key,title,author_name,cover_i,first_publish_year"
    ): BookSearchResponse
}

// Skapar anslutningen till Open Library API.
object OpenLibraryClient {

    // Tillåter att API:t skickar information som vi inte använder.
    private val json = Json {
        ignoreUnknownKeys = true
    }

    // Skapar en Retrofitanslutning.
    val api: OpenLibraryApi = Retrofit.Builder()
        .baseUrl("https://openlibrary.org/")
        .addConverterFactory(
            json.asConverterFactory(
                "application/json".toMediaType()
            )
        )
        .build()
        .create(OpenLibraryApi::class.java)
}