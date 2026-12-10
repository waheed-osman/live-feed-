package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.NileDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.ChannelCategory
import com.example.data.model.ChannelEntity
import com.example.data.model.QualityPreset
import com.example.data.repository.ChannelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NileUiState(
    val isLoading: Boolean = true,
    val publicChannels: List<ChannelEntity> = emptyList(),
    val favoriteChannels: List<ChannelEntity> = emptyList(),
    val privateChannels: List<ChannelEntity> = emptyList(),
    val managementChannels: List<ChannelEntity> = emptyList(),
    val recentlyWatched: List<ChannelEntity> = emptyList(),
    val selectedCategory: ChannelCategory = ChannelCategory.ALL,
    val searchQuery: String = "",
    val preferences: UserPreferences = UserPreferences(),
    val isPrivateVaultUnlocked: Boolean = false,
    val statusMessage: String? = null
) {
    val filteredPublicChannels: List<ChannelEntity>
        get() = publicChannels.filter { channel ->
            val matchesCategory = selectedCategory == ChannelCategory.ALL ||
                channel.categoryEnum == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                channel.name.contains(searchQuery, ignoreCase = true) ||
                channel.frequency.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }

    val filteredFavoriteChannels: List<ChannelEntity>
        get() = favoriteChannels.filter { channel ->
            searchQuery.isBlank() ||
                channel.name.contains(searchQuery, ignoreCase = true) ||
                channel.frequency.contains(searchQuery, ignoreCase = true)
        }
}

class NileViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NileDatabase.getInstance(application)
    private val repository = ChannelRepository(database.channelDao())
    private val prefsRepository = UserPreferencesRepository(application)

    private val _selectedCategory = MutableStateFlow(ChannelCategory.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _isPrivateVaultUnlocked = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _isSeeded = MutableStateFlow(false)

    private val _activeChannel = MutableStateFlow<ChannelEntity?>(null)
    val activeChannel: StateFlow<ChannelEntity?> = _activeChannel.asStateFlow()

    val uiState: StateFlow<NileUiState> = combine(
        repository.publicChannels,
        repository.allFavoriteChannels,
        repository.privateChannels,
        repository.managementChannels,
        repository.recentlyWatched,
        _selectedCategory,
        _searchQuery,
        prefsRepository.preferencesFlow,
        _isPrivateVaultUnlocked,
        _statusMessage,
        _isSeeded
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val publicList = values[0] as List<ChannelEntity>
        @Suppress("UNCHECKED_CAST")
        val favList = values[1] as List<ChannelEntity>
        @Suppress("UNCHECKED_CAST")
        val privateList = values[2] as List<ChannelEntity>
        @Suppress("UNCHECKED_CAST")
        val mgmtList = values[3] as List<ChannelEntity>
        @Suppress("UNCHECKED_CAST")
        val recentList = values[4] as List<ChannelEntity>
        val category = values[5] as ChannelCategory
        val query = values[6] as String
        val prefs = values[7] as UserPreferences
        val unlocked = values[8] as Boolean
        val status = values[9] as String?
        val seeded = values[10] as Boolean

        NileUiState(
            isLoading = !seeded,
            publicChannels = publicList,
            favoriteChannels = favList,
            privateChannels = privateList,
            managementChannels = mgmtList,
            recentlyWatched = recentList,
            selectedCategory = category,
            searchQuery = query,
            preferences = prefs,
            isPrivateVaultUnlocked = unlocked || !prefs.isPrivateLockEnabled,
            statusMessage = status
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NileUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    fun selectCategory(category: ChannelCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun openChannel(channel: ChannelEntity) {
        _activeChannel.value = channel
        viewModelScope.launch {
            repository.markWatched(channel.id)
        }
    }

    suspend fun loadChannelById(id: Long): ChannelEntity? {
        val loaded = repository.getChannelById(id)
        if (loaded != null) {
            _activeChannel.value = loaded
            repository.markWatched(loaded.id)
        }
        return loaded
    }

    fun toggleFavorite(channel: ChannelEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(channel)
            if (_activeChannel.value?.id == channel.id) {
                _activeChannel.value = channel.copy(isFavorite = !channel.isFavorite)
            }
            val msg = if (!channel.isFavorite) "تمت الإضافة إلى المفضلة" else "تمت الإزالة من المفضلة"
            _statusMessage.value = msg
        }
    }

    fun togglePrivate(channel: ChannelEntity) {
        viewModelScope.launch {
            repository.togglePrivate(channel)
            val msg = if (!channel.isPrivate) "تم نقل القناة إلى القنوات الخاصة" else "تمت إعادة القناة للقائمة العامة"
            _statusMessage.value = msg
        }
    }

    fun saveChannel(
        existingId: Long?,
        name: String,
        streamUrl: String,
        hdUrl: String?,
        sdUrl: String?,
        lowUrl: String?,
        frequency: String,
        category: ChannelCategory,
        isPrivate: Boolean,
        isFavorite: Boolean
    ) {
        val trimmedName = name.trim()
        val trimmedUrl = streamUrl.trim()
        if (trimmedName.isBlank() || trimmedUrl.isBlank()) {
            _statusMessage.value = "يرجى إدخال اسم القناة ورابط البث المباشر"
            return
        }
        viewModelScope.launch {
            if (existingId != null && existingId > 0L) {
                val old = repository.getChannelById(existingId)
                if (old != null) {
                    val updated = old.copy(
                        name = trimmedName,
                        streamUrl = trimmedUrl,
                        hdUrl = hdUrl?.trim()?.takeIf { it.isNotBlank() },
                        sdUrl = sdUrl?.trim()?.takeIf { it.isNotBlank() },
                        lowUrl = lowUrl?.trim()?.takeIf { it.isNotBlank() },
                        frequency = frequency.trim().ifBlank { "بث مخصص" },
                        category = category.name,
                        isPrivate = isPrivate,
                        isFavorite = isFavorite
                    )
                    repository.updateChannel(updated)
                    if (_activeChannel.value?.id == existingId) {
                        _activeChannel.value = updated
                    }
                    _statusMessage.value = "تم تحديث بيانات القناة"
                }
            } else {
                val accentPalette = listOf(0xFFF5B041L, 0xFF2DD4BFL, 0xFF38BDF8L, 0xFFA78BFAL, 0xFFFB7185L)
                val accent = accentPalette[(trimmedName.hashCode().let { kotlin.math.abs(it) }) % accentPalette.size]
                val newChannel = ChannelEntity(
                    name = trimmedName,
                    category = category.name,
                    streamUrl = trimmedUrl,
                    hdUrl = hdUrl?.trim()?.takeIf { it.isNotBlank() },
                    sdUrl = sdUrl?.trim()?.takeIf { it.isNotBlank() },
                    lowUrl = lowUrl?.trim()?.takeIf { it.isNotBlank() },
                    frequency = frequency.trim().ifBlank { "بث مخصص" },
                    accentHex = accent,
                    isPrivate = isPrivate,
                    isFavorite = isFavorite,
                    isUserAdded = true,
                    sortOrder = 500
                )
                repository.addChannel(newChannel)
                _statusMessage.value = if (isPrivate) "تمت إضافة القناة الخاصة بنجاح" else "تمت إضافة القناة بنجاح"
            }
        }
    }

    fun deleteOrHideChannel(channel: ChannelEntity) {
        viewModelScope.launch {
            repository.deleteOrHideChannel(channel)
            _statusMessage.value = if (channel.isUserAdded) "تم حذف القناة" else "تم إخفاء القناة (يمكنك استعادتها)"
        }
    }

    fun toggleChannelHidden(channel: ChannelEntity) {
        viewModelScope.launch {
            repository.toggleHidden(channel)
        }
    }

    fun restoreDefaultChannels() {
        viewModelScope.launch {
            repository.restoreDefaultChannels()
            _statusMessage.value = "تمت استعادة جميع قنوات النايل سات الافتراضية"
        }
    }

    fun importM3uFromUrl(url: String, markAsPrivate: Boolean) {
        if (url.isBlank()) {
            _statusMessage.value = "يرجى إدخال رابط ملف M3U صالح"
            return
        }
        viewModelScope.launch {
            _statusMessage.value = "جاري استيراد القنوات..."
            val result = repository.importM3uFromUrl(url, markAsPrivate)
            _statusMessage.value = result.fold(
                onSuccess = { count -> "تم استيراد $count قناة بنجاح" },
                onFailure = { err -> err.message ?: "فشل استيراد القائمة" }
            )
        }
    }

    fun importM3uFromText(rawText: String, markAsPrivate: Boolean) {
        viewModelScope.launch {
            val result = repository.importM3uFromText(rawText, markAsPrivate)
            _statusMessage.value = result.fold(
                onSuccess = { count -> "تم استيراد $count قناة بنجاح" },
                onFailure = { err -> err.message ?: "تعذر قراءة ملف القنوات" }
            )
        }
    }

    fun setDefaultQuality(preset: QualityPreset) {
        viewModelScope.launch {
            prefsRepository.setDefaultQuality(preset)
            _statusMessage.value = "تم حفظ الجودة الافتراضية: ${preset.shortBadge}"
        }
    }

    fun setPrivatePin(pin: String) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            _statusMessage.value = "الرمز السري يجب أن يتكون من 4 أرقام"
            return
        }
        viewModelScope.launch {
            prefsRepository.setPrivatePin(pin, enabled = true)
            _isPrivateVaultUnlocked.value = true
            _statusMessage.value = "تم تفعيل قفل القنوات الخاصة بنجاح"
        }
    }

    fun disablePrivateLock() {
        viewModelScope.launch {
            prefsRepository.disablePrivateLock()
            _isPrivateVaultUnlocked.value = true
            _statusMessage.value = "تم إلغاء قفل القنوات الخاصة"
        }
    }

    fun unlockPrivateVault(enteredPin: String): Boolean {
        val expected = uiState.value.preferences.privatePin
        return if (enteredPin == expected || expected.isBlank()) {
            _isPrivateVaultUnlocked.value = true
            true
        } else {
            _statusMessage.value = "الرمز السري غير صحيح"
            false
        }
    }

    fun lockPrivateVault() {
        if (uiState.value.preferences.isPrivateLockEnabled) {
            _isPrivateVaultUnlocked.value = false
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setDarkTheme(enabled)
        }
    }
}
