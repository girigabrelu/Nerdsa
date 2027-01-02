package com.nerpy.dsa

import com.nerpy.dsa.firebase.AuthValidation
import com.nerpy.dsa.firebase.BACKUP_SCHEMA_VERSION
import com.nerpy.dsa.firebase.BackupCodeDraft
import com.nerpy.dsa.firebase.BackupDailyActivity
import com.nerpy.dsa.firebase.BackupJsonCodec
import com.nerpy.dsa.firebase.BackupProblemProgress
import com.nerpy.dsa.firebase.BackupSettings
import com.nerpy.dsa.firebase.NerdsaBackup
import com.nerpy.dsa.firebase.SyncDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `name validation rejects short names and accepts normal names`() {
        assertNotNull(AuthValidation.validateName(""))
        assertNotNull(AuthValidation.validateName("A"))
        assertNull(AuthValidation.validateName("Giri"))
    }

    @Test
    fun `dob validation requires valid ISO date`() {
        assertNotNull(AuthValidation.validateDob(""))
        assertNotNull(AuthValidation.validateDob("2020-99-99"))
        assertNull(AuthValidation.validateDob("2004-05-12"))
    }

    @Test
    fun `email and password validation catch invalid inputs`() {
        assertNotNull(AuthValidation.validateEmail("not-an-email"))
        assertNull(AuthValidation.validateEmail("student@college.edu"))
        assertNotNull(AuthValidation.validatePassword("123"))
        assertNull(AuthValidation.validatePassword("strongpass"))
        assertNotNull(AuthValidation.validateConfirmPassword("strongpass", "different"))
        assertNull(AuthValidation.validateConfirmPassword("strongpass", "strongpass"))
    }

    @Test
    fun `registration validation reports all missing required fields`() {
        val errors = AuthValidation.validateRegistration(
            name = "",
            dob = "",
            college = "",
            branch = "",
            email = "bad",
            password = "12",
            confirmPassword = "34"
        )
        assertTrue(!errors.isValid)
        assertNotNull(errors.name)
        assertNotNull(errors.dob)
        assertNotNull(errors.college)
        assertNotNull(errors.branch)
        assertNotNull(errors.email)
        assertNotNull(errors.password)
        assertNotNull(errors.confirmPassword)
    }

    @Test
    fun `decideSyncAction never silently overwrites when both sides have data`() {
        assertEquals(SyncDecision.ASK_USER_CONFLICT, AuthValidation.decideSyncAction(localHasData = true, remoteHasData = true))
        assertEquals(SyncDecision.RESTORE_CLOUD, AuthValidation.decideSyncAction(localHasData = false, remoteHasData = true))
        assertEquals(SyncDecision.UPLOAD_LOCAL, AuthValidation.decideSyncAction(localHasData = true, remoteHasData = false))
        assertEquals(SyncDecision.UPLOAD_LOCAL, AuthValidation.decideSyncAction(localHasData = false, remoteHasData = false))
    }

    @Test
    fun `backup json codec round trips data and rejects future schema version`() {
        val original = NerdsaBackup(
            version = BACKUP_SCHEMA_VERSION,
            updatedAtMs = 1700000000000L,
            settings = BackupSettings(
                userName = "Giri",
                onboardingCompleted = true,
                userDob = "2004-05-12",
                userCollege = "ABC Engineering College",
                userBranch = "CSE",
                profileCompleted = true
            ),
            codeDrafts = listOf(BackupCodeDraft("two-sum", "def twoSum(): pass", 123L)),
            problemProgress = listOf(BackupProblemProgress("two-sum", "two-pointers", true, 123L, 2, 124L)),
            streakDays = listOf("2027-01-01", "2027-01-02"),
            dailyActivity = listOf(BackupDailyActivity("2027-01-02", "two-sum"))
        )
        val encoded = BackupJsonCodec.encode(original)
        val decoded = BackupJsonCodec.decode(encoded).getOrThrow()
        assertEquals(original.settings.userName, decoded.settings.userName)
        assertEquals(original.settings.userCollege, decoded.settings.userCollege)
        assertEquals(original.codeDrafts.size, decoded.codeDrafts.size)
        assertEquals(original.problemProgress.first().solved, decoded.problemProgress.first().solved)
        assertEquals(original.streakDays, decoded.streakDays)

        val futureJson = BackupJsonCodec.encode(original.copy(version = 999))
        val failed = BackupJsonCodec.decode(futureJson).isFailure
        assertTrue(failed)
    }
}
