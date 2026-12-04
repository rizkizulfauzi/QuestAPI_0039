package com.example.pertemuan11.view

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.pertemuan11.R

/**
 * Dialog sederhana untuk menampilkan pesan kegagalan operasi ke server
 * (simpan, update, maupun hapus data siswa).
 */
@Composable
/** Dialog pesan error operasi API. */
fun DialogPesanError(
    pesan: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(pesan) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.ok))
            }
        }
    )
}
