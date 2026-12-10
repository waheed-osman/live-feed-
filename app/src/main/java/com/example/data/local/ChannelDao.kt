package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ChannelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {

    @Query("SELECT * FROM channels WHERE isHidden = 0 AND isPrivate = 0 ORDER BY sortOrder ASC, id ASC")
    fun observePublicChannels(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE isHidden = 0 AND isFavorite = 1 AND isPrivate = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeFavoritePublicChannels(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE isHidden = 0 AND isFavorite = 1 ORDER BY sortOrder ASC, id ASC")
    fun observeAllFavoriteChannels(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE isHidden = 0 AND isPrivate = 1 ORDER BY sortOrder ASC, id DESC")
    fun observePrivateChannels(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels ORDER BY isUserAdded DESC, sortOrder ASC, id ASC")
    fun observeAllChannelsForManagement(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE isHidden = 0 AND lastWatchedAt > 0 AND isPrivate = 0 ORDER BY lastWatchedAt DESC LIMIT 6")
    fun observeRecentlyWatched(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE id = :id LIMIT 1")
    suspend fun getChannelById(id: Long): ChannelEntity?

    @Query("SELECT COUNT(*) FROM channels")
    suspend fun getChannelCount(): Int

    @Query("SELECT streamUrl FROM channels")
    suspend fun getExistingStreamUrls(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: ChannelEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<ChannelEntity>)

    @Update
    suspend fun updateChannel(channel: ChannelEntity)

    @Delete
    suspend fun deleteChannel(channel: ChannelEntity)

    @Query("DELETE FROM channels WHERE id = :id")
    suspend fun deleteChannelById(id: Long)

    @Query("UPDATE channels SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE channels SET isPrivate = :isPrivate WHERE id = :id")
    suspend fun setPrivate(id: Long, isPrivate: Boolean)

    @Query("UPDATE channels SET isHidden = :isHidden WHERE id = :id")
    suspend fun setHidden(id: Long, isHidden: Boolean)

    @Query("UPDATE channels SET lastWatchedAt = :timestamp WHERE id = :id")
    suspend fun updateLastWatched(id: Long, timestamp: Long)

    @Query("UPDATE channels SET isHidden = 0 WHERE isUserAdded = 0")
    suspend fun restoreBuiltInChannels()
}
