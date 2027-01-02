package com.nerpy.dsa.firebase

import java.time.LocalDate

enum class SyncDecision {
    RESTORE_CLOUD,
    ASK_USER_CONFLICT,
    UPLOAD_LOCAL
}

data class RegistrationFormErrors(
    val name: String? = null,
    val dob: String? = null,
    val college: String? = null,
    val branch: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null
) {
    val isValid: Boolean
        get() = listOf(name, dob, college, branch, email, password, confirmPassword).all { it == null }
}

/**
 * Pure JVM-testable validation and sync-decision helpers for Firebase Auth & Firestore.
 */
object AuthValidation {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

    fun validateName(name: String): String? {
        val cleaned = name.trim()
        return when {
            cleaned.length < 2 -> "Enter your full name (at least 2 characters)."
            cleaned.length > 60 -> "Name must be 60 characters or fewer."
            else -> null
        }
    }

    fun validateDob(dobIso: String, today: LocalDate = LocalDate.now()): String? {
        val cleaned = dobIso.trim()
        if (cleaned.isEmpty()) return "Date of birth is required (YYYY-MM-DD)."
        val parsed = runCatching { LocalDate.parse(cleaned) }.getOrNull()
            ?: return "Use YYYY-MM-DD format (e.g. 2004-05-18)."
        return when {
            parsed.isAfter(today) -> "Date of birth cannot be in the future."
            parsed.isBefore(today.minusYears(110)) -> "Enter a valid date of birth."
            else -> null
        }
    }

    fun validateCollege(college: String): String? =
        if (college.trim().length < 2) "College name is required." else null

    fun validateBranch(branch: String): String? =
        if (branch.trim().length < 2) "Branch is required." else null

    fun validateEmail(email: String): String? {
        val cleaned = email.trim()
        return when {
            cleaned.isEmpty() -> "Email is required."
            !EMAIL_REGEX.matches(cleaned) -> "Enter a valid email address."
            else -> null
        }
    }

    fun validatePassword(password: String): String? = when {
        password.isEmpty() -> "Password is required."
        password.length < 6 -> "Password must be at least 6 characters."
        else -> null
    }

    fun validateConfirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Please confirm your password."
        password != confirm -> "Passwords do not match."
        else -> null
    }

    fun validateRegistration(
        name: String,
        dob: String,
        college: String,
        branch: String,
        email: String,
        password: String,
        confirmPassword: String,
        today: LocalDate = LocalDate.now()
    ): RegistrationFormErrors = RegistrationFormErrors(
        name = validateName(name),
        dob = validateDob(dob, today),
        college = validateCollege(college),
        branch = validateBranch(branch),
        email = validateEmail(email),
        password = validatePassword(password),
        confirmPassword = validateConfirmPassword(password, confirmPassword)
    )

    fun validateProfileCompletion(
        name: String,
        dob: String,
        college: String,
        branch: String,
        today: LocalDate = LocalDate.now()
    ): RegistrationFormErrors = RegistrationFormErrors(
        name = validateName(name),
        dob = validateDob(dob, today),
        college = validateCollege(college),
        branch = validateBranch(branch)
    )

    fun decideSyncAction(localHasData: Boolean, remoteHasData: Boolean): SyncDecision = when {
        remoteHasData && !localHasData -> SyncDecision.RESTORE_CLOUD
        remoteHasData && localHasData -> SyncDecision.ASK_USER_CONFLICT
        else -> SyncDecision.UPLOAD_LOCAL
    }
}
