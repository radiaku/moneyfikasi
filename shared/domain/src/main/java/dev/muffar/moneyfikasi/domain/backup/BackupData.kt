package dev.muffar.moneyfikasi.domain.backup

import android.net.Uri

class BackupData(
    private val backupRestoreRepository: BackupRestoreRepository
) {

    operator fun invoke(uri: Uri):Int {
        return backupRestoreRepository.backupData(uri)
    }
}