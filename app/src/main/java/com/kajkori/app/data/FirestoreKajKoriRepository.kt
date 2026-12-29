package com.kajkori.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Production Firebase Firestore repository optimized for the Spark (Free) tier:
 * - Strict pagination (`limit(15)`) on feeds & lists
 * - `.get()` instead of wasteful live listeners on whole collections
 * - Atomic `runTransaction` for slot locking, escrow deduction, approve/reject wallet credits
 * - Device-to-Google-account binding in `device_bindings/{androidId}`
 */
class FirestoreKajKoriRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : KajKoriRepository {

    override val isUsingFirebase: Boolean = true

    private val usersCol = db.collection("users")
    private val bindingsCol = db.collection("device_bindings")
    private val jobsCol = db.collection("jobs")
    private val submissionsCol = db.collection("submissions")
    private val transactionsCol = db.collection("transactions")

    override suspend fun getDeviceBoundAccount(deviceId: String): String? {
        return runCatching {
            val snap = bindingsCol.document(deviceId).get().await()
            if (snap.exists()) snap.getString("boundEmail") else null
        }.getOrNull()
    }

    override suspend fun signInWithGoogleAndBindDevice(
        candidate: GoogleAccountCandidate,
        deviceId: String
    ): DeviceBindResult {
        return try {
            val bindingRef = bindingsCol.document(deviceId)
            val userRef = usersCol.document(candidate.uid)

            db.runTransaction { tx ->
                val bindingSnap = tx.get(bindingRef)
                val userSnap = tx.get(userRef)

                if (bindingSnap.exists()) {
                    val boundUid = bindingSnap.getString("boundUid").orEmpty()
                    val boundEmail = bindingSnap.getString("boundEmail").orEmpty()
                    if (boundUid.isNotBlank() && boundUid != candidate.uid) {
                        return@runTransaction DeviceBindResult.DeviceMismatch(
                            boundMaskedEmail = maskEmail(boundEmail),
                            attemptedEmail = candidate.email
                        )
                    }
                } else {
                    tx.set(
                        bindingRef,
                        mapOf(
                            "deviceId" to deviceId,
                            "boundUid" to candidate.uid,
                            "boundEmail" to candidate.email,
                            "boundAt" to System.currentTimeMillis()
                        )
                    )
                }

                val isReturning = userSnap.exists()
                val profile = if (isReturning) {
                    userSnap.toObject(UserProfile::class.java)
                        ?: UserProfile(
                            uid = candidate.uid,
                            name = candidate.name,
                            email = candidate.email,
                            photoUrl = candidate.photoUrl,
                            boundDeviceId = deviceId
                        )
                } else {
                    UserProfile(
                        uid = candidate.uid,
                        name = candidate.name,
                        email = candidate.email,
                        photoUrl = candidate.photoUrl,
                        availableBalance = 0.0,
                        boundDeviceId = deviceId,
                        verified = true,
                        createdAt = System.currentTimeMillis()
                    ).also { tx.set(userRef, it) }
                }

                DeviceBindResult.Success(user = profile, isReturning = isReturning)
            }.await()
        } catch (e: Exception) {
            DeviceBindResult.Error(e.message ?: "Failed to sign in with Google.")
        }
    }

