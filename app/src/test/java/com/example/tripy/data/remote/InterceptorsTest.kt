package com.example.tripy.data.remote

import okhttp3.Headers.Companion.headersOf
import org.junit.Test

class InterceptorsTest {

    @Test
    fun `le User-Agent est un en-tête HTTP valide`() {
        // OkHttp refuse les caractères non ASCII (ex. « é ») et plantait l'app.
        headersOf("User-Agent", TRIPY_USER_AGENT)
    }
}
