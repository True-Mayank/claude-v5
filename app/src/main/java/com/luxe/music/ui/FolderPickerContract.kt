package com.luxe.music.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContract

class FolderPickerContract : ActivityResultContract<FolderPickerContract.FolderPickerInput, FolderPickerContract.FolderPickerResult>() {

    override fun createIntent(context: android.content.Context, input: FolderPickerContract.FolderPickerInput): Intent {
        return Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
            )
            input.initialUri?.let { putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI, it) }
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): FolderPickerContract.FolderPickerResult {
        return if (resultCode == android.app.Activity.RESULT_OK && intent?.data != null) {
            FolderPickerContract.FolderPickerResult.Success(intent.data!!)
        } else {
            FolderPickerContract.FolderPickerResult.Cancelled
        }
    }

    data class FolderPickerInput(
        val initialUri: Uri? = null
    )

    sealed interface FolderPickerResult {
        data class Success(val uri: Uri) : FolderPickerResult
        object Cancelled : FolderPickerResult
    }
}
