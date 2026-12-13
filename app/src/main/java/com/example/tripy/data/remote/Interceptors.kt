package com.example.tripy.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/** Ajoute la clé REST Countries, uniquement pour ce domaine (pas envoyée à Wikipedia). */
class ApiKeyInterceptor(private val host: String, private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != host) return chain.proceed(request)
        return chain.proceed(request.newBuilder().header("Authorization", "Bearer $apiKey").build())
    }
}

/** Identifiant de l'app envoyé aux API. ASCII uniquement : un caractère accentué fait planter OkHttp. */
const val TRIPY_USER_AGENT = "Tripy/1.0 (Android student project)"

/** Wikimedia demande d'identifier l'application dans le User-Agent. */
class UserAgentInterceptor(private val userAgent: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(chain.request().newBuilder().header("User-Agent", userAgent).build())
}
