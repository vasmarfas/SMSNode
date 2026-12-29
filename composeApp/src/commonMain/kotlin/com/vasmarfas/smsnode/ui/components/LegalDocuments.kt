package com.vasmarfas.smsnode.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import smsnode.composeapp.generated.resources.Res
import smsnode.composeapp.generated.resources.apache_license
import smsnode.composeapp.generated.resources.back
import smsnode.composeapp.generated.resources.close
import smsnode.composeapp.generated.resources.copyright_notice
import smsnode.composeapp.generated.resources.document_unavailable
import smsnode.composeapp.generated.resources.legal_documents
import smsnode.composeapp.generated.resources.loading
import smsnode.composeapp.generated.resources.privacy_policy
import smsnode.composeapp.generated.resources.software_license
import smsnode.composeapp.generated.resources.terms_of_use
import smsnode.composeapp.generated.resources.third_party_licenses

private enum class Document(val title: StringResource, val file: String) {
    Terms(Res.string.terms_of_use, "terms.txt"),
    Privacy(Res.string.privacy_policy, "privacy.txt"),
    License(Res.string.software_license, "LICENSE.txt"),
    ThirdParty(Res.string.third_party_licenses, "THIRD_PARTY_LICENSES.md"),
    Apache(Res.string.apache_license, "Apache-2.0.txt"),
    Copyright(Res.string.copyright_notice, "COPYRIGHT.txt")
}

@OptIn(ExperimentalResourceApi::class)
@Composable
internal fun LegalDocuments() {
    var visible by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Document?>(null) }
    TextButton(onClick = { visible = true }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.legal_documents))
    }
    if (!visible) return

    val document = selected
    val close = {
        visible = false
        selected = null
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(document?.title ?: Res.string.legal_documents)) },
        text = {
            if (document == null) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Document.entries.forEach { item ->
                        TextButton(onClick = { selected = item }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(item.title))
                        }
                    }
                }
            } else {
                val unavailable = stringResource(Res.string.document_unavailable)
                val content by produceState<String?>(null, document) {
                    value = try {
                        Res.readBytes("files/${document.file}").decodeToString()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        unavailable
                    }
                }
                SelectionContainer {
                    Text(
                        text = content ?: stringResource(Res.string.loading),
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = close) { Text(stringResource(Res.string.close)) }
        },
        dismissButton = {
            if (document != null) {
                TextButton(onClick = { selected = null }) { Text(stringResource(Res.string.back)) }
            }
        }
    )
}
