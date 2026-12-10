package com.example.data.repository

import com.example.data.local.ChannelDao
import com.example.data.local.SeedChannels
import com.example.data.m3u.M3uFetcher
import com.example.data.m3u.M3uParser
import com.example.data.model.ChannelEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ChannelRepository(
    private val dao: ChannelDao,
    private val m3uFetcher: M3uFetcher = M3uFetcher()
) {
    private val seedMutex = Mutex()

    val publicChannels: Flow<List<ChannelEntity>> = dao.observePublicChannels()
    val favoritePublicChannels: Flow<List<ChannelEntity>> = dao.observeFavoritePublicChannels()
    val allFavoriteChannels: Flow<List<ChannelEntity>> = dao.observeAllFavoriteChannels()
    val privateChannels: Flow<List<ChannelEntity>> = dao.observePrivateChannels()
    val managementChannels: Flow<List<ChannelEntity>> = dao.observeAllChannelsForManagement()
    val recentlyWatched: Flow<List<ChannelEntity>> = dao.observeRecentlyWatched()

    suspend fun ensureSeeded() = seedMutex.withLock {
        if (dao.getChannelCount() == 0) {
            dao.insertChannels(SeedChannels.getDefaultNilesatChannels())
        }
    }

    suspend fun getChannelById(id: Long): ChannelEntity? = dao.getChannelById(id)

    suspend fun addChannel(channel: ChannelEntity): Long {
        return dao.insertChannel(channel.copy(isUserAdded = true))
    }

    suspend fun updateChannel(channel: ChannelEntity) {
        dao.updateChannel(channel)
    }

    suspend fun deleteOrHideChannel(channel: ChannelEntity) {
        if (channel.isUserAdded) {
            dao.deleteChannelById(channel.id)
        } else {
            dao.setHidden(channel.id, true)
        }
    }

    suspend fun toggleHidden(channel: ChannelEntity) {
        dao.setHidden(channel.id, !channel.isHidden)
    }

    suspend fun toggleFavorite(channel: ChannelEntity) {
        dao.setFavorite(channel.id, !channel.isFavorite)
    }

    suspend fun togglePrivate(channel: ChannelEntity) {
        dao.setPrivate(channel.id, !channel.isPrivate)
    }

    suspend fun markWatched(channelId: Long) {
        dao.updateLastWatched(channelId, System.currentTimeMillis())
    }

    suspend fun restoreDefaultChannels() {
        dao.restoreBuiltInChannels()
    }

    suspend fun importM3uFromUrl(url: String, markAsPrivate: Boolean): Result<Int> {
        val fetchResult = m3uFetcher.fetchFromUrl(url)
        return fetchResult.mapCatching { raw ->
            val existing = dao.getExistingStreamUrls().toSet()
            val parsed = M3uParser.parse(raw, markAsPrivate)
                .filterNot { it.streamUrl in existing }
            if (parsed.isEmpty()) {
                throw IllegalStateException("جميع القنوات في القائمة موجودة بالفعل أو لا توجد روابط صالحة")
            }
            dao.insertChannels(parsed)
            parsed.size
        }
    }

    suspend fun importM3uFromText(rawText: String, markAsPrivate: Boolean): Result<Int> {
        return runCatching {
            val existing = dao.getExistingStreamUrls().toSet()
            val parsed = M3uParser.parse(rawText, markAsPrivate)
                .filterNot { it.streamUrl in existing }
            if (parsed.isEmpty()) {
                throw IllegalStateException("لم يتم العثور على قنوات جديدة أو روابط صالحة (http/https)")
            }
            dao.insertChannels(parsed)
            parsed.size
        }
    }

    companion object {
        const val FREE_ARABIC_FTA_M3U_URL = "https://iptv-org.github.io/iptv/languages/ara.m3u"
    }
}