    override suspend fun getUserProfile(uid: String): UserProfile? {
        return runCatching {
            usersCol.document(uid).get().await().toObject(UserProfile::class.java)
        }.getOrNull()
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun fetchOpenJobs(
        category: JobCategory,
        searchQuery: String,
        pageSize: Int,
        cursor: Any?
    ): Result<JobsPage> = runCatching {
        var query: Query = jobsCol
            .whereEqualTo("status", JobStatus.OPEN.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(pageSize.toLong())

        if (category != JobCategory.ALL) {
            query = jobsCol
                .whereEqualTo("status", JobStatus.OPEN.name)
                .whereEqualTo("category", category.name)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(pageSize.toLong())
        }

        if (cursor is DocumentSnapshot) {
            query = query.startAfter(cursor)
        }

        val snap = query.get().await()
        var items = snap.documents.mapNotNull { it.toObject(JobItem::class.java)?.copy(jobId = it.id) }

        val q = searchQuery.trim().lowercase()
        if (q.isNotEmpty()) {
            items = items.filter {
                it.title.lowercase().contains(q) ||
                    it.instructions.lowercase().contains(q) ||
                    it.posterName.lowercase().contains(q)
            }
        }

        val lastDoc = snap.documents.lastOrNull()
        JobsPage(
            items = items,
            hasMore = snap.size() == pageSize,
            cursor = lastDoc
        )
    }

    override suspend fun getJobById(jobId: String): Result<JobItem> = runCatching {
        val doc = jobsCol.document(jobId).get().await()
        doc.toObject(JobItem::class.java)?.copy(jobId = doc.id)
            ?: throw IllegalStateException("Job not found.")
    }

    override suspend fun getMyTakenSubmissions(uid: String, pageSize: Int): Result<List<Submission>> =
        runCatching {
            submissionsCol
                .whereEqualTo("workerId", uid)
                .orderBy("takenAt", Query.Direction.DESCENDING)
                .limit(pageSize.toLong())
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Submission::class.java)?.copy(submissionId = it.id) }
        }

    override suspend fun getMyPostedJobs(uid: String, pageSize: Int): Result<List<JobItem>> =
        runCatching {
            jobsCol
                .whereEqualTo("posterId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(pageSize.toLong())
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(JobItem::class.java)?.copy(jobId = it.id) }
        }

    override suspend fun getPendingProofCounts(posterId: String): Result<Map<String, Int>> =
        runCatching {
            val snap = submissionsCol
                .whereEqualTo("posterId", posterId)
                .whereEqualTo("status", SubmissionStatus.SUBMITTED.name)
                .limit(50)
                .get()
                .await()
            snap.documents
                .mapNotNull { it.getString("jobId") }
                .groupingBy { it }
                .eachCount()
        }

