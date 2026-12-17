package co.com.japl.ui.testutil

import co.com.japl.finances.iports.inbounds.common.IGoogleDriveService
import co.com.japl.finances.iports.pojo.BackupStorageInfo
import co.com.japl.finances.iports.dtos.SyncStatus
import co.com.japl.finances.iports.dtos.SyncIcon
import co.com.japl.finances.iports.dtos.SyncState
import com.google.android.gms.auth.api.signin.GoogleSignInAccount

class FakeGoogleDriveService : IGoogleDriveService {

    var statsResult: List<Pair<String, Long>> = emptyList()
    var restoreResult: String? = null
    var backupResult: String? = null
    var infoBackupResult: String = ""
    var storageInfoResult: BackupStorageInfo? = null
    var backupModifiedTimeResult: Long? = null
    var syncStatusResult: SyncStatus = SyncStatus(
        icon = SyncIcon.SYNC,
        state = SyncState.UNKNOWN
    )

    override suspend fun stats(): List<Pair<String, Long>> = statsResult

    override suspend fun restore(account: GoogleSignInAccount?): String? = restoreResult

    override suspend fun backup(account: GoogleSignInAccount?): String? = backupResult

    override suspend fun infoBackup(account: GoogleSignInAccount?): String = infoBackupResult

    override suspend fun getStorageInfo(account: GoogleSignInAccount?): BackupStorageInfo? = storageInfoResult

    override suspend fun getBackupModifiedTime(account: GoogleSignInAccount?): Long? = backupModifiedTimeResult

    override suspend fun getSyncStatus(
        account: GoogleSignInAccount?,
        autoSyncEnabled: Boolean,
        isMaster: Boolean
    ): SyncStatus = syncStatusResult
}
