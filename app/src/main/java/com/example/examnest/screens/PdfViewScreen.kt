package com.example.examnest.screens

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.examnest.screens.helper.ProgressScreen
import com.rizzi.bouquet.ResourceType
import com.rizzi.bouquet.VerticalPDFReader
import com.rizzi.bouquet.rememberVerticalPdfReaderState
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    pdfUrl: String = "",
    pdfName: String = "",
    onBack: () -> Unit = {},
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pdfState = rememberVerticalPdfReaderState(
        resource = ResourceType.Remote(pdfUrl),
        isZoomEnable = true,
        isAccessibleEnable = true
    )

    val currentPageIndex = remember { mutableIntStateOf(0) }
    val totalPages = remember { mutableIntStateOf(0) }

    LaunchedEffect(pdfState.error) {
        pdfState.error?.let {
            Toast.makeText(context, it.message ?: "Error loading PDF", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(pdfState.file) {
        pdfState.file?.let { file ->
            scope.launch(Dispatchers.IO) {
                try {
                    val doc = PDDocument.load(file)
                    totalPages.intValue = doc.numberOfPages
                    doc.close()
                } catch (_: Exception) {}
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pdfName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomBarUI(
                currentPage = currentPageIndex.intValue,
                pageCount = totalPages.intValue,
                onCopyText = {
                    scope.launch {
                        val text = extractPdfText(pdfState.file)
                        if (text.isNullOrBlank()) {
                            Toast.makeText(context, "Unable to extract text", Toast.LENGTH_SHORT).show()
                        } else {
                            copyToClipboard(context, "PDF Text", text)
                            Toast.makeText(context, "Copied text", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onDownload = {
                    val file = pdfState.file
                    if (file != null && file.exists()) {
                        val saved = saveToDownloads(
                            context,
                            file,
                            "$pdfName${System.currentTimeMillis()}.pdf"
                        )
                        if (saved != null)
                            Toast.makeText(context, "Saved: ${saved.absolutePath}", Toast.LENGTH_SHORT).show()
                    } else {
                        enqueueDownload(
                            context,
                            pdfUrl,
                            "$pdfName${System.currentTimeMillis()}.pdf"
                        )
                    }
                }
            )
        }
    ) { inner ->

        Box(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
        ) {

            VerticalPDFReader(
                state = pdfState,
                modifier = Modifier.fillMaxSize()
            )

            if (pdfState.file == null) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    ProgressScreen()
                }
            }
        }
    }

    BackHandler { onBack() }
}

// ------------------ Bottom Bar ----------------------------

@Composable
fun BottomBarUI(
    currentPage: Int,
    pageCount: Int,
    onCopyText: () -> Unit,
    onDownload: () -> Unit
) {

    Box(
        Modifier.fillMaxWidth().height(60.dp),
        contentAlignment = Alignment.Center
    ) {

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Total Page :$pageCount",
                style = MaterialTheme.typography.bodyMedium
            )

            Row {
                IconButton(onClick = onCopyText) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Text")
                }

                IconButton(onClick = onDownload) {
                    Icon(Icons.Default.CloudDownload, contentDescription = "Download PDF")
                }
            }
        }
    }
}

// ---------------- PDF Helper Functions -------------------

private suspend fun extractPdfText(file: File?): String? {
    if (file == null) return null
    return withContext(Dispatchers.IO) {
        try {
            val doc = PDDocument.load(file)
            val stripper = PDFTextStripper()
            val text = stripper.getText(doc)
            doc.close()
            text
        } catch (e: Exception) {
            null
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun saveToDownloads(context: Context, src: File, name: String): File? {
    return try {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: return null
        val dest = File(dir, name)
        src.copyTo(dest, overwrite = true)
        dest
    } catch (e: Exception) {
        null
    }
}

private fun enqueueDownload(context: Context, url: String, name: String) {
    try {
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(name)
            .setDescription("Downloading PDF")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, name)

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)

        Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show()
    } catch (_: Exception) {
        Toast.makeText(context, "Failed to start download", Toast.LENGTH_SHORT).show()
    }
}
