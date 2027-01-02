package com.nerpy.dsa

import com.nerpy.dsa.backup.BACKUP_SCHEMA_VERSION
import com.nerpy.dsa.backup.BackupCodeDraft
import com.nerpy.dsa.backup.BackupProblemProgress
import com.nerpy.dsa.backup.BackupSettings
import com.nerpy.dsa.backup.CloudBackupCodec
import com.nerpy.dsa.backup.NerdsaBackup
import com.nerpy.dsa.backup.SyncDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudBackupModelsTest {

    @Test
    fun syncDecisionFollowsAllThreeRules() {
        assertEquals(SyncDecision.RESTORE_CLOUD, CloudBackupCodec.decideSyncAction(localHasData = false, remoteBackupExists = true))
        assertEquals(SyncDecision.ASK_USER_CONFLICT, CloudBackupCodec.decideSyncAction(localHasData = true, remoteBackupExists = true))
        assertEquals(SyncDecision.UPLOAD_LOCAL, CloudBackupCodec.decideSyncAction(localHasData = true, remoteBackupExists = false))
        assertEquals(SyncDecision.UPLOAD_LOCAL, CloudBackupCodec.decideSyncAction(localHasData = false, remoteBackupExists = false))
    }

    @Test
    fun encodesAndDecodesVersionedBackupRoundTrip() {
        val original = NerdsaBackup(
            version = BACKUP_SCHEMA_VERSION,
            updatedAtMs = 1798900000000L,
            settings = BackupSettings(
                userName = "Giri",
                onboardingCompleted = true,
                userBio = "Practicing DSA",
                avatarId = "fox",
                reminderEnabled = true,
                reminderHour = 19,
                reminderMinute = 0
            ),
            codeDrafts = listOf(BackupCodeDraft("two_sum", "def twoSum(): pass", 10L)),
            problemProgress = listOf(BackupProblemProgress("two_sum", "two_pointers", true, 20L, 1, 20L)),
            streakDays = listOf("2027-01-01", "2027-01-02")
        )
        assertTrue(original.hasMeaningfulData())
        val raw = CloudBackupCodec.encode(original)
        val decoded = CloudBackupCodec.decode(raw).getOrThrow()
        assertEquals(original, decoded)
    }

    @Test
    fun rejectsUnsupportedFutureSchemaAndDetectsEmptyBackup() {
        val empty = NerdsaBackup()
        assertFalse(empty.hasMeaningfulData())

        val future = """{"version": 99}"""
        assertTrue(CloudBackupCodec.decode(future).isFailure)
    }
}
