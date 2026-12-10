package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChannelEntity
import com.example.ui.NileUiState
import com.example.ui.components.LiveChannelCard

@Composable
fun PrivateChannelsScreen(
    uiState: NileUiState,
    activeChannelId: Long?,
    onPlayChannel: (ChannelEntity) -> Unit,
    onToggleFavorite: (ChannelEntity) -> Unit,
    onOpenAddPrivateChannel: () -> Unit,
    onOpenImportM3u: () -> Unit,
    onOpenPinSetup: () -> Unit,
    onUnlockVault: (String) -> Boolean,
    onLockVault: () -> Unit,
    onDisableLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!uiState.isPrivateVaultUnlocked) {
        PrivateVaultLockGate(
            onUnlock = onUnlockVault,
            modifier = modifier
        )
        return
    }

    val privateChannels = uiState.privateChannels

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columnCount = if (maxWidth >= 660.dp) 2 else 1

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(columnCount) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "القنوات الخاصة",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "${privateChannels.size} قناة مخصصة وخاصة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (uiState.preferences.isPrivateLockEnabled) {
                            IconButton(
                                onClick = onLockVault,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "قفل القسم الآن",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            OutlinedButton(onClick = onDisableLock) {
                                Text("إلغاء القفل")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onOpenPinSetup,
                                modifier = Modifier.testTag("setup_pin_button")
                            ) {
                                Icon(Icons.Filled.LockOpen, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تعيين قفل")
                            }
                        }
                    }
                }
            }

            item(span = { GridItemSpan(columnCount) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenAddPrivateChannel,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_private_channel_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إضافة قناة خاصة")
                    }

                    OutlinedButton(
                        onClick = onOpenImportM3u,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_private_m3u_button")
                    ) {
                        Icon(Icons.Filled.FileDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("استيراد M3U")
                    }
                }
            }

            if (privateChannels.isEmpty()) {
                item(span = { GridItemSpan(columnCount) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_channels),
                            contentDescription = "لا توجد قنوات خاصة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .height(170.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Text(
                            text = "مساحتك الخاصة فارغة",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "أضف روابط بثك الخاصة أو ملفات M3U لإدارتها ومشاهدتها هنا بخصوصية تامة.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(privateChannels, key = { "priv_${it.id}" }) { channel ->
                    Box {
                        LiveChannelCard(
                            channel = channel,
                            isActive = channel.id == activeChannelId,
                            onPlayClick = { onPlayChannel(channel) },
                            onFavoriteClick = { onToggleFavorite(channel) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateVaultLockGate(
    onUnlock: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var enteredPin by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "القنوات الخاصة مقفلة",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "القنوات الخاصة محمية برمز",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "أدخل الرمز السري المكون من 4 أرقام للوصول إلى قنواتك الخاصة.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = enteredPin,
            onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) enteredPin = it },
            label = { Text("الرمز السري") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .testTag("pin_unlock_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                if (!onUnlock(enteredPin)) {
                    enteredPin = ""
                }
            },
            enabled = enteredPin.length == 4,
            modifier = Modifier.testTag("pin_unlock_button")
        ) {
            Text("فتح القنوات الخاصة")
        }
    }
}
