package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChannelEntity
import com.example.data.model.QualityPreset
import com.example.ui.NileUiState
import com.example.ui.components.ChannelLogoBadge
import com.example.ui.theme.LiveCrimson

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManageChannelsScreen(
    uiState: NileUiState,
    onAddChannel: () -> Unit,
    onEditChannel: (ChannelEntity) -> Unit,
    onDeleteOrHideChannel: (ChannelEntity) -> Unit,
    onToggleHidden: (ChannelEntity) -> Unit,
    onToggleFavorite: (ChannelEntity) -> Unit,
    onTogglePrivate: (ChannelEntity) -> Unit,
    onImportM3u: () -> Unit,
    onRestoreDefaults: () -> Unit,
    onSelectDefaultQuality: (QualityPreset) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "إدارة القنوات والإعدادات",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "خدمة مجانية 100% بدون اشتراكات أو حسابات • أضف قنواتك أو استورد قوائم M3U.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "جودة التشغيل الافتراضية",
                        style = MaterialTheme.typography.titleMedium
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QualityPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = uiState.preferences.defaultQuality == preset,
                                onClick = { onSelectDefaultQuality(preset) },
                                label = { Text(preset.shortBadge) },
                                modifier = Modifier.testTag("default_quality_${preset.name}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الوضع الليلي السينمائي",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = uiState.preferences.isDarkTheme,
                            onCheckedChange = onToggleDarkTheme,
                            modifier = Modifier.testTag("manage_dark_theme_switch")
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddChannel,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("manage_add_channel_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة قناة")
                }

                OutlinedButton(
                    onClick = onImportM3u,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("manage_import_m3u_button")
                ) {
                    Icon(Icons.Filled.FileDownload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("استيراد M3U")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "جميع القنوات (${uiState.managementChannels.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(
                    onClick = onRestoreDefaults,
                    modifier = Modifier.testTag("restore_defaults_button")
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("استعادة الافتراضي")
                }
            }
        }

        items(uiState.managementChannels, key = { "mgmt_${it.id}" }) { channel ->
            ManagementChannelRow(
                channel = channel,
                onEdit = { onEditChannel(channel) },
                onToggleFavorite = { onToggleFavorite(channel) },
                onTogglePrivate = { onTogglePrivate(channel) },
                onToggleHidden = { onToggleHidden(channel) },
                onDelete = { onDeleteOrHideChannel(channel) }
            )
        }
    }
}

@Composable
private fun ManagementChannelRow(
    channel: ChannelEntity,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePrivate: () -> Unit,
    onToggleHidden: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChannelLogoBadge(channel = channel, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(channel.categoryEnum.arabicTitle)
                            if (channel.isUserAdded) append(" • مضافة يدوياً")
                            if (channel.isHidden) append(" • مخفية")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "تعديل ${channel.name}")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (channel.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "تفضيل",
                            tint = if (channel.isFavorite) LiveCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onTogglePrivate,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (channel.isPrivate) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = if (channel.isPrivate) "إخراج من الخاصة" else "نقل للخاصة",
                            tint = if (channel.isPrivate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!channel.isUserAdded) {
                        IconButton(
                            onClick = onToggleHidden,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (channel.isHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (channel.isHidden) "إظهار" else "إخفاء",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = if (channel.isUserAdded) "حذف" else "إخفاء",
                        tint = LiveCrimson
                    )
                }
            }
        }
    }
}
