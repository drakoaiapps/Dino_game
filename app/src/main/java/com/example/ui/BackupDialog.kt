package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSlate
import com.example.ui.theme.CreamText
import com.example.ui.theme.CyanDash
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.DuskSurface
import com.example.ui.theme.LavaCrimson
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianNight

@Composable
fun BackupDialog(
    onExportCode: () -> String,
    onImportCode: (String) -> Boolean,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var codeInput by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onExportJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                isError = false
                statusMessage = "Arquivo .json salvo! Guarde bem pra restaurar quando atualizar."
            }.onFailure {
                isError = true
                statusMessage = "Não foi possível salvar o arquivo."
            }
        }
    }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.onSuccess { raw ->
                if (raw != null && onImportJson(raw)) {
                    isError = false
                    statusMessage = "Progresso restaurado do arquivo com sucesso!"
                } else {
                    isError = true
                    statusMessage = "Arquivo inválido ou corrompido."
                }
            }.onFailure {
                isError = true
                statusMessage = "Erro ao ler o arquivo selecionado."
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianNight.copy(alpha = 0.72f))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = DuskSurface,
                border = BorderStroke(2.dp, AmberGold.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 680.dp),
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, tint = AmberGold, modifier = Modifier.size(24.dp))
                            Column {
                                Text("BACKUP DO SAVE", style = MaterialTheme.typography.headlineSmall, color = AmberGold)
                                Text(
                                    "Salve ou restaure seu progresso ao atualizar o APK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSand,
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("backup_close_button")) {
                            Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = CreamText)
                        }
                    }

                    // Tip about Android APK signatures
                    Surface(
                        color = CyanDash.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CyanDash.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Dica: Se o Android pedir pra desinstalar antes de instalar uma atualização, copie o código abaixo ou salve o arquivo .json antes! Assim você recupera 100% dos dinos, skins e maestrias.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                            color = CreamText.copy(alpha = 0.92f),
                            modifier = Modifier.padding(10.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Left: Export / Import File
                        Surface(
                            color = CardSlate,
                            border = BorderStroke(1.dp, CardBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("POR ARQUIVO (.JSON)", style = MaterialTheme.typography.labelLarge, color = DinoEmerald)
                                Button(
                                    onClick = { createDocLauncher.launch("dino_caos_save.json") },
                                    colors = ButtonDefaults.buttonColors(containerColor = DinoEmerald, contentColor = ObsidianNight),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("backup_save_json"),
                                ) {
                                    Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("SALVAR ARQUIVO", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                }
                                OutlinedButton(
                                    onClick = { openDocLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                    border = BorderStroke(1.5.dp, CyanDash),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("backup_load_json"),
                                ) {
                                    Icon(Icons.Filled.FileUpload, contentDescription = null, tint = CyanDash, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("ABRIR ARQUIVO", color = CyanDash, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                }
                            }
                        }

                        // Right: Copy / Paste Code
                        Surface(
                            color = CardSlate,
                            border = BorderStroke(1.dp, CardBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.15f),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("POR CÓDIGO (COPIAR/COLAR)", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                                Button(
                                    onClick = {
                                        val code = onExportCode()
                                        clipboard.setText(AnnotatedString(code))
                                        isError = false
                                        statusMessage = "Código copiado! Cole em suas notas ou WhatsApp."
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianNight),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("backup_copy_code"),
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("COPIAR CÓDIGO", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                }
                                OutlinedTextField(
                                    value = codeInput,
                                    onValueChange = { codeInput = it },
                                    placeholder = { Text("Cole aqui DINO2:...", fontSize = 11.sp, color = MutedSand) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = CreamText,
                                        unfocusedTextColor = CreamText,
                                        focusedBorderColor = AmberGold,
                                        unfocusedBorderColor = CardBorder,
                                        cursorColor = AmberGold,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("backup_code_input"),
                                )
                                Button(
                                    onClick = {
                                        val pasted = codeInput.ifBlank { clipboard.getText()?.text.orEmpty() }
                                        if (pasted.isNotBlank() && onImportCode(pasted)) {
                                            isError = false
                                            statusMessage = "Save restaurado pelo código com sucesso!"
                                            codeInput = ""
                                        } else {
                                            isError = true
                                            statusMessage = "Código inválido! Verifique se copiou inteiro."
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyanDash, contentColor = ObsidianNight),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("backup_restore_code"),
                                ) {
                                    Icon(Icons.Filled.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("RESTAURAR CÓDIGO", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                }
                            }
                        }
                    }

                    if (statusMessage != null) {
                        Surface(
                            color = (if (isError) LavaCrimson else DinoEmerald).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, if (isError) LavaCrimson else DinoEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = statusMessage!!,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isError) LavaCrimson else DinoEmerald,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
