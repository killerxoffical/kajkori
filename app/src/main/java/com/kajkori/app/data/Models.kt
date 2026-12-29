package com.kajkori.app.data

import java.text.NumberFormat
import java.util.Locale

enum class JobCategory(val label: String) {
    ALL("All"),
    DATA_ENTRY("Data Entry"),
    SURVEY("Survey"),
    APP_TESTING("App Testing"),
    TRANSLATION("Translation"),
    CONTENT_TAG("Tagging"),
    RESEARCH("Research")
}

enum class ProofType(val label: String, val hint: String) {
    SCREENSHOT("Screenshot", "Upload a clear screenshot proving task completion."),
    LINK("Link / URL", "Paste the confirmation link or reference URL."),
    TEXT("Text Note", "Enter the required answer or confirmation code.")
}

enum class JobStatus(val label: String) {
    OPEN("Open"),
    PAUSED("Paused"),
    COMPLETED("Completed")
}

enum class SubmissionStatus(val label: String) {
    TAKEN("In Progress"),
    SUBMITTED("Pending Review"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

enum class TxType(val label: String, val isCredit: Boolean) {
    JOB_EARNING("Job Earning", true),
    JOB_ESCROW("Job Escrow Lock", false),
    ESCROW_REFUND("Escrow Refund", true),
    DEPOSIT("Deposit", true),
    WITHDRAW("Withdraw", false)
}

enum class PaymentMethod(val label: String) {
    BKASH("bKash"),
    NAGAD("Nagad"),
    ROCKET("Rocket")
}

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val availableBalance: Double = 0.0,
    val escrowBalance: Double = 0.0,
    val pendingBalance: Double = 0.0,
    val jobsCompleted: Int = 0,
    val jobsPosted: Int = 0,
    val jobsRejected: Int = 0,
    val boundDeviceId: String = "",
    val verified: Boolean = false,
    val withdrawEnabled: Boolean = true,
    val isBanned: Boolean = false,
    val banReason: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val approvalRate: Int
        get() {
            val total = jobsCompleted + jobsRejected
            return if (total == 0) 100 else ((jobsCompleted * 100) / total)
        }
}

data class JobItem(
    val jobId: String = "",
    val posterId: String = "",
    val posterName: String = "",
    val posterVerified: Boolean = false,
    val title: String = "",
    val category: String = JobCategory.DATA_ENTRY.name,
    val instructions: String = "",
    val proofRequirement: String = "",
    val proofType: String = ProofType.SCREENSHOT.name,
    val rewardAmount: Double = 0.0,
    val maxSlots: Int = 10,
    val takenCount: Int = 0,
    val completedCount: Int = 0,
    val estimatedMinutes: Int = 5,
    val status: String = JobStatus.OPEN.name,
    val createdAt: Long = System.currentTimeMillis()
) {
    val remainingSlots: Int
        get() = (maxSlots - takenCount).coerceAtLeast(0)

    val progressFraction: Float
        get() = if (maxSlots <= 0) 0f else (takenCount.toFloat() / maxSlots.toFloat()).coerceIn(0f, 1f)

    val jobCategory: JobCategory
        get() = runCatching { JobCategory.valueOf(category) }.getOrDefault(JobCategory.DATA_ENTRY)

    val requiredProofType: ProofType
        get() = runCatching { ProofType.valueOf(proofType) }.getOrDefault(ProofType.SCREENSHOT)
}

data class Submission(
    val submissionId: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val rewardAmount: Double = 0.0,
    val posterId: String = "",
    val posterName: String = "",
    val workerId: String = "",
    val workerName: String = "",
    val workerEmail: String = "",
    val proofType: String = ProofType.SCREENSHOT.name,
    val proofText: String = "",
    val proofLink: String = "",
    val proofImageUrl: String = "",
    val status: String = SubmissionStatus.TAKEN.name,
    val rejectionReason: String = "",
    val takenAt: Long = System.currentTimeMillis(),
    val deadlineAt: Long = System.currentTimeMillis() + 30 * 60 * 1000L,
    val submittedAt: Long? = null,
    val reviewedAt: Long? = null
) {
    val submissionStatus: SubmissionStatus
        get() = runCatching { SubmissionStatus.valueOf(status) }.getOrDefault(SubmissionStatus.TAKEN)

    val requiredProofType: ProofType
        get() = runCatching { ProofType.valueOf(proofType) }.getOrDefault(ProofType.SCREENSHOT)
}

data class WalletTransaction(
    val txId: String = "",
    val userId: String = "",
    val title: String = "",
    val note: String = "",
    val type: String = TxType.JOB_EARNING.name,
    val amount: Double = 0.0,
    val status: String = "Completed",
    val createdAt: Long = System.currentTimeMillis()
) {
    val txType: TxType
        get() = runCatching { TxType.valueOf(type) }.getOrDefault(TxType.JOB_EARNING)
}

data class JobDraft(
    val title: String,
    val category: JobCategory,
    val proofType: ProofType,
    val instructions: String,
    val proofRequirement: String,
    val rewardAmount: Double,
    val maxSlots: Int,
    val estimatedMinutes: Int
) {
    val totalEscrowBudget: Double
        get() = rewardAmount * maxSlots
}

data class GoogleAccountCandidate(
    val uid: String,
    val name: String,
    val email: String,
    val photoUrl: String = ""
)

sealed interface DeviceBindResult {
    data class Success(val user: UserProfile, val isReturning: Boolean) : DeviceBindResult
    data class DeviceMismatch(val boundMaskedEmail: String, val attemptedEmail: String) : DeviceBindResult
    data class Error(val message: String) : DeviceBindResult
}

data class JobsPage(
    val items: List<JobItem>,
    val hasMore: Boolean,
    val cursor: Any? = null
)

fun Double.formatTaka(): String {
    val rounded = if (this % 1.0 == 0.0) {
        NumberFormat.getIntegerInstance(Locale.US).format(this.toLong())
    } else {
        String.format(Locale.US, "%.2f", this)
    }
    return "৳$rounded"
}

fun maskEmail(email: String): String {
    val parts = email.split("@")
    if (parts.size != 2) return email
    val name = parts[0]
    val domain = parts[1]
    val visible = name.take(2)
    return "$visible***@$domain"
}
