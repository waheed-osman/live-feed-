package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.ChannelCategory
import com.example.data.model.ChannelEntity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditChannelDialog(
    initialChannel: ChannelEntity? = null,
    defaultPrivate: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialChannel?.name ?: "") }
    var streamUrl by remember { mutableStateOf(initialChannel?.streamUrl ?: "") }
    var hdUrl by remember { mutableStateOf(initialChannel?.hdUrl ?: "") }
    var sdUrl by remember { mutableStateOf(initialChannel?.sdUrl ?: "") }
    var lowUrl by remember { mutableStateOf(initialChannel?.lowUrl ?: "") }
    var frequency by remember { mutableStateOf(initialChannel?.frequency ?: "") }
    var category by remember {
        mutableStateOf(
            initialChannel?.categoryEnum
                ?: if (defaultPrivate) ChannelCategory.CUSTOM else ChannelCategory.GENERAL
        )
    }
    var isPrivate by remember { mutableStateOf(initialChannel?.isPrivate ?: defaultPrivate) }
    var isFavorite by remember { mutableStateOf(initialChannel?.isFavorite ?: false) }
    var showMultiQuality by remember {
        mutableStateOf(
            !initialChannel?.hdUrl.isNullOrBlank() ||
                !initialChannel?.sdUrl.isNullOrBlank() ||
                !initialChannel?.lowUrl.isNullOrBlank()
        )
    }

    val selectableCategories = listOf(
        ChannelCategory.GENERAL,
        ChannelCategory.NEWS,
        ChannelCategory.SPORTS,
        ChannelCategory.RELIGIOUS,
        ChannelCategory.DOCUMENTARY,
        ChannelCategory.KIDS,
        ChannelCategory.CUSTOM
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialChannel == null) "إضافة قناة جديدة" else "تعديل بيانات القناة",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم القناة") },
                    placeholder = { Text("مثال: قناة النيل الثقافية") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_name_input")
                )

                OutlinedTextField(
                    value = streamUrl,
                    onValueChange = { streamUrl = it },
                    label = { Text("رابط البث الرئيسي (m3u8 / mpd)") },
                    placeholder = { Text("https://example.com/live/index.m3u8") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_url_input")
                )

                OutlinedTextField(
                    value = frequency,
                    onValueChange = { frequency = it },
                    label = { Text("تردد النايل سات (اختياري)") },
                    placeholder = { Text("11938 V 27500") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                TextButton(
                    onClick = { showMultiQuality = !showMultiQuality },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(
                        imageVector = if (showMultiQuality) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("روابط جودات إضافية (HD / SD / 360p)")
                }

                AnimatedVisibility(visible = showMultiQuality) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hdUrl,
                            onValueChange = { hdUrl = it },
                            label = { Text("رابط جودة عالية 1080p/720p (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = sdUrl,
                            onValueChange = { sdUrl = it },
                            label = { Text("رابط جودة متوسطة 480p (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = lowUrl,
                            onValueChange = { lowUrl = it },
                            label = { Text("رابط توفير البيانات 360p (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Text(
                    text = "التصنيف",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectableCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.arabicTitle) }
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("قناة خاصة (تظهر في قسم الخاصة)", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isPrivate,
                        onCheckedChange = { isPrivate = it },
                        modifier = Modifier.testTag("channel_private_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("إضافة إلى المفضلة", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
                        modifier = Modifier.testTag("channel_favorite_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initialChannel?.id,
                        name,
                        streamUrl,
                        hdUrl,
                        sdUrl,
                        lowUrl,
                        frequency,
                        category,
                        isPrivate,
                        isFavorite
                    )
                    onDismiss()
                },
                enabled = name.isNotBlank() && streamUrl.isNotBlank(),
                modifier = Modifier.testTag("save_channel_button")
            ) {
                Text("حفظ القناة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun ImportM3uDialog(
    defaultPrivate: Boolean = false,
    onDismiss: () -> Unit,
    onImportUrl: (url: String, isPrivate: Boolean) -> Unit,
    onImportText: (rawText: String, isPrivate: Boolean) -> Unit
) {
    val context = LocalContext.current
    var m3uUrl by remember { mutableStateOf("") }
    var rawText by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(defaultPrivate) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { text ->
                if (text.isNotBlank()) {
                    onImportText(text, isPrivate)
                    onDismiss()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("استيراد قائمة قنوات M3U", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = m3uUrl,
                    onValueChange = { m3uUrl = it },
                    label = { Text("رابط قائمة M3U / M3U8") },
                    placeholder = { Text("https://example.com/playlist.m3u") },
                    leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("m3u_url_input")
                )

                OutlinedButton(
                    onClick = {
                        onImportUrl(com.example.data.repository.ChannelRepository.FREE_ARABIC_FTA_M3U_URL, isPrivate)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_free_arabic_fta_button")
                ) {
                    Icon(Icons.Filled.Link, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("جلب قنوات عربية مفتوحة مجاناً")
                }

                OutlinedButton(
                    onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.FileOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("اختيار ملف M3U من الجهاز")
                }

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("أو الصق محتوى #EXTM3U هنا") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("استيراد كقنوات خاصة", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (m3uUrl.isNotBlank()) {
                        onImportUrl(m3uUrl, isPrivate)
                    } else if (rawText.isNotBlank()) {
                        onImportText(rawText, isPrivate)
                    }
                    onDismiss()
                },
                enabled = m3uUrl.isNotBlank() || rawText.isNotBlank(),
                modifier = Modifier.testTag("confirm_import_m3u_button")
            ) {
                Text("استيراد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun PinSetupDialog(
    onDismiss: () -> Unit,
    onConfirmPin: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        title = { Text("تعيين رمز سري للقنوات الخاصة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "أدخل رمزاً من 4 أرقام لحماية قسم القنوات الخاصة.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pin = it },
                    label = { Text("الرمز السري (4 أرقام)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmPin(pin)
                    onDismiss()
                },
                enabled = pin.length == 4
            ) {
                Text("تفعيل القفل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
