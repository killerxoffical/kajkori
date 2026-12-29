package com.kajkori.app.data

import kotlinx.coroutines.delay
import java.util.UUID

/**
 * Full-featured in-memory repository used before `google-services.json` is added.
 * Supports realistic Bangladeshi micro-jobs, Google account picker testing,
 * single-device binding & auto-login verification, atomic slot counting, proof review,
 * approve/reject with reason, escrow locks, and wallet ledger.
 */
class MockKajKoriRepository : KajKoriRepository {

    override val isUsingFirebase: Boolean = false

    private val deviceBindings = mutableMapOf<String, Pair<String, String>>() // deviceId -> (uid, email)
    private val users = mutableMapOf<String, UserProfile>()
    private val jobs = mutableListOf<JobItem>()
    private val submissions = mutableListOf<Submission>()
    private val transactions = mutableListOf<WalletTransaction>()

    val sampleGoogleAccounts = listOf(
        GoogleAccountCandidate(
            uid = "user_rafiq",
            name = "Rafiqul Islam",
            email = "rafiqul.dev@gmail.com"
        ),
        GoogleAccountCandidate(
            uid = "user_nusrat",
            name = "Nusrat Jahan",
            email = "nusrat.jahan@gmail.com"
        ),
        GoogleAccountCandidate(
            uid = "user_tanvir",
            name = "Tanvir Ahmed",
            email = "tanvir.work@gmail.com"
        )
    )

