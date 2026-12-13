package com.example.tripy.data.remote.wikipedia

import retrofit2.http.GET
import retrofit2.http.Path

/** API REST de Wikipedia en français : résumé d'une page. */
interface WikipediaApi {

    @GET("api/rest_v1/page/summary/{title}")
    suspend fun getSummary(@Path("title") title: String): WikiSummaryDto

    companion object {
        const val BASE_URL = "https://fr.wikipedia.org/"
    }
}

data class WikiSummaryDto(
    /** « standard » pour un article, « disambiguation » pour une page d'homonymie. */
    val type: String?,
    val extract: String?,
)
