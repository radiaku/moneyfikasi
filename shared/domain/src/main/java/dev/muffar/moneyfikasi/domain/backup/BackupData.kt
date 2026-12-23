package dev.muffar.moneyfikasi.domain.backup

import android.net.Uri
import dev.muffar.moneyfikasi.domain.backup.BackupRestoreRepository

class BackupData(
    private val backupRestoreRepository: BackupRestoreRepository
) {

    operator fun invoke(uri: Uri):Int {
        return backupRestoreRepository.backupData(uri)
    }
}