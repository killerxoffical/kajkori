package com.kajkori.app.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.kajkori.app.BuildConfig
import kotlinx.coroutines.tasks.await
import com.kajkori.app.data.AppConfigRepository
import com.kajkori.app.data.AppRemoteConfig
import com.kajkori.app.data.AuthHelper
import com.kajkori.app.data.CloudflareR2ImageUploader
import com.kajkori.app.data.DeviceBindResult
import com.kajkori.app.data.FirestoreKajKoriRepository
import com.kajkori.app.data.GoogleAccountCandidate
import com.kajkori.app.data.ImageUploader
import com.kajkori.app.data.InAppUpdater
import com.kajkori.app.data.JobCategory
import com.kajkori.app.data.UpdateDownloadProgress
import com.kajkori.app.data.JobDraft
import com.kajkori.app.data.JobItem
import com.kajkori.app.data.KajKoriRepository
import com.kajkori.app.data.LocalMockImageUploader
import com.kajkori.app.data.MockKajKoriRepository
import com.kajkori.app.data.PaymentMethod
import com.kajkori.app.data.Submission
import com.kajkori.app.data.UserProfile
import com.kajkori.app.data.WalletTransaction
import com.kajkori.app.data.maskEmail
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KajKoriUiState(
    val currentUser: UserProfile? = null,
    val boundMaskedEmail: String? = null,
    val isSigningIn: Boolean = false,
    val showDemoAccountPicker: Boolean = false,
    val welcomeBackUser: UserProfile? = null,
    val isAutoLoginPopup: Boolean = false,
    val deviceMismatch: DeviceBindResult.DeviceMismatch? = null,

    // Job Feed (cached in ViewModel -> 0 extra reads when returning from detail screen)
    val jobs: List<JobItem> = emptyList(),
    val selectedCategory: JobCategory = JobCategory.ALL,
    val searchQuery: String = "",
    val isLoadingJobs: Boolean = false,
    val isLoadingMoreJobs: Boolean = false,
    val hasMoreJobs: Boolean = false,
    val refreshCooldownSeconds: Int = 0,

    // My Jobs / Submissions / Review
    val myTakenSubmissions: List<Submission> = emptyList(),
    val myPostedJobs: List<JobItem> = emptyList(),
    val pendingProofCounts: Map<String, Int> = emptyMap(),
    val activeReviewSubmissions: List<Submission> = emptyList(),
    val isLoadingReviews: Boolean = false,
    val isProcessingAction: Boolean = false,

    // Wallet
    val transactions: List<WalletTransaction> = emptyList(),

    // Global feedback
    val snackbarMessage: String? = null,

    // Remote Update & Maintenance (Cloudflare R2 version.json / Firestore app_config/remote)
    val remoteConfig: AppRemoteConfig = AppRemoteConfig(),
    val isCheckingRemoteConfig: Boolean = false,
    val updateDismissed: Boolean = false,
    val previewMaintenance: Boolean = false,
    val previewUpdate: Boolean = false,
    val previewSuspended: Boolean = false,
    val previewDownloading: Boolean = false,
    val isDownloadingUpdate: Boolean = false,
    val updateDownloadProgress: UpdateDownloadProgress = UpdateDownloadProgress()
)

class KajKoriViewModel : ViewModel() {

    private val repository: KajKoriRepository = if (BuildConfig.USE_FIREBASE_BACKEND) {
        FirestoreKajKoriRepository()
    } else {
        MockKajKoriRepository()
    }

    private val imageUploader: ImageUploader = if (
        BuildConfig.USE_FIREBASE_BACKEND &&
        BuildConfig.CLOUDFLARE_UPLOAD_URL.startsWith("https://")
    ) {
        CloudflareR2ImageUploader()
    } else {
        LocalMockImageUploader()
    }

    private val configRepository = AppConfigRepository()
    private var jobsCursor: Any? = null
    private var searchDebounceJob: kotlinx.coroutines.Job? = null
    private var deviceId: String = "unknown_device"
    private var appContext: Context? = null

    val isUsingFirebase: Boolean
        get() = repository.isUsingFirebase

    val demoAccounts: List<GoogleAccountCandidate>
        get() = (repository as? MockKajKoriRepository)?.sampleGoogleAccounts.orEmpty()

    private val _uiState = MutableStateFlow(KajKoriUiState())
    val uiState: StateFlow<KajKoriUiState> = _uiState.asStateFlow()

    fun initialize(context: Context) {
        appContext = context.applicationContext
        deviceId = AuthHelper.getDeviceId(context)
        checkRemoteConfig()
        viewModelScope.launch {
            // 1. Instant auto-login if FirebaseAuth already has a signed-in user on this phone
            if (AuthHelper.isLiveGoogleSignInConfigured) {
                val fbUser = FirebaseAuth.getInstance().currentUser
                if (fbUser != null && !fbUser.email.isNullOrBlank()) {
                    val candidate = GoogleAccountCandidate(
                        uid = fbUser.uid,
                        name = fbUser.displayName ?: fbUser.email!!.substringBefore("@"),
                        email = fbUser.email!!,
                        photoUrl = fbUser.photoUrl?.toString().orEmpty()
                    )
                    completeGoogleSignIn(candidate, isAuto = true)
                    return@launch
                }
            }

            val boundEmail = repository.getDeviceBoundAccount(deviceId)
            _uiState.update { it.copy(boundMaskedEmail = boundEmail?.let(::maskEmail)) }

            // 2. Fallback silent Credential Manager login if app data was cleared
            if (AuthHelper.isLiveGoogleSignInConfigured && boundEmail != null) {
                attemptLiveGoogleSignIn(context, onlyAuthorized = true)
            } else if (!repository.isUsingFirebase && boundEmail != null) {
                val match = demoAccounts.find { it.email == boundEmail }
                if (match != null) {
                    completeGoogleSignIn(match, isAuto = true)
                }
            }
        }
    }

    fun onGoogleSignInClick(context: Context) {
        if (AuthHelper.isLiveGoogleSignInConfigured) {
            attemptLiveGoogleSignIn(context, onlyAuthorized = false)
        } else {
            _uiState.update {
                it.copy(
                    snackbarMessage = "Real Google Sign-In needs google-services.json + Web Client ID for com.kajkori.app."
                )
            }
        }
    }

    /**
     * Allows inspecting the full app UI before Firebase google-services.json is attached,
     * without displaying any fake Google account picker.
     */
    fun enterPreviewMode() {
        val sample = demoAccounts.firstOrNull() ?: return
        completeGoogleSignIn(sample, isAuto = false)
    }

    private fun attemptLiveGoogleSignIn(context: Context, onlyAuthorized: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSigningIn = true) }
            val result = AuthHelper.requestGoogleAccount(context, onlyAuthorized = onlyAuthorized)
            result.onSuccess { credential ->
                val authRes = runCatching {
                    val firebaseCred = GoogleAuthProvider.getCredential(credential.idToken, null)
                    FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await().user
                }
                val fbUser = authRes.getOrNull()
                val realUid = fbUser?.uid ?: credential.id
                val realEmail = fbUser?.email ?: credential.id
                val realName = fbUser?.displayName
                    ?: credential.displayName
                    ?: realEmail.substringBefore("@")
                val realPhoto = fbUser?.photoUrl?.toString()
                    ?: credential.profilePictureUri?.toString().orEmpty()

                val candidate = GoogleAccountCandidate(
                    uid = realUid,
                    name = realName,
                    email = realEmail,
                    photoUrl = realPhoto
                )
                completeGoogleSignIn(candidate, isAuto = onlyAuthorized)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSigningIn = false,
                        snackbarMessage = if (onlyAuthorized) null else err.message
                    )
                }
            }
        }
    }

    fun onDemoAccountSelected(candidate: GoogleAccountCandidate) {
        _uiState.update { it.copy(showDemoAccountPicker = false) }
        val isReturning = _uiState.value.boundMaskedEmail != null
        completeGoogleSignIn(candidate, isAuto = isReturning)
    }

    fun dismissDemoAccountPicker() {
        _uiState.update { it.copy(showDemoAccountPicker = false) }
    }

    private fun completeGoogleSignIn(candidate: GoogleAccountCandidate, isAuto: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSigningIn = true) }
            when (val res = repository.signInWithGoogleAndBindDevice(candidate, deviceId)) {
                is DeviceBindResult.Success -> {
                    _uiState.update {
                        it.copy(
                            currentUser = res.user,
                            boundMaskedEmail = maskEmail(res.user.email),
                            isSigningIn = false,
                            welcomeBackUser = if (isAuto) null else res.user,
                            isAutoLoginPopup = isAuto || res.isReturning
                        )
                    }
                    if (!isAuto) {
                        appContext?.let { ctx ->
                            com.kajkori.app.data.NotificationHelper.showWelcomeNotification(ctx, res.user.name)
                        }
                    }
                    loadAllDashboardData(resetJobs = true)
                }
                is DeviceBindResult.DeviceMismatch -> {
                    _uiState.update {
                        it.copy(
                            isSigningIn = false,
                            deviceMismatch = res
                        )
                    }
                }
                is DeviceBindResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSigningIn = false,
                            snackbarMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun dismissWelcomeBackDialog() {
        _uiState.update { it.copy(welcomeBackUser = null) }
    }

    fun dismissDeviceMismatch() {
        _uiState.update { it.copy(deviceMismatch = null) }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _uiState.update {
                it.copy(
                    currentUser = null,
                    welcomeBackUser = null,
                    snackbarMessage = "Signed out. Device remains linked to your Google account."
                )
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun checkRemoteConfig() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingRemoteConfig = true) }
            val cfg = configRepository.fetchRemoteConfig()
            _uiState.update {
                it.copy(
                    remoteConfig = cfg,
                    isCheckingRemoteConfig = false
                )
            }
        }
    }

    fun dismissUpdatePrompt() {
        _uiState.update { it.copy(updateDismissed = true, previewUpdate = false) }
    }

    fun setPreviewMaintenance(show: Boolean) {
        _uiState.update { it.copy(previewMaintenance = show) }
    }

    fun setPreviewUpdate(show: Boolean) {
        _uiState.update { it.copy(previewUpdate = show) }
    }

    fun setPreviewSuspended(show: Boolean) {
        _uiState.update { it.copy(previewSuspended = show) }
    }

    fun setPreviewDownloading(show: Boolean) {
        _uiState.update { it.copy(previewDownloading = show) }
    }

    fun startInAppUpdate(context: Context, apkUrl: String, versionName: String) {
        if (apkUrl.isBlank() || apkUrl.contains("YOUR_R2_PUBLIC_DOMAIN")) {
            _uiState.update {
                it.copy(snackbarMessage = "Update URL is not configured yet.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDownloadingUpdate = true,
                    previewUpdate = false,
                    updateDownloadProgress = UpdateDownloadProgress(
                        percent = 1,
                        downloadedLabel = "Starting...",
                        speedLabel = "Connecting..."
                    )
                )
            }
            InAppUpdater.downloadAndInstallApk(context, apkUrl, versionName) { progress ->
                _uiState.update { state ->
                    state.copy(
                        updateDownloadProgress = progress,
                        snackbarMessage = progress.error ?: state.snackbarMessage,
                        isDownloadingUpdate = if (progress.error != null) false else state.isDownloadingUpdate
                    )
                }
            }
        }
    }

    fun closeUpdateDownloading() {
        _uiState.update { it.copy(isDownloadingUpdate = false, previewDownloading = false) }
    }

    private fun loadAllDashboardData(resetJobs: Boolean) {
        val user = _uiState.value.currentUser ?: return
        if (resetJobs) {
            fetchJobs(reset = true)
        }
        viewModelScope.launch {
            val profile = repository.getUserProfile(user.uid) ?: user
            val taken = repository.getMyTakenSubmissions(user.uid).getOrDefault(emptyList())
            val posted = repository.getMyPostedJobs(user.uid).getOrDefault(emptyList())
            val pendingMap = repository.getPendingProofCounts(user.uid).getOrDefault(emptyMap())
            val txs = repository.getTransactions(user.uid).getOrDefault(emptyList())
            appContext?.let { ctx ->
                taken.filter { it.submissionStatus == com.kajkori.app.data.SubmissionStatus.APPROVED }
                    .forEach { sub ->
                        com.kajkori.app.data.NotificationHelper.showJobApprovedNotification(
                            context = ctx,
                            submissionId = sub.submissionId,
                            jobTitle = sub.jobTitle,
                            rewardAmount = sub.rewardAmount
                        )
                    }
            }
            _uiState.update {
                it.copy(
                    currentUser = profile,
                    myTakenSubmissions = taken,
                    myPostedJobs = posted,
                    pendingProofCounts = pendingMap,
                    transactions = txs
                )
            }
        }
    }

    fun selectCategory(category: JobCategory) {
        if (_uiState.value.selectedCategory == category) return
        _uiState.update { it.copy(selectedCategory = category) }
        fetchJobs(reset = true)
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(350L)
            fetchJobs(reset = true)
        }
    }

    fun refreshJobsWithCooldown() {
        if (_uiState.value.refreshCooldownSeconds > 0) return
        checkRemoteConfig()
        fetchJobs(reset = true)
        loadAllDashboardData(resetJobs = false)
        startRefreshCooldown()
    }

    private fun startRefreshCooldown() {
        viewModelScope.launch {
            for (sec in 10 downTo 1) {
                _uiState.update { it.copy(refreshCooldownSeconds = sec) }
                delay(1000L)
            }
            _uiState.update { it.copy(refreshCooldownSeconds = 0) }
        }
    }

    fun loadMoreJobs() {
        if (_uiState.value.isLoadingMoreJobs || !_uiState.value.hasMoreJobs) return
        fetchJobs(reset = false)
    }

    private fun fetchJobs(reset: Boolean) {
        viewModelScope.launch {
            if (reset) {
                jobsCursor = null
                _uiState.update { it.copy(isLoadingJobs = true) }
            } else {
                _uiState.update { it.copy(isLoadingMoreJobs = true) }
            }

            val result = repository.fetchOpenJobs(
                category = _uiState.value.selectedCategory,
                searchQuery = _uiState.value.searchQuery,
                pageSize = 10,
                cursor = jobsCursor
            )

            result.onSuccess { page ->
                jobsCursor = page.cursor
                _uiState.update { state ->
                    state.copy(
                        jobs = if (reset) page.items else state.jobs + page.items,
                        hasMoreJobs = page.hasMore,
                        isLoadingJobs = false,
                        isLoadingMoreJobs = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingJobs = false,
                        isLoadingMoreJobs = false,
                        snackbarMessage = err.message ?: "Failed to load jobs."
                    )
                }
            }
        }
    }

    fun takeJob(jobId: String, onSuccess: (Submission) -> Unit) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAction = true) }
            repository.takeJob(jobId, user).onSuccess { sub ->
                // Update job slot count locally without re-reading the entire feed
                val updatedJobs = _uiState.value.jobs.map { job ->
                    if (job.jobId == jobId) job.copy(takenCount = job.takenCount + 1) else job
                }
                _uiState.update {
                    it.copy(
                        isProcessingAction = false,
                        jobs = updatedJobs,
                        myTakenSubmissions = listOf(sub) + it.myTakenSubmissions.filterNot { s -> s.submissionId == sub.submissionId },
                        snackbarMessage = "Job locked! Submit your proof within 30 minutes."
                    )
                }
                onSuccess(sub)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isProcessingAction = false,
                        snackbarMessage = err.message ?: "Could not take this job."
                    )
                }
            }
        }
    }

    fun submitProof(
        context: Context,
        submissionId: String,
        proofText: String,
        proofLink: String,
        imageUri: Uri?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAction = true) }
            var uploadedUrl = ""
            if (imageUri != null) {
                val uploadResult = imageUploader.uploadProofImage(context, imageUri)
                if (uploadResult.isFailure) {
                    _uiState.update {
                        it.copy(
                            isProcessingAction = false,
                            snackbarMessage = uploadResult.exceptionOrNull()?.message ?: "Image upload failed."
                        )
                    }
                    return@launch
                }
                uploadedUrl = uploadResult.getOrDefault("")
            }

            repository.submitProof(submissionId, proofText, proofLink, uploadedUrl)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isProcessingAction = false,
                            myTakenSubmissions = state.myTakenSubmissions.map {
                                if (it.submissionId == updated.submissionId) updated else it
                            },
                            snackbarMessage = "Proof submitted! Waiting for poster review."
                        )
                    }
                    loadAllDashboardData(resetJobs = false)
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isProcessingAction = false,
                            snackbarMessage = err.message ?: "Could not submit proof."
                        )
                    }
                }
        }
    }

    fun loadSubmissionsForJob(jobId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReviews = true) }
            repository.getSubmissionsForJob(jobId)
                .onSuccess { list ->
                    _uiState.update { it.copy(activeReviewSubmissions = list, isLoadingReviews = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingReviews = false,
                            snackbarMessage = err.message ?: "Failed to load submissions."
                        )
                    }
                }
        }
    }

    fun approveSubmission(submission: Submission) {
        val posterId = _uiState.value.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAction = true) }
            repository.approveSubmission(submission.submissionId, posterId)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isProcessingAction = false,
                            activeReviewSubmissions = state.activeReviewSubmissions.map {
                                if (it.submissionId == updated.submissionId) updated else it
                            },
                            snackbarMessage = "Approved! Reward added to worker's wallet."
                        )
                    }
                    loadAllDashboardData(resetJobs = false)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isProcessingAction = false,
                            snackbarMessage = err.message ?: "Could not approve proof."
                        )
                    }
                }
        }
    }

    fun rejectSubmission(submission: Submission, reason: String) {
        val posterId = _uiState.value.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAction = true) }
            repository.rejectSubmission(submission.submissionId, posterId, reason)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isProcessingAction = false,
                            activeReviewSubmissions = state.activeReviewSubmissions.map {
                                if (it.submissionId == updated.submissionId) updated else it
                            },
                            snackbarMessage = "Proof rejected with reason sent to worker."
                        )
                    }
                    loadAllDashboardData(resetJobs = false)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isProcessingAction = false,
                            snackbarMessage = err.message ?: "Could not reject proof."
                        )
                    }
                }
        }
    }

    fun postJob(draft: JobDraft, onSuccess: () -> Unit) {
        val poster = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAction = true) }
            repository.postJob(draft, poster)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isProcessingAction = false,
                            snackbarMessage = "Job published & escrow locked!"
                        )
                    }
                    loadAllDashboardData(resetJobs = true)
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isProcessingAction = false,
                            snackbarMessage = err.message ?: "Failed to publish job."
                        )
                    }
                }
        }
    }

    fun requestDeposit(method: PaymentMethod, number: String, amount: Double, trxId: String) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.requestDeposit(user, method, number, amount, trxId)
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Deposit request sent for admin verification.") }
                    loadAllDashboardData(resetJobs = false)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message) }
                }
        }
    }

    fun requestWithdraw(method: PaymentMethod, number: String, amount: Double) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.requestWithdraw(user, method, number, amount)
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Withdraw request submitted!") }
                    loadAllDashboardData(resetJobs = false)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message) }
                }
        }
    }
}
