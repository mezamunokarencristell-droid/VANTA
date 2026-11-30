package com.vanta.app.data

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API externa: Nominatim (OpenStreetMap).
 * Convierte una dirección o zona escrita por el usuario en coordenadas geográficas.
 * Docs: https://nominatim.org/release-docs/latest/api/Search/
 */
interface NominatimApi {
    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("format") format: String = "jsonv2",
        @Query("limit") limit: Int = 5,
        @Query("countrycodes") countryCodes: String = "mx",
        @Query("accept-language") language: String = "es",
    ): List<PlaceDto>
}

data class PlaceDto(
    @SerializedName("display_name") val displayName: String,
    @SerializedName("lat") val lat: String,
    @SerializedName("lon") val lon: String,
    @SerializedName("name") val name: String? = null,
)

object NominatimClient {
    // La política de uso de Nominatim exige identificar la aplicación con un User-Agent propio.
    private const val USER_AGENT = "VANTA-AppEscolar/1.0 (proyecto academico Android)"

    private val http = OkHttpClient.Builder()
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .build()
            )
        }
        .build()

    val api: NominatimApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://nominatim.openstreetmap.org/")
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NominatimApi::class.java)
    }
}