    init {
        val now = System.currentTimeMillis()
        val demoUser = UserProfile(
            uid = "user_rafiq",
            name = "Rafiqul Islam",
            email = "rafiqul.dev@gmail.com",
            availableBalance = 640.0,
            escrowBalance = 240.0,
            pendingBalance = 35.0,
            jobsCompleted = 18,
            jobsPosted = 2,
            jobsRejected = 1,
            verified = true,
            createdAt = now - 86_400_000L * 20
        )
        users[demoUser.uid] = demoUser

        jobs.addAll(
            listOf(
                JobItem(
                    jobId = "job_101",
                    posterId = "poster_edtech",
                    posterName = "Shikho Research",
                    posterVerified = true,
                    title = "Complete 2-minute student study survey",
                    category = JobCategory.SURVEY.name,
                    instructions = "1. Open the survey form link.\n2. Answer 8 short multiple-choice questions honestly.\n3. Take a clear screenshot of the final confirmation screen.\n4. Upload the screenshot as proof.",
                    proofRequirement = "Confirmation screenshot showing submission code.",
                    proofType = ProofType.SCREENSHOT.name,
                    rewardAmount = 25.0,
                    maxSlots = 100,
                    takenCount = 64,
                    completedCount = 58,
                    estimatedMinutes = 3,
                    createdAt = now - 3_600_000L * 1
                ),
                JobItem(
                    jobId = "job_102",
                    posterId = "poster_app",
                    posterName = "Dhaka Labs",
                    posterVerified = true,
                    title = "Test Android calculator UI & report 1 feedback",
                    category = JobCategory.APP_TESTING.name,
                    instructions = "1. Visit the test preview page.\n2. Try currency & percentage calculations.\n3. Write 2 honest sentences about UI readability or any issue you noticed.",
                    proofRequirement = "Short written feedback (minimum 15 words).",
                    proofType = ProofType.TEXT.name,
                    rewardAmount = 40.0,
                    maxSlots = 40,
                    takenCount = 27,
                    completedCount = 22,
                    estimatedMinutes = 5,
                    createdAt = now - 3_600_000L * 2
                ),
                JobItem(
                    jobId = "job_103",
                    posterId = "poster_data",
                    posterName = "BanglaAI Data",
                    posterVerified = true,
                    title = "Verify 10 Bangla product names for spelling",
                    category = JobCategory.DATA_ENTRY.name,
                    instructions = "1. Open the sample spreadsheet link.\n2. Check rows 1–10 for Bangla spelling accuracy.\n3. Copy the row numbers that have spelling mistakes.",
                    proofRequirement = "Paste the list of corrected row numbers.",
                    proofType = ProofType.TEXT.name,
                    rewardAmount = 30.0,
                    maxSlots = 60,
                    takenCount = 19,
                    completedCount = 15,
                    estimatedMinutes = 6,
                    createdAt = now - 3_600_000L * 4
                ),
                JobItem(
                    jobId = "job_104",
                    posterId = "poster_trans",
                    posterName = "Kotha Media",
                    posterVerified = false,
                    title = "Translate 5 short English tips into natural Bangla",
                    category = JobCategory.TRANSLATION.name,
                    instructions = "1. Translate the 5 productivity tips accurately into clean, everyday Bangla.\n2. Avoid robotic literal translation.\n3. Submit the translated lines in the proof box.",
                    proofRequirement = "Paste all 5 translated Bangla lines.",
                    proofType = ProofType.TEXT.name,
                    rewardAmount = 55.0,
                    maxSlots = 25,
                    takenCount = 12,
                    completedCount = 9,
                    estimatedMinutes = 8,
                    createdAt = now - 3_600_000L * 5
                ),
                JobItem(
                    jobId = "job_105",
                    posterId = "poster_tag",
                    posterName = "ShopGrid BD",
                    posterVerified = true,
                    title = "Categorize 15 grocery items into right aisles",
                    category = JobCategory.CONTENT_TAG.name,
                    instructions = "1. Open the product list URL.\n2. Match each item to Pantry, Dairy, Snacks, or Produce.\n3. Share your completed sheet link with view access.",
                    proofRequirement = "Public view link to the tagged list.",
                    proofType = ProofType.LINK.name,
                    rewardAmount = 35.0,
                    maxSlots = 50,
                    takenCount = 41,
                    completedCount = 38,
                    estimatedMinutes = 7,
                    createdAt = now - 3_600_000L * 7
                ),
                JobItem(
                    jobId = "job_106",
                    posterId = "poster_res",
                    posterName = "EduPulse",
                    posterVerified = true,
                    title = "Collect official helpline URLs for 3 BD banks",
                    category = JobCategory.RESEARCH.name,
                    instructions = "1. Search the official websites of 3 Bangladeshi banks.\n2. Verify the HTTPS URL of their customer support page.\n3. Submit the 3 verified links.",
                    proofRequirement = "Submit the 3 official HTTPS support links.",
                    proofType = ProofType.LINK.name,
                    rewardAmount = 20.0,
                    maxSlots = 80,
                    takenCount = 33,
                    completedCount = 29,
                    estimatedMinutes = 4,
                    createdAt = now - 3_600_000L * 10
                ),
                // Jobs posted by Rafiqul Islam so the Review Proofs flow works immediately!
                JobItem(
                    jobId = "job_201",
                    posterId = "user_rafiq",
                    posterName = "Rafiqul Islam",
                    posterVerified = true,
                    title = "Proofread 1 short Bangla blog intro paragraph",
                    category = JobCategory.TRANSLATION.name,
                    instructions = "1. Read the intro paragraph.\n2. Fix any grammar or punctuation issues.\n3. Submit the clean version as proof.",
                    proofRequirement = "Paste the proofread paragraph.",
                    proofType = ProofType.TEXT.name,
                    rewardAmount = 20.0,
                    maxSlots = 12,
                    takenCount = 4,
                    completedCount = 2,
                    estimatedMinutes = 4,
                    createdAt = now - 3_600_000L * 12
                )
            )
        )

        submissions.addAll(
            listOf(
                // Rafiq's own taken/pending/rejected submissions
                Submission(
                    submissionId = "sub_rafiq_1",
                    jobId = "job_105",
                    jobTitle = "Categorize 15 grocery items into right aisles",
                    rewardAmount = 35.0,
                    posterId = "poster_tag",
                    posterName = "ShopGrid BD",
                    workerId = "user_rafiq",
                    workerName = "Rafiqul Islam",
                    workerEmail = "rafiqul.dev@gmail.com",
                    proofType = ProofType.LINK.name,
                    proofLink = "https://docs.google.com/spreadsheets/d/demo-sheet",
                    status = SubmissionStatus.SUBMITTED.name,
                    takenAt = now - 3_600_000L * 3,
                    submittedAt = now - 3_600_000L * 2
                ),
                Submission(
                    submissionId = "sub_rafiq_2",
                    jobId = "job_101",
                    jobTitle = "Complete 2-minute student study survey",
                    rewardAmount = 25.0,
                    posterId = "poster_edtech",
                    posterName = "Shikho Research",
                    workerId = "user_rafiq",
                    workerName = "Rafiqul Islam",
                    workerEmail = "rafiqul.dev@gmail.com",
                    proofType = ProofType.SCREENSHOT.name,
                    proofText = "Screenshot uploaded",
                    status = SubmissionStatus.REJECTED.name,
                    rejectionReason = "The confirmation code at the bottom of the screenshot was cropped. Please resubmit a full screenshot.",
                    takenAt = now - 86_400_000L,
                    submittedAt = now - 84_000_000L,
                    reviewedAt = now - 72_000_000L
                ),
                // Incoming proofs on Rafiq's posted job so he can test Approve / Reject right away!
                Submission(
                    submissionId = "sub_in_1",
                    jobId = "job_201",
                    jobTitle = "Proofread 1 short Bangla blog intro paragraph",
                    rewardAmount = 20.0,
                    posterId = "user_rafiq",
                    posterName = "Rafiqul Islam",
                    workerId = "user_nusrat",
                    workerName = "Nusrat Jahan",
                    workerEmail = "nusrat.jahan@gmail.com",
                    proofType = ProofType.TEXT.name,
                    proofText = "Fixed 2 spelling errors in line 1 and added proper punctuation (dari) at the end of sentence 3.",
                    status = SubmissionStatus.SUBMITTED.name,
                    takenAt = now - 1_800_000L,
                    submittedAt = now - 900_000L
                ),
                Submission(
                    submissionId = "sub_in_2",
                    jobId = "job_201",
                    jobTitle = "Proofread 1 short Bangla blog intro paragraph",
                    rewardAmount = 20.0,
                    posterId = "user_rafiq",
                    posterName = "Rafiqul Islam",
                    workerId = "user_tanvir",
                    workerName = "Tanvir Ahmed",
                    workerEmail = "tanvir.work@gmail.com",
                    proofType = ProofType.TEXT.name,
                    proofText = "Corrected Bangla conjunct spelling and shortened the opening sentence for better mobile reading.",
                    status = SubmissionStatus.SUBMITTED.name,
                    takenAt = now - 2_400_000L,
                    submittedAt = now - 1_200_000L
                )
            )
        )

        transactions.addAll(
            listOf(
                WalletTransaction(
                    txId = "tx_1",
                    userId = "user_rafiq",
                    title = "Proof Approved",
                    note = "Verify 10 Bangla product names",
                    type = TxType.JOB_EARNING.name,
                    amount = 30.0,
                    status = "Completed",
                    createdAt = now - 3_600_000L * 6
                ),
                WalletTransaction(
                    txId = "tx_2",
                    userId = "user_rafiq",
                    title = "Escrow Locked",
                    note = "Proofread 1 short Bangla blog (12 slots)",
                    type = TxType.JOB_ESCROW.name,
                    amount = 240.0,
                    status = "Locked",
                    createdAt = now - 3_600_000L * 12
                ),
                WalletTransaction(
                    txId = "tx_3",
                    userId = "user_rafiq",
                    title = "Deposit via bKash",
                    note = "TrxID: BK92J4K10A • 017XXXXXXXX",
                    type = TxType.DEPOSIT.name,
                    amount = 500.0,
                    status = "Completed",
                    createdAt = now - 86_400_000L * 2
                ),
                WalletTransaction(
                    txId = "tx_4",
                    userId = "user_rafiq",
                    title = "Proof Approved",
                    note = "Test Android calculator UI",
                    type = TxType.JOB_EARNING.name,
                    amount = 40.0,
                    status = "Completed",
                    createdAt = now - 86_400_000L * 3
                )
            )
        )
    }

