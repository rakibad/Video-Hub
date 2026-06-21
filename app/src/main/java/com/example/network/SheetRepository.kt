package com.example.network

import com.example.model.AppConfig
import com.example.model.ButtonItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

object SheetRepository {
    private val client = OkHttpClient()

    // Example public google sheet CSV format: 
    // Type, Title, ImageUrl, ActionUrl
    // Button, Watch 1, https://..., https://...
    // Notification, Notice, , Important Notice!
    // AdEnabled, true, , 
    // CustomAd, , https://..., https://...

    suspend fun fetchConfig(csvUrl: String): Result<AppConfig> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(csvUrl).build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(IOException("Unexpected code $response"))
            }

            val csvData = response.body?.string() ?: ""
            Result.success(parseCsv(csvData))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseCsv(csvString: String): AppConfig {
        val lines = csvString.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        val buttons = mutableListOf<ButtonItem>()
        var noticeText: String? = null
        var showAds = true
        var customAdImage: String? = null
        var customAdUrl: String? = null

        // Skipping header line if present
        var startIndex = 0
        if (lines.isNotEmpty() && lines[0].lowercase().contains("type")) {
            startIndex = 1
        }

        for (i in startIndex until lines.size) {
            val line = lines[i]
            // Simple CSV parsing that handles quotes simply
            // In a production app, use a real CSV parser. Here we assume simple structure without newlines inside columns.
            // Split by comma ignoring commas within quotes is complex, let's just split by comma and trim.
            val parts = line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)".toRegex()).map { 
                it.trim().removePrefix("\"").removeSuffix("\"") 
            }
            
            if (parts.isEmpty()) continue
            
            val type = parts.getOrNull(0)?.lowercase() ?: ""
            val title = parts.getOrNull(1) ?: ""
            val img = parts.getOrNull(2) ?: ""
            val url = parts.getOrNull(3) ?: ""

            when (type) {
                "button" -> {
                    buttons.add(ButtonItem(title, img, url))
                }
                "notification", "notice" -> {
                    noticeText = url.takeIf { it.isNotBlank() } ?: title
                }
                "adenabled", "showads" -> {
                    showAds = title.lowercase() == "true" || title == "1"
                }
                "customad" -> {
                    customAdImage = img
                    customAdUrl = url
                }
            }
        }

        return AppConfig(
            buttons = buttons,
            noticeText = noticeText,
            showAds = showAds,
            customAdImageUrl = customAdImage,
            customAdTargetUrl = customAdUrl
        )
    }
}
