package com.sillytavern.android.runner.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Url

interface ScriptApi {
    @GET
    suspend fun downloadScript(@Url url: String): ResponseBody
}
