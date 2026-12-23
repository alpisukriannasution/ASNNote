package com.asnproject.asnnote.miscellaneous

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContract
import androidx.lifecycle.lifecycleScope
import com.asnproject.asnnote.R
import com.asnproject.asnnote.room.BaseNote
import com.asnproject.asnnote.util.AsnSnack
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Ekspor catatan: pengguna memilih format (TXT, JSON, HTML), lalu aplikasi membuka pemilih
 * lokasi penyimpanan perangkat (Storage Access Framework). Harus dibuat di `onCreate`.
 */
class ExportHelper(private val activity: ComponentActivity) {

    private class Format(val label: String, val extension: String, val mimeType: String)

    private class Request(val fileName: String, val mimeType: String)

    private class CreateDocument : ActivityResultContract<Request, Uri?>() {

        override fun createIntent(context: Context, input: Request): Intent {
            return Intent(Intent.ACTION_CREATE_DOCUMENT)
                .setType(input.mimeType)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_TITLE, input.fileName)
        }

        override fun parseResult(resultCode: Int, intent: Intent?): Uri? {
            return if (resultCode == Activity.RESULT_OK) intent?.data else null
        }
    }

    private val formats = listOf(
        Format(activity.getString(R.string.format_txt), NoteExporter.EXTENSION_TXT, "text/plain"),
        Format(activity.getString(R.string.format_json), NoteExporter.EXTENSION_JSON, "application/json"),
        Format(activity.getString(R.string.format_html), NoteExporter.EXTENSION_HTML, "text/html")
    )

    private val launcher = activity.registerForActivityResult(CreateDocument()) { uri -> save(uri) }

    fun export(baseNote: BaseNote) {
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.export)
            .setItems(formats.map { it.label }.toTypedArray()) { _, which ->
                openLocationPicker(baseNote, formats[which])
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openLocationPicker(baseNote: BaseNote, format: Format) {
        pendingNote = baseNote
        pendingExtension = format.extension
        try {
            val fileName = "${NoteExporter.getFileName(baseNote)}.${format.extension}"
            launcher.launch(Request(fileName, format.mimeType))
        } catch (exception: Exception) {
            pendingNote = null
            AsnSnack.show(activity, R.string.something_went_wrong)
        }
    }

    private fun save(uri: Uri?) {
        val baseNote = pendingNote
        val extension = pendingExtension
        pendingNote = null

        if (uri == null) {
            return
        }
        if (baseNote == null) {
            AsnSnack.show(activity, R.string.something_went_wrong)
            return
        }
        activity.lifecycleScope.launch {
            val saved = withContext(Dispatchers.IO) {
                try {
                    val content = NoteExporter.getContent(baseNote, extension)
                    val output = activity.contentResolver.openOutputStream(uri, "wt")
                    output?.use { stream -> stream.write(content.toByteArray(Charsets.UTF_8)) }
                    output != null
                } catch (exception: Exception) {
                    false
                }
            }
            AsnSnack.show(activity, if (saved) R.string.saved_to_device else R.string.something_went_wrong)
        }
    }

    private companion object {
        // Statis agar hasil pemilih lokasi tetap sampai ke activity baru bila layar diputar saat pemilih terbuka.
        var pendingNote: BaseNote? = null
        var pendingExtension = NoteExporter.EXTENSION_TXT
    }
}
