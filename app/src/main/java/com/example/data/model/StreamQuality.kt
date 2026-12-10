package com.example.data.model

enum class QualityPreset(
    val arabicLabel: String,
    val shortBadge: String,
    val maxHeight: Int,
    val maxBitrate: Int
) {
    AUTO("تلقائي (حسب السرعة)", "Auto", Int.MAX_VALUE, Int.MAX_VALUE),
    FHD_1080("فائق الدقة 1080p", "1080p", 1080, 6_000_000),
    HD_720("عالي الدقة 720p", "720p", 720, 3_000_000),
    SD_480("جودة متوسطة 480p", "480p", 480, 1_500_000),
    LD_360("توفير البيانات 360p", "360p", 360, 800_000);

    companion object {
        fun fromString(value: String?): QualityPreset {
            return entries.firstOrNull { it.name == value } ?: AUTO
        }
    }
}

data class DetectedVideoTrack(
    val groupIndex: Int,
    val trackIndex: Int,
    val width: Int,
    val height: Int,
    val bitrate: Int,
    val isSelected: Boolean
) {
    val label: String
        get() = when {
            height >= 1080 -> "${height}p FHD"
            height >= 720 -> "${height}p HD"
            height > 0 -> "${height}p SD"
            bitrate > 0 -> "${bitrate / 1000} kbps"
            else -> "قياسي"
        }

    val bitrateLabel: String
        get() = if (bitrate > 0) "${String.format("%.1f", bitrate / 1_000_000f)} Mbps" else ""
}

enum class AspectMode(val arabicLabel: String) {
    FIT("ملاءمة"),
    FILL("ملء الشاشة"),
    ZOOM("تكبير")
}