    override suspend fun getDeviceBoundAccount(deviceId: String): String? {
        return deviceBindings[deviceId]?.second
    }

    override suspend fun signInWithGoogleAndBindDevice(
        candidate: GoogleAccountCandidate,
        deviceId: String
    ): DeviceBindResult {
        delay(450)
        val existingBinding = deviceBindings[deviceId]
        if (existingBinding != null && existingBinding.first != candidate.uid) {
            return DeviceBindResult.DeviceMismatch(
                boundMaskedEmail = maskEmail(existingBinding.second),
                attemptedEmail = candidate.email
            )
        }

        val isReturning = users.containsKey(candidate.uid)
        if (existingBinding == null) {
            deviceBindings[deviceId] = candidate.uid to candidate.email
        }

        val user = users.getOrPut(candidate.uid) {
            UserProfile(
                uid = candidate.uid,
                name = candidate.name,
                email = candidate.email,
                photoUrl = candidate.photoUrl,
                availableBalance = 200.0,
                verified = true,
                boundDeviceId = deviceId
            )
        }.copy(boundDeviceId = deviceId)

        users[candidate.uid] = user
        return DeviceBindResult.Success(user = user, isReturning = isReturning)
    }

    override suspend fun getUserProfile(uid: String): UserProfile? = users[uid]