    override suspend fun getSubmissionsForJob(jobId: String): Result<List<Submission>> =
        runCatching {
            submissionsCol
                .whereEqualTo("jobId", jobId)
                .orderBy("takenAt", Query.Direction.DESCENDING)
                .limit(30)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Submission::class.java)?.copy(submissionId = it.id) }
        }

    override suspend fun getTransactions(uid: String, pageSize: Int): Result<List<WalletTransaction>> =
        runCatching {
            transactionsCol
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(pageSize.toLong())
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(WalletTransaction::class.java)?.copy(txId = it.id) }
        }

    override suspend fun takeJob(jobId: String, user: UserProfile): Result<Submission> = runCatching {
        val jobRef = jobsCol.document(jobId)
        val submissionRef = submissionsCol.document("${jobId}_${user.uid}")

        db.runTransaction { tx ->
            val jobSnap = tx.get(jobRef)
            val existingSub = tx.get(submissionRef)
            if (existingSub.exists()) {
                throw IllegalStateException("You have already taken this job.")
            }

            val job = jobSnap.toObject(JobItem::class.java)
                ?: throw IllegalStateException("Job not found.")

            if (job.posterId == user.uid) {
                throw IllegalStateException("You cannot take your own posted job.")
            }
            if (job.takenCount >= job.maxSlots) {
                throw IllegalStateException("All slots for this job are already taken.")
            }

            val now = System.currentTimeMillis()
            val submission = Submission(
                submissionId = submissionRef.id,
                jobId = jobId,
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

            tx.update(jobRef, "takenCount", job.takenCount + 1)
            tx.set(submissionRef, submission)
            submission
        }.await()
    }

    override suspend fun submitProof(
        submissionId: String,
        proofText: String,
        proofLink: String,
        proofImageUrl: String
    ): Result<Submission> = runCatching {
        val subRef = submissionsCol.document(submissionId)
        val now = System.currentTimeMillis()

        db.runTransaction { tx ->
            val snap = tx.get(subRef)
            val sub = snap.toObject(Submission::class.java)
                ?: throw IllegalStateException("Submission not found.")
            if (sub.submissionStatus != SubmissionStatus.TAKEN &&
                sub.submissionStatus != SubmissionStatus.REJECTED
            ) {
                throw IllegalStateException("Proof already submitted for this job.")
            }

            val workerRef = usersCol.document(sub.workerId)
            val workerSnap = tx.get(workerRef)
            val currentPending = workerSnap.getDouble("pendingBalance") ?: 0.0

            val updated = sub.copy(
                proofText = proofText.trim(),
                proofLink = proofLink.trim(),
                proofImageUrl = proofImageUrl.trim(),
                status = SubmissionStatus.SUBMITTED.name,
                rejectionReason = "",
                submittedAt = now
            )

            tx.set(subRef, updated)
            if (sub.submissionStatus == SubmissionStatus.TAKEN) {
                tx.update(workerRef, "pendingBalance", currentPending + sub.rewardAmount)
            }
            updated
        }.await()
    }

    override suspend fun approveSubmission(submissionId: String, posterId: String): Result<Submission> =
        runCatching {
            val subRef = submissionsCol.document(submissionId)
            db.runTransaction { tx ->
                val sub = tx.get(subRef).toObject(Submission::class.java)
                    ?: throw IllegalStateException("Submission not found.")
                if (sub.posterId != posterId) {
                    throw IllegalStateException("Only the job poster can approve proofs.")
                }
                if (sub.submissionStatus != SubmissionStatus.SUBMITTED) {
                    throw IllegalStateException("This proof is already reviewed.")
                }

                val jobRef = jobsCol.document(sub.jobId)
                val workerRef = usersCol.document(sub.workerId)
                val posterRef = usersCol.document(sub.posterId)

                val job = tx.get(jobRef).toObject(JobItem::class.java)
                    ?: throw IllegalStateException("Job not found.")
                val workerSnap = tx.get(workerRef)
                val posterSnap = tx.get(posterRef)

                val newWorkerAvail = (workerSnap.getDouble("availableBalance") ?: 0.0) + sub.rewardAmount
                val newWorkerPending = ((workerSnap.getDouble("pendingBalance") ?: 0.0) - sub.rewardAmount).coerceAtLeast(0.0)
                val newWorkerCompleted = (workerSnap.getLong("jobsCompleted") ?: 0L).toInt() + 1

                val newPosterEscrow = ((posterSnap.getDouble("escrowBalance") ?: 0.0) - sub.rewardAmount).coerceAtLeast(0.0)
                val newCompletedCount = job.completedCount + 1
                val newJobStatus = if (newCompletedCount >= job.maxSlots) JobStatus.COMPLETED.name else job.status

                val now = System.currentTimeMillis()
                val updated = sub.copy(
                    status = SubmissionStatus.APPROVED.name,
                    rejectionReason = "",
                    reviewedAt = now
                )

                tx.set(subRef, updated)
                tx.update(
                    jobRef,
                    mapOf(
                        "completedCount" to newCompletedCount,
                        "status" to newJobStatus
                    )
                )
                tx.update(
                    workerRef,
                    mapOf(
                        "availableBalance" to newWorkerAvail,
                        "pendingBalance" to newWorkerPending,
                        "jobsCompleted" to newWorkerCompleted
                    )
                )
                tx.update(posterRef, "escrowBalance", newPosterEscrow)

                val txRef = transactionsCol.document()
                tx.set(
                    txRef,
                    WalletTransaction(
                        txId = txRef.id,
                        userId = sub.workerId,
                        title = "Proof Approved",
                        note = sub.jobTitle,
                        type = TxType.JOB_EARNING.name,
                        amount = sub.rewardAmount,
                        status = "Completed",
                        createdAt = now
                    )
                )
                updated
            }.await()
        }

    override suspend fun rejectSubmission(
        submissionId: String,
        posterId: String,
        reason: String
    ): Result<Submission> = runCatching {
        val cleanReason = reason.trim()
        require(cleanReason.length >= 4) { "Please provide a clear rejection reason." }

        val subRef = submissionsCol.document(submissionId)
        db.runTransaction { tx ->
            val sub = tx.get(subRef).toObject(Submission::class.java)
                ?: throw IllegalStateException("Submission not found.")
            if (sub.posterId != posterId) {
                throw IllegalStateException("Only the job poster can reject proofs.")
            }
            if (sub.submissionStatus != SubmissionStatus.SUBMITTED) {
                throw IllegalStateException("This proof is already reviewed.")
            }

            val workerRef = usersCol.document(sub.workerId)
            val workerSnap = tx.get(workerRef)
            val newWorkerPending = ((workerSnap.getDouble("pendingBalance") ?: 0.0) - sub.rewardAmount).coerceAtLeast(0.0)
            val newWorkerRejected = (workerSnap.getLong("jobsRejected") ?: 0L).toInt() + 1

            val updated = sub.copy(
                status = SubmissionStatus.REJECTED.name,
                rejectionReason = cleanReason,
                reviewedAt = System.currentTimeMillis()
            )
            tx.set(subRef, updated)
            tx.update(
                workerRef,
                mapOf(
                    "pendingBalance" to newWorkerPending,
                    "jobsRejected" to newWorkerRejected
                )
            )
            updated
        }.await()
    }

    override suspend fun postJob(draft: JobDraft, poster: UserProfile): Result<JobItem> = runCatching {
        val budget = draft.totalEscrowBudget
        val posterRef = usersCol.document(poster.uid)
        val jobRef = jobsCol.document()
        val now = System.currentTimeMillis()

        db.runTransaction { tx ->
            val posterSnap = tx.get(posterRef)
            val avail = posterSnap.getDouble("availableBalance") ?: 0.0
            val escrow = posterSnap.getDouble("escrowBalance") ?: 0.0
            val posted = (posterSnap.getLong("jobsPosted") ?: 0L).toInt()

            if (avail < budget) {
                throw IllegalStateException("Insufficient balance. Need ${budget.formatTaka()} for escrow.")
            }

            val job = JobItem(
                jobId = jobRef.id,
                posterId = poster.uid,
                posterName = poster.name,
                posterVerified = poster.verified,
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

            tx.set(jobRef, job)
            tx.update(
                posterRef,
                mapOf(
                    "availableBalance" to (avail - budget),
                    "escrowBalance" to (escrow + budget),
                    "jobsPosted" to (posted + 1)
                )
            )

            val txRef = transactionsCol.document()
            tx.set(
                txRef,
                WalletTransaction(
                    txId = txRef.id,
                    userId = poster.uid,
                    title = "Escrow Locked",
                    note = "${job.title} (${job.maxSlots} slots)",
                    type = TxType.JOB_ESCROW.name,
                    amount = budget,
                    status = "Locked",
                    createdAt = now
                )
            )
            job
        }.await()
    }

    override suspend fun requestDeposit(
        user: UserProfile,
        method: PaymentMethod,
        accountNumber: String,
        amount: Double,
        trxId: String
    ): Result<WalletTransaction> = runCatching {
        val txRef = transactionsCol.document()
        val txItem = WalletTransaction(
            txId = txRef.id,
            userId = user.uid,
            title = "Deposit via ${method.label}",
            note = "TrxID: ${trxId.trim()} • $accountNumber",
            type = TxType.DEPOSIT.name,
            amount = amount,
            status = "Pending Admin",
            createdAt = System.currentTimeMillis()
        )
        txRef.set(txItem).await()
        txItem
    }

    override suspend fun requestWithdraw(
        user: UserProfile,
        method: PaymentMethod,
        accountNumber: String,
        amount: Double
    ): Result<WalletTransaction> = runCatching {
        val userRef = usersCol.document(user.uid)
        val txRef = transactionsCol.document()
        val now = System.currentTimeMillis()

        db.runTransaction { tx ->
            val snap = tx.get(userRef)
            val avail = snap.getDouble("availableBalance") ?: 0.0
            if (avail < amount) {
                throw IllegalStateException("Insufficient available balance.")
            }
            tx.update(userRef, "availableBalance", avail - amount)
            val txItem = WalletTransaction(
                txId = txRef.id,
                userId = user.uid,
                title = "Withdraw to ${method.label}",
                note = accountNumber.trim(),
                type = TxType.WITHDRAW.name,
                amount = amount,
                status = "Pending Admin",
                createdAt = now
            )
            tx.set(txRef, txItem)
            txItem
        }.await()
    }
}
