package com.yourname.phonemarket.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object ImageUploader {
    private const val IMGBB_API_KEY = "50799a3cb1833571d768b6c24e12b473"
    private val client = OkHttpClient()

    suspend fun uploadImage(context: Context, imageUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(imageUri)
                ?: return@withContext Result.failure(Exception("ပုံဖတ်၍မရပါ"))
            val bytes = inputStream.readBytes()
            inputStream.close()

            val base64Image = Base64.encodeToString(bytes, Base64.NO_WRAP)

            val formBody = FormBody.Builder()
                .add("key", IMGBB_API_KEY)
                .add("image", base64Image)
                .build()

            val request = Request.Builder()
                .url("https://api.imgbb.com/1/upload")
                .post(formBody)
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("Upload မအောင်မြင်ပါ: ${response.code}"))
                }
                val json = JSONObject(body)
                val url = json.getJSONObject("data").getString("url")
                Result.success(url)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