    override suspend fun signOut() {
        // Keep deviceBindings intact so single-device rule remains enforced after logout/clear data.
    }

    override suspend fun fetchOpenJobs(
        category: JobCategory,
        searchQuery: String,
        pageSize: Int,
        cursor: Any?
    ): Result<JobsPage> {
        delay(220)
        val startIndex = (cursor as? Int) ?: 0
        val q = searchQuery.trim().lowercase()

        val filtered = jobs
            .filter { it.status == JobStatus.OPEN.name }
            .filter { category == JobCategory.ALL || it.category == category.name }
            .filter {
                q.isEmpty() ||
                    it.title.lowercase().contains(q) ||
                    it.instructions.lowercase().contains(q) ||
                    it.posterName.lowercase().contains(q)
            }
            .sortedByDescending { it.createdAt }

        val slice = filtered.drop(startIndex).take(pageSize)
        val nextCursor = startIndex + slice.size
        return Result.success(
            JobsPage(
                items = slice,
                hasMore = nextCursor < filtered.size,
                cursor = nextCursor
            )
        )
    }

    override suspend fun getJobById(jobId: String): Result<JobItem> {
        val job = jobs.find { it.jobId == jobId }
            ?: return Result.failure(IllegalStateException("Job not found."))
        return Result.success(job)
    }

    override suspend fun getMyTakenSubmissions(uid: String, pageSize: Int): Result<List<Submission>> {
        return Result.success(
            submissions
                .filter { it.workerId == uid }
                .sortedByDescending { it.takenAt }
                .take(pageSize)
        )
    }

    override suspend fun getMyPostedJobs(uid: String, pageSize: Int): Result<List<JobItem>> {
        return Result.success(
            jobs
                .filter { it.posterId == uid }
                .sortedByDescending { it.createdAt }
                .take(pageSize)
        )
    }

    override suspend fun getPendingProofCounts(posterId: String): Result<Map<String, Int>> {
        val map = submissions
            .filter { it.posterId == posterId && it.submissionStatus == SubmissionStatus.SUBMITTED }
            .groupingBy { it.jobId }
            .eachCount()
        return Result.success(map)
    }

    override suspend fun getSubmissionsForJob(jobId: String): Result<List<Submission>> {
        return Result.success(
            submissions
                .filter { it.jobId == jobId }
                .sortedByDescending { it.takenAt }
        )
    }

    override suspend fun getTransactions(uid: String, pageSize: Int): Result<List<WalletTransaction>> {
        return Result.success(
            transactions
                .filter { it.userId == uid }
                .sortedByDescending { it.createdAt }
                .take(pageSize)
        )
    }

