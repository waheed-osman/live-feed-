package com.example.data.m3u

import com.example.data.model.ChannelCategory
import com.example.data.model.ChannelEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object M3uParser {
    private val logoRegex = Regex("""tvg-logo="([^"]+)"""")
    private val groupRegex = Regex("""group-title="([^"]+)"""")

    private val accentPalette = listOf(
        0xFFF5B041L,
        0xFF2DD4BFL,
        0xFF38BDF8L,
        0xFFA78BFAL,
        0xFFFB7185L,
        0xFF34D399L
    )

    fun parse(content: String, markAsPrivate: Boolean): List<ChannelEntity> {
        val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val result = mutableListOf<ChannelEntity>()
        var pendingName: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null

        for (line in lines) {
            if (line.startsWith("#EXTINF:", ignoreCase = true)) {
                pendingLogo = logoRegex.find(line)?.groupValues?.getOrNull(1)
                pendingGroup = groupRegex.find(line)?.groupValues?.getOrNull(1)
                val commaIdx = line.lastIndexOf(',')
                pendingName = if (commaIdx != -1 && commaIdx + 1 < line.length) {
                    line.substring(commaIdx + 1).trim()
                } else {
                    "قناة مضافة"
                }
            } else if (!line.startsWith("#") && (line.startsWith("http://", true) || line.startsWith("https://", true))) {
                val idx = result.size
                val name = pendingName?.takeIf { it.isNotBlank() } ?: "قناة ${idx + 1}"
                val category = if (markAsPrivate) {
                    ChannelCategory.CUSTOM
                } else {
                    ChannelCategory.fromM3uGroup(pendingGroup)
                }
                result.add(
                    ChannelEntity(
                        name = name,
                        category = category.name,
                        streamUrl = line,
                        frequency = "IPTV / M3U",
                        logoUrl = pendingLogo,
                        accentHex = accentPalette[idx % accentPalette.size],
                        isPrivate = markAsPrivate,
                        isUserAdded = true,
                        sortOrder = 1000 + idx
                    )
                )
                pendingName = null
                pendingLogo = null
                pendingGroup = null
            }
        }
        return result
    }
}

class M3uFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun fetchFromUrl(url: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url.trim())
                .header("User-Agent", "NileLive-Android/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("فشل الاتصال بالرابط (رمز ${response.code})")
                    )
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    return@withContext Result.failure(IllegalStateException("ملف القائمة فارغ"))
                }
                Result.success(body)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
