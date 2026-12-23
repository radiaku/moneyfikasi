package dev.muffar.moneyfikasi.domain.backup

import android.net.Uri

class RestoreData(
    private val backupRestoreRepository: BackupRestoreRepository,
) {

    operator fun invoke(uri: Uri) {
        backupRestoreRepository.restoreData(uri)
    }
}