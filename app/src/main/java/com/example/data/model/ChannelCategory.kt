package com.example.data.model

enum class ChannelCategory(val arabicTitle: String) {
    ALL("الكل"),
    NEWS("الأخبار"),
    GENERAL("العامة والمنوعات"),
    SPORTS("الرياضة"),
    RELIGIOUS("القرآن والدينية"),
    KIDS("الأطفال"),
    DOCUMENTARY("الوثائقية"),
    CUSTOM("قنوات خاصة");

    companion object {
        fun fromString(value: String): ChannelCategory {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: GENERAL
        }

        fun fromM3uGroup(group: String?): ChannelCategory {
            if (group.isNullOrBlank()) return CUSTOM
            val lower = group.lowercase()
            return when {
                "news" in lower || "أخبار" in lower || "اخبار" in lower -> NEWS
                "sport" in lower || "رياض" in lower -> SPORTS
                "kid" in lower || "أطفال" in lower || "اطفال" in lower || "cartoon" in lower -> KIDS
                "relig" in lower || "quran" in lower || "قرآن" in lower || "ديني" in lower -> RELIGIOUS
                "doc" in lower || "وثائق" in lower -> DOCUMENTARY
                "general" in lower || "عام" in lower || "منوع" in lower -> GENERAL
                else -> CUSTOM
            }
        }
    }
}
