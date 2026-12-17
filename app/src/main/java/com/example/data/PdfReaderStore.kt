package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class PdfDocEntry(
    val uriString: String,
    val name: String,
    val lastPage: Int = 0
)

object PdfReaderStore {

    private const val MAX_RECENT_DOCS = 8

    private val _recentDocs = MutableStateFlow<List<PdfDocEntry>>(emptyList())
    val recentDocs: StateFlow<List<PdfDocEntry>> = _recentDocs.asStateFlow()

    private val _activeDoc = MutableStateFlow<PdfDocEntry?>(null)
    val activeDoc: StateFlow<PdfDocEntry?> = _activeDoc.asStateFlow()

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _pageCount = MutableStateFlow(0)
    val pageCount: StateFlow<Int> = _pageCount.asStateFlow()

    private val _pageBitmap = MutableStateFlow<Bitmap?>(null)
    val pageBitmap: StateFlow<Bitmap?> = _pageBitmap.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _hasError = MutableStateFlow(false)
    val hasError: StateFlow<Boolean> = _hasError.asStateFlow()

    suspend fun openUri(context: Context, uri: Uri, requestedPage: Int? = null) {
        val uriStr = uri.toString()
        val displayName = withContext(Dispatchers.IO) { resolveDisplayName(context, uri) }
        val existingLastPage = _recentDocs.value.firstOrNull { it.uriString == uriStr }?.lastPage ?: 0
        val entry = PdfDocEntry(
            uriString = uriStr,
            name = displayName,
            lastPage = requestedPage ?: existingLastPage
        )
        _activeDoc.value = entry
        _recentDocs.value = (listOf(entry) + _recentDocs.value.filterNot { it.uriString == uriStr })
            .take(MAX_RECENT_DOCS)
        renderPage(context, uri, entry.lastPage)
    }

    suspend fun switchToRecent(context: Context, entry: PdfDocEntry) {
        _activeDoc.value = entry
        renderPage(context, Uri.parse(entry.uriString), entry.lastPage)
    }

    suspend fun goToPage(context: Context, pageIndex: Int) {
        val current = _activeDoc.value ?: return
        renderPage(context, Uri.parse(current.uriString), pageIndex)
    }

    fun clearActive() {
        _activeDoc.value = null
        _pageBitmap.value = null
        _pageCount.value = 0
        _currentPage.value = 0
        _hasError.value = false
    }

    private suspend fun renderPage(context: Context, uri: Uri, requestedPage: Int) {
        _isLoading.value = true
        _hasError.value = false

        val renderResult = withContext(Dispatchers.IO) {
            runCatching {
                val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                    ?: error("Cannot open file descriptor")
                pfd.use { descriptor ->
                    PdfRenderer(descriptor).use { renderer ->
                        val total = renderer.pageCount
                        if (total <= 0) error("Empty PDF document")
                        val safeIdx = requestedPage.coerceIn(0, total - 1)
                        renderer.openPage(safeIdx).use { page ->
                            val targetW = 920
                            val aspect = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                            val targetH = (targetW * aspect).roundToInt().coerceIn(240, 1800)
                            val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                            Canvas(bitmap).drawColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            Triple(bitmap, safeIdx, total)
                        }
                    }
                }
            }
        }

        _isLoading.value = false
        renderResult.onSuccess { (bitmap, idx, total) ->
            _pageBitmap.value = bitmap
            _currentPage.value = idx
            _pageCount.value = total
            val currentUri = uri.toString()
            _activeDoc.value = _activeDoc.value?.copy(lastPage = idx)
            _recentDocs.value = _recentDocs.value.map {
                if (it.uriString == currentUri) it.copy(lastPage = idx) else it
            }
        }.onFailure {
            _hasError.value = true
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            val name = cursor.getString(idx)?.trim()
                            if (!name.isNullOrBlank()) return name
                        }
                    }
                }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "Document.pdf" } ?: "Document.pdf"
    }
}
