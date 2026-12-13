package com.example.tripy.data.remote.restcountries

import retrofit2.http.GET
import retrofit2.http.Query

/** REST Countries v5 (https://restcountries.com/docs/countries). Clé ajoutée par [ApiKeyInterceptor]. */
interface RestCountriesApi {

    @GET("countries/v5")
    suspend fun getCountries(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
        @Query("response_fields") fields: String = FIELDS,
    ): CountriesResponseDto

    companion object {
        const val BASE_URL = "https://api.restcountries.com/"
        /** Maximum du plan gratuit. */
        const val PAGE_SIZE = 100
        const val FIELDS =
            "names.common,names.translations.fra,codes.alpha_3,capitals,region,languages,currencies,flag.url_png,classification.sovereign"
    }
}
