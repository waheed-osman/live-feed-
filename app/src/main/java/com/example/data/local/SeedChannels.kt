package com.example.data.local

import com.example.data.model.ChannelCategory
import com.example.data.model.ChannelEntity

object SeedChannels {
    fun getDefaultNilesatChannels(): List<ChannelEntity> = listOf(
        ChannelEntity(
            name = "الجزيرة",
            category = ChannelCategory.NEWS.name,
            streamUrl = "https://live-hls-web-aja.getaj.net/AJA/index.m3u8",
            hdUrl = "https://live-hls-web-aja.getaj.net/AJA/01.m3u8",
            frequency = "10971 V 27500",
            accentHex = 0xFFF59E0B,
            isFavorite = true,
            sortOrder = 1
        ),
        ChannelEntity(
            name = "العربية",
            category = ChannelCategory.NEWS.name,
            streamUrl = "https://live.alarabiya.net/alarabiapublish/alarabiya.smil/playlist.m3u8",
            frequency = "11747 V 27500",
            accentHex = 0xFF8B5CF6,
            isFavorite = true,
            sortOrder = 2
        ),
        ChannelEntity(
            name = "الحدث",
            category = ChannelCategory.NEWS.name,
            streamUrl = "https://live.alarabiya.net/alarabiapublish/alhadath.smil/playlist.m3u8",
            hdUrl = "https://live.alarabiya.net/alarabiapublish/alhadath.smil/alarabiapublish/alhadath_1080p/chunks.m3u8",
            frequency = "11747 V 27500",
            accentHex = 0xFFEF4444,
            sortOrder = 3
        ),
        ChannelEntity(
            name = "سكاي نيوز عربية",
            category = ChannelCategory.NEWS.name,
            streamUrl = "https://stream.skynewsarabia.com/hls/sna.m3u8",
            hdUrl = "https://stream.skynewsarabia.com/hls/sna_720.m3u8",
            frequency = "11977 V 27500",
            accentHex = 0xFF0EA5E9,
            sortOrder = 4
        ),
        ChannelEntity(
            name = "الشرق للأخبار",
            category = ChannelCategory.NEWS.name,
            streamUrl = "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-asharq/10ae30c64e21402c8116a7fb1e5aa789/index.m3u8",
            frequency = "11938 V 27500",
            accentHex = 0xFF06B6D4,
            sortOrder = 5
        ),
        ChannelEntity(
            name = "الإخبارية السعودية",
            category = ChannelCategory.NEWS.name,
            streamUrl = "https://errc-live.sbc.sa/out/v1/a1352e825a074c738ae859b8beec5876/index.m3u8",
            frequency = "12149 H 27500",
            accentHex = 0xFF10B981,
            sortOrder = 6
        ),
        ChannelEntity(
            name = "القرآن الكريم - مكة",
            category = ChannelCategory.RELIGIOUS.name,
            streamUrl = "https://quran-live.sbc.sa/out/v1/712bb9f257d04a628565b93d39fa1dcc/index.m3u8",
            frequency = "12149 H 27500",
            accentHex = 0xFFD97706,
            isFavorite = true,
            sortOrder = 7
        ),
        ChannelEntity(
            name = "تلفزيون دبي",
            category = ChannelCategory.GENERAL.name,
            streamUrl = "https://dmi.safarway.com/dubaitv/index.m3u8",
            frequency = "11785 V 27500",
            accentHex = 0xFF3B82F6,
            sortOrder = 8
        ),
        ChannelEntity(
            name = "أبوظبي الأولى",
            category = ChannelCategory.GENERAL.name,
            streamUrl = "https://admdn2.cdn.mangomolo.com/adtv/smil:adtv.stream.smil/playlist.m3u8",
            frequency = "11411 H 30000",
            accentHex = 0xFF14B8A6,
            sortOrder = 9
        ),
        ChannelEntity(
            name = "سبيستون",
            category = ChannelCategory.KIDS.name,
            streamUrl = "https://spacetoon.live-s.at/spacetoon/index.m3u8",
            frequency = "11785 V 27500",
            accentHex = 0xFFF43F5E,
            sortOrder = 10
        ),
        ChannelEntity(
            name = "الجزيرة الوثائقية",
            category = ChannelCategory.DOCUMENTARY.name,
            streamUrl = "https://live-hls-web-ajd.getaj.net/AJD/index.m3u8",
            frequency = "10971 V 27500",
            accentHex = 0xFFA855F7,
            sortOrder = 11
        ),
        ChannelEntity(
            name = "أبوظبي الرياضية 1",
            category = ChannelCategory.SPORTS.name,
            streamUrl = "https://admdn1.cdn.mangomolo.com/adsports1/smil:adsports1.stream.smil/playlist.m3u8",
            frequency = "11411 H 30000",
            accentHex = 0xFF22C55E,
            sortOrder = 12
        )
    )
}