    override suspend fun takeJob(jobId: String, user: UserProfile): Result<Submission> {
        delay(250)
        val idx = jobs.indexOfFirst { it.jobId == jobId }
        if (idx == -1) return Result.failure(IllegalStateException("Job not found."))
        val job = jobs[idx]

        if (job.posterId == user.uid) {
            return Result.failure(IllegalStateException("You cannot take your own posted job."))
        }
        val existing = submissions.find { it.jobId == jobId && it.workerId == user.uid }
        if (existing != null) {
            return Result.success(existing)
        }
        if (job.takenCount >= job.maxSlots) {
            return Result.failure(IllegalStateException("All slots for this job are already taken."))
        }

        jobs[idx] = job.copy(takenCount = job.takenCount + 1)
        val now = System.currentTimeMillis()
        val sub = Submission(
            submissionId = "sub_${UUID.randomUUID().toString().take(8)}",
            jobId = job.jobId,
            jobTitle = job.title,
            rewardAmount = job.rewardAmount,
            posterId = job.posterId,
            posterName = job.posterName,
            workerId = user.uid,
            workerName = user.name,
            workerEmail = user.email,
            proofType = job.proofType,
            status = SubmissionStatus.TAKEN.name,
            takenAt = now,
            deadlineAt = now + 30 * 60 * 1000L
        )
        submissions.add(0, sub)
        return Result.success(sub)
    }

    override suspend fun submitProof(
        submissionId: String,
        proofText: String,
        proofLink: String,
        proofImageUrl: String
    ): Result<Submission> {
        delay(300)
        val idx = submissions.indexOfFirst { it.submissionId == submissionId }
        if (idx == -1) return Result.failure(IllegalStateException("Submission not found."))

        val old = submissions[idx]
        val updated = old.copy(
            proofText = proofText.trim(),
            proofLink = proofLink.trim(),
            proofImageUrl = proofImageUrl.trim(),
            status = SubmissionStatus.SUBMITTED.name,
            rejectionReason = "",
            submittedAt = System.currentTimeMillis()
        )
        submissions[idx] = updated

        if (old.submissionStatus == SubmissionStatus.TAKEN) {
            val worker = users[old.workerId]
            if (worker != null) {
                users[old.workerId] = worker.copy(
                    pendingBalance = worker.pendingBalance + old.rewardAmount
                )
            }
        }
        return Result.success(updated)
    }

    override suspend fun approveSubmission(submissionId: String, posterId: String): Result<Submission> {
        delay(250)
        val idx = submissions.indexOfFirst { it.submissionId == submissionId }
        if (idx == -1) return Result.failure(IllegalStateException("Submission not found."))
        val sub = submissions[idx]
        if (sub.posterId != posterId) {
            return Result.failure(IllegalStateException("Only the job poster can approve proofs."))
        }
        if (sub.submissionStatus != SubmissionStatus.SUBMITTED) {
            return Result.failure(IllegalStateException("This proof is already reviewed."))
        }

        val now = System.currentTimeMillis()
        val updated = sub.copy(
            status = SubmissionStatus.APPROVED.name,
            rejectionReason = "",
            reviewedAt = now
        )
        submissions[idx] = updated

        val jobIdx = jobs.indexOfFirst { it.jobId == sub.jobId }
        if (jobIdx != -1) {
            val job = jobs[jobIdx]
            val newCompleted = job.completedCount + 1
            jobs[jobIdx] = job.copy(
                completedCount = newCompleted,
                status = if (newCompleted >= job.maxSlots) JobStatus.COMPLETED.name else job.status
            )
        }

        users[sub.workerId]?.let { worker ->
            users[sub.workerId] = worker.copy(
                availableBalance = worker.availableBalance + sub.rewardAmount,
                pendingBalance = (worker.pendingBalance - sub.rewardAmount).coerceAtLeast(0.0),
                jobsCompleted = worker.jobsCompleted + 1
            )
        }
        users[sub.posterId]?.let { poster ->
            users[sub.posterId] = poster.copy(
                escrowBalance = (poster.escrowBalance - sub.rewardAmount).coerceAtLeast(0.0)
            )
        }

        transactions.add(
            0,
            WalletTransaction(
                txId = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = sub.workerId,
                title = "Proof Approved",
                note = sub.jobTitle,
                type = TxType.JOB_EARNING.name,
                amount = sub.rewardAmount,
                status = "Completed",
                createdAt = now
            )
        )
        return Result.success(updated)
    }

