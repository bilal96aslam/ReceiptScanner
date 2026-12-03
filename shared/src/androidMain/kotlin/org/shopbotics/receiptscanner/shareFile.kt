package org.shopbotics.receiptscanner

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

actual fun shareFile(bytes: ByteArray, filename: String, context: Any?) {
    val ctx = context as? Context ?: return
    val file = File(ctx.cacheDir, filename)
    file.writeBytes(bytes)
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    ctx.startActivity(Intent.createChooser(intent, "Export Receipts"))
}