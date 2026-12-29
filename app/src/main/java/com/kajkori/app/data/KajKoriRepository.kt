package com.kajkori.app.data

interface KajKoriRepository {
    val isUsingFirebase: Boolean

    suspend fun getDeviceBoundAccount(deviceId: String): String?
    suspend fun signInWithGoogleAndBindDevice(
        candidate: GoogleAccountCandidate,
        deviceId: String
    ): DeviceBindResult

    suspend fun getUserProfile(uid: String): UserProfile?
    suspend fun signOut()

    suspend fun fetchOpenJobs(
        category: JobCategory = JobCategory.ALL,
        searchQuery: String = "",
        pageSize: Int = 10,
        cursor: Any? = null
    ): Result<JobsPage>

    suspend fun getJobById(jobId: String): Result<JobItem>
    suspend fun getMyTakenSubmissions(uid: String, pageSize: Int = 10): Result<List<Submission>>
    suspend fun getMyPostedJobs(uid: String, pageSize: Int = 10): Result<List<JobItem>>
    suspend fun getPendingProofCounts(posterId: String): Result<Map<String, Int>>
    suspend fun getSubmissionsForJob(jobId: String): Result<List<Submission>>
    suspend fun getTransactions(uid: String, pageSize: Int = 10): Result<List<WalletTransaction>>

    suspend fun takeJob(jobId: String, user: UserProfile): Result<Submission>
    suspend fun submitProof(
        submissionId: String,
        proofText: String,
        proofLink: String,
        proofImageUrl: String
    ): Result<Submission>

    suspend fun approveSubmission(submissionId: String, posterId: String): Result<Submission>
    suspend fun rejectSubmission(
        submissionId: String,
        posterId: String,
        reason: String
    ): Result<Submission>

    suspend fun postJob(draft: JobDraft, poster: UserProfile): Result<JobItem>
    suspend fun requestDeposit(
        user: UserProfile,
        method: PaymentMethod,
        accountNumber: String,
        amount: Double,
        trxId: String
    ): Result<WalletTransaction>

    suspend fun requestWithdraw(
        user: UserProfile,
        method: PaymentMethod,
        accountNumber: String,
        amount: Double
    ): Result<WalletTransaction>
}