    override suspend fun rejectSubmission(
        submissionId: String,
        posterId: String,
        reason: String
    ): Result<Submission> {
        delay(250)
        val cleanReason = reason.trim()
        if (cleanReason.length < 4) {
            return Result.failure(IllegalArgumentException("Please enter a clear rejection reason."))
        }
        val idx = submissions.indexOfFirst { it.submissionId == submissionId }
        if (idx == -1) return Result.failure(IllegalStateException("Submission not found."))
        val sub = submissions[idx]
        if (sub.posterId != posterId) {
            return Result.failure(IllegalStateException("Only the job poster can reject proofs."))
        }
        if (sub.submissionStatus != SubmissionStatus.SUBMITTED) {
            return Result.failure(IllegalStateException("This proof is already reviewed."))
        }

        val updated = sub.copy(
            status = SubmissionStatus.REJECTED.name,
            rejectionReason = cleanReason,
            reviewedAt = System.currentTimeMillis()
        )
        submissions[idx] = updated

        users[sub.workerId]?.let { worker ->
            users[sub.workerId] = worker.copy(
                pendingBalance = (worker.pendingBalance - sub.rewardAmount).coerceAtLeast(0.0),
                jobsRejected = worker.jobsRejected + 1
            )
        }
        return Result.success(updated)
    }

    override suspend fun postJob(draft: JobDraft, poster: UserProfile): Result<JobItem> {
        delay(300)
        val budget = draft.totalEscrowBudget
        val current = users[poster.uid] ?: poster
        if (current.availableBalance < budget) {
            return Result.failure(
                IllegalStateException("Insufficient balance. Need ${budget.formatTaka()} for escrow.")
            )
        }

        val now = System.currentTimeMillis()
        val job = JobItem(
            jobId = "job_${UUID.randomUUID().toString().take(8)}",
            posterId = current.uid,
            posterName = current.name,
            posterVerified = current.verified,
            title = draft.title.trim(),
            category = draft.category.name,
            instructions = draft.instructions.trim(),
            proofRequirement = draft.proofRequirement.trim(),
            proofType = draft.proofType.name,
            rewardAmount = draft.rewardAmount,
            maxSlots = draft.maxSlots,
            takenCount = 0,
            completedCount = 0,
            estimatedMinutes = draft.estimatedMinutes,
            status = JobStatus.OPEN.name,
            createdAt = now
        )
        jobs.add(0, job)
        users[current.uid] = current.copy(
            availableBalance = current.availableBalance - budget,
            escrowBalance = current.escrowBalance + budget,
            jobsPosted = current.jobsPosted + 1
        )
        transactions.add(
            0,
            WalletTransaction(
                txId = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = current.uid,
                title = "Escrow Locked",
                note = "${job.title} (${job.maxSlots} slots)",
                type = TxType.JOB_ESCROW.name,
                amount = budget,
                status = "Locked",
                createdAt = now
            )
        )
        return Result.success(job)
    }

    override suspend fun requestDeposit(
        user: UserProfile,
        method: PaymentMethod,
        accountNumber: String,
        amount: Double,
        trxId: String
    ): Result<WalletTransaction> {
        delay(250)
        val tx = WalletTransaction(
            txId = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = user.uid,
            title = "Deposit via ${method.label}",
            note = "TrxID: ${trxId.trim()} • ${accountNumber.trim()}",
            type = TxType.DEPOSIT.name,
            amount = amount,
            status = "Pending Admin",
            createdAt = System.currentTimeMillis()
        )
        transactions.add(0, tx)
        return Result.success(tx)
    }

    override suspend fun requestWithdraw(
        user: UserProfile,
        method: PaymentMethod,
        accountNumber: String,
        amount: Double
    ): Result<WalletTransaction> {
        delay(250)
        val current = users[user.uid] ?: user
        if (current.availableBalance < amount) {
            return Result.failure(IllegalStateException("Insufficient available balance."))
        }
        users[current.uid] = current.copy(availableBalance = current.availableBalance - amount)
        val tx = WalletTransaction(
            txId = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = current.uid,
            title = "Withdraw to ${method.label}",
            note = accountNumber.trim(),
            type = TxType.WITHDRAW.name,
            amount = amount,
            status = "Pending Admin",
            createdAt = System.currentTimeMillis()
        )
        transactions.add(0, tx)
        return Result.success(tx)
    }
}
