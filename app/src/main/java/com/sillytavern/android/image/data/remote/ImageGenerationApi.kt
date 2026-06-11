package com.sillytavern.android.image.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ImageGenerationApi {
    @POST("v1/images/generations")
    suspend fun generateImage(
        @Header("Authorization") authorization: String,
        @Body request: ImageGenerationRequest
    ): ImageGenerationResponse
}

data class ImageGenerationRequest(
    @SerializedName("prompt")
    val prompt: String,
    @SerializedName("n")
    val n: Int = 1,
    @SerializedName("size")
    val size: String = "1024x1024",
    @SerializedName("response_format")
    val responseFormat: String = "url"
)

data class ImageGenerationResponse(
    @SerializedName("created")
    val created: Long,
    @SerializedName("data")
    val data: List<ImageData>
)

data class ImageData(
    @SerializedName("url")
    val url: String?,
    @SerializedName("b64_json")
    val b64Json: String?
)
