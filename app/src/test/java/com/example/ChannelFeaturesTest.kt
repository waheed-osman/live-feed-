package com.example

import com.example.data.m3u.M3uParser
import com.example.data.model.ChannelCategory
import com.example.data.model.ChannelEntity
import com.example.data.model.QualityPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelFeaturesTest {

    @Test
    fun m3uParser_parsesChannelsAndGroups() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 tvg-logo="https://example.com/logo.png" group-title="News",قناة الأخبار
            https://example.com/news/index.m3u8
            #EXTINF:-1 group-title="Sports",قناة الرياضة
            http://example.com/sports/live.m3u8
        """.trimIndent()

        val parsed = M3uParser.parse(sampleM3u, markAsPrivate = false)
        assertEquals(2, parsed.size)
        assertEquals("قناة الأخبار", parsed[0].name)
        assertEquals(ChannelCategory.NEWS, parsed[0].categoryEnum)
        assertEquals("https://example.com/logo.png", parsed[0].logoUrl)
        assertEquals(ChannelCategory.SPORTS, parsed[1].categoryEnum)
        assertTrue(parsed[0].isUserAdded)
    }

    @Test
    fun channelEntity_resolvesExplicitQualityUrls() {
        val channel = ChannelEntity(
            name = "قناة تجريبية",
            category = ChannelCategory.GENERAL.name,
            streamUrl = "https://example.com/auto.m3u8",
            hdUrl = "https://example.com/hd.m3u8",
            sdUrl = "https://example.com/sd.m3u8",
            lowUrl = "https://example.com/low.m3u8"
        )

        assertEquals("https://example.com/auto.m3u8", channel.urlForPreset(QualityPreset.AUTO))
        assertEquals("https://example.com/hd.m3u8", channel.urlForPreset(QualityPreset.FHD_1080))
        assertEquals("https://example.com/hd.m3u8", channel.urlForPreset(QualityPreset.HD_720))
        assertEquals("https://example.com/sd.m3u8", channel.urlForPreset(QualityPreset.SD_480))
        assertEquals("https://example.com/low.m3u8", channel.urlForPreset(QualityPreset.LD_360))
    }
}
