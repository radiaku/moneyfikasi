package dev.muffar.moneyfikasi.domain.backup

import android.net.Uri
import dev.muffar.moneyfikasi.domain.backup.BackupRestoreRepository

class RestoreData(
    private val backupRestoreRepository: BackupRestoreRepository,
) {

    operator fun invoke(uri: Uri) {
        backupRestoreRepository.restoreData(uri)
    }
}