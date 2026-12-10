package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val streamUrl: String,
    val hdUrl: String? = null,
    val sdUrl: String? = null,
    val lowUrl: String? = null,
    val frequency: String = "",
    val logoUrl: String? = null,
    val accentHex: Long = 0xFFF5B041,
    val isFavorite: Boolean = false,
    val isPrivate: Boolean = false,
    val isUserAdded: Boolean = false,
    val isHidden: Boolean = false,
    val sortOrder: Int = 0,
    val lastWatchedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
) {
    val categoryEnum: ChannelCategory
        get() = ChannelCategory.fromString(category)

    val hasMultipleExplicitQualities: Boolean
        get() = !hdUrl.isNullOrBlank() || !sdUrl.isNullOrBlank() || !lowUrl.isNullOrBlank()

    fun urlForPreset(preset: QualityPreset): String {
        return when (preset) {
            QualityPreset.AUTO -> streamUrl
            QualityPreset.FHD_1080, QualityPreset.HD_720 -> hdUrl?.takeIf { it.isNotBlank() } ?: streamUrl
            QualityPreset.SD_480 -> sdUrl?.takeIf { it.isNotBlank() } ?: streamUrl
            QualityPreset.LD_360 -> lowUrl?.takeIf { it.isNotBlank() } ?: sdUrl?.takeIf { it.isNotBlank() } ?: streamUrl
        }
    }
}
