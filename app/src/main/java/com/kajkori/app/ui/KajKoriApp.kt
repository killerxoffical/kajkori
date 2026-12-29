package com.kajkori.app.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kajkori.app.data.PaymentMethod
import com.kajkori.app.ui.components.DemoGoogleAccountPickerDialog
import com.kajkori.app.ui.components.DeviceMismatchDialog
import com.kajkori.app.ui.components.StitchToastHost
import com.kajkori.app.ui.components.WelcomeBackDialog
import com.kajkori.app.ui.screens.AccountSuspendedScreen
import com.kajkori.app.ui.screens.DepositScreen
import com.kajkori.app.ui.screens.HomeFeedScreen
import com.kajkori.app.ui.screens.JobDetailScreen
import com.kajkori.app.ui.screens.LoginScreen
import com.kajkori.app.ui.screens.MaintenanceScreen
import com.kajkori.app.ui.screens.MyJobsScreen
import com.kajkori.app.ui.screens.OnboardingScreen
import com.kajkori.app.ui.screens.PostJobScreen
import com.kajkori.app.ui.screens.ProfileScreen
import com.kajkori.app.ui.screens.ReviewProofsScreen
import com.kajkori.app.ui.screens.SplashScreen
import com.kajkori.app.ui.screens.SubmitProofScreen
import com.kajkori.app.ui.screens.TermsPrivacyScreen
import com.kajkori.app.ui.screens.UpdateDownloadingScreen
import com.kajkori.app.ui.screens.UpdateScreen
import com.kajkori.app.ui.screens.WalletScreen
import com.kajkori.app.ui.screens.WithdrawScreen
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted

private enum class BottomTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    HOME("home", "Jobs", Icons.Rounded.Work, Icons.Outlined.WorkOutline),
    MY_JOBS("my_jobs", "My Jobs", Icons.Rounded.Assignment, Icons.Outlined.Assignment),
    POST("post", "Post", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline),
    WALLET("wallet", "Wallet", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    PROFILE("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline)
}

@Composable
fun KajKoriApp(vm: KajKoriViewModel = viewModel()) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()

    val prefs = remember { context.getSharedPreferences("kajkori_prefs", Context.MODE_PRIVATE) }
    var showSplash by remember { mutableStateOf(true) }
    var showTerms by remember { mutableStateOf(false) }
    var showOnboarding by remember {
        mutableStateOf(!prefs.getBoolean("onboarding_done", false))
    }

    LaunchedEffect(Unit) {
        vm.initialize(context)
    }

    val notifPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(state.currentUser?.uid) {
        if (state.currentUser != null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    // Remote Maintenance & Update Gates (also reachable via Profile preview buttons)
    if (state.previewMaintenance || state.remoteConfig.maintenanceMode) {
        MaintenanceScreen(
            config = state.remoteConfig,
            userBalance = state.currentUser?.availableBalance ?: 0.0,
            isChecking = state.isCheckingRemoteConfig,
            isPreview = state.previewMaintenance,
            onCheckAgain = vm::checkRemoteConfig,
            onExitPreview = { vm.setPreviewMaintenance(false) }
        )
        return
    }

    if (state.isDownloadingUpdate || state.previewDownloading) {
        val prog = state.updateDownloadProgress
        UpdateDownloadingScreen(
            versionName = state.remoteConfig.latestVersionName,
            progressPercent = if (state.isDownloadingUpdate) prog.percent else 68,
            downloadedLabel = if (state.isDownloadingUpdate) prog.downloadedLabel else "9.7 / 14.2 MB",
            speedLabel = if (state.isDownloadingUpdate) prog.speedLabel else "3.4 MB/s · ~2s left",
            onCancel = vm::closeUpdateDownloading
        )
        return
    }

    if (state.previewUpdate || (state.remoteConfig.isUpdateAvailable && !state.updateDismissed)) {
        val displayConfig = if (state.previewUpdate && !state.remoteConfig.isUpdateAvailable) {
            state.remoteConfig.copy(
                latestVersionCode = state.remoteConfig.latestVersionCode + 1,
                latestVersionName = "1.7.0"
            )
        } else {
            state.remoteConfig
        }
        UpdateScreen(
            config = displayConfig,
            isPreview = state.previewUpdate,
            onDownloadNow = {
                vm.startInAppUpdate(
                    context = context,
                    apkUrl = displayConfig.apkDownloadUrl,
                    versionName = displayConfig.latestVersionName
                )
            },
            onLater = vm::dismissUpdatePrompt
        )
        return
    }

    val user = state.currentUser

    if (user != null && (user.isBanned || state.previewSuspended)) {
        AccountSuspendedScreen(
            user = user,
            isPreview = state.previewSuspended && !user.isBanned,
            onSignOut = vm::signOut,
            onExitPreview = { vm.setPreviewSuspended(false) }
        )
        return
    }

    if (showOnboarding && user == null) {
        OnboardingScreen(
            onFinish = {
                prefs.edit().putBoolean("onboarding_done", true).apply()
                showOnboarding = false
            }
        )
        return
    }

    if (showTerms) {
        TermsPrivacyScreen(onBack = { showTerms = false })
        return
    }

    if (user == null) {
        Scaffold(
            containerColor = AppBackground,
            snackbarHost = { StitchToastHost(snackbarHostState) }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                LoginScreen(
                    isLoading = state.isSigningIn,
                    isLiveFirebase = vm.isUsingFirebase,
                    boundMaskedEmail = state.boundMaskedEmail,
                    onGoogleSignInClick = { vm.onGoogleSignInClick(context) },
                    onPreviewAppClick = { vm.enterPreviewMode() },
                    onOpenTerms = { showTerms = true }
                )
            }
        }
    } else {
        val navBackStack by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStack?.destination?.route
        val showBottomBar = BottomTab.entries.any { it.route == currentRoute }

        Scaffold(
            containerColor = AppBackground,
            snackbarHost = { StitchToastHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    Surface(color = SurfaceWhite) {
                        Column(modifier = Modifier.navigationBarsPadding()) {
                            HorizontalDivider(color = CardBorder)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BottomTab.entries.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    val tint = if (selected) EmeraldPrimary else TextMuted
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                navController.navigate(tab.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                            contentDescription = tab.label,
                                            tint = tint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = tint,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = BottomTab.HOME.route,
                enterTransition = {
                    androidx.compose.animation.fadeIn(
                        animationSpec = androidx.compose.animation.core.tween(180)
                    ) + androidx.compose.animation.slideInHorizontally(
                        animationSpec = androidx.compose.animation.core.tween(200),
                        initialOffsetX = { it / 12 }
                    )
                },
                exitTransition = {
                    androidx.compose.animation.fadeOut(
                        animationSpec = androidx.compose.animation.core.tween(140)
                    )
                },
                popEnterTransition = {
                    androidx.compose.animation.fadeIn(
                        animationSpec = androidx.compose.animation.core.tween(180)
                    )
                },
                popExitTransition = {
                    androidx.compose.animation.fadeOut(
                        animationSpec = androidx.compose.animation.core.tween(160)
                    ) + androidx.compose.animation.slideOutHorizontally(
                        animationSpec = androidx.compose.animation.core.tween(180),
                        targetOffsetX = { it / 12 }
                    )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppBackground)
                    .padding(padding)
            ) {
                composable(BottomTab.HOME.route) {
                    HomeFeedScreen(
                        user = user,
                        jobs = state.jobs,
                        remoteConfig = state.remoteConfig,
                        selectedCategory = state.selectedCategory,
                        searchQuery = state.searchQuery,
                        isLoading = state.isLoadingJobs,
                        isLoadingMore = state.isLoadingMoreJobs,
                        hasMore = state.hasMoreJobs,
                        refreshCooldownSeconds = state.refreshCooldownSeconds,
                        onCategorySelect = vm::selectCategory,
                        onSearchChange = vm::onSearchChange,
                        onRefresh = vm::refreshJobsWithCooldown,
                        onLoadMore = vm::loadMoreJobs,
                        onJobClick = { job -> navController.navigate("job/${job.jobId}") },
                        onWalletClick = { navController.navigate(BottomTab.WALLET.route) }
                    )
                }

                composable(BottomTab.MY_JOBS.route) {
                    MyJobsScreen(
                        takenSubmissions = state.myTakenSubmissions,
                        postedJobs = state.myPostedJobs,
                        pendingProofCounts = state.pendingProofCounts,
                        onOpenSubmitProof = { sub -> navController.navigate("proof/${sub.submissionId}") },
                        onOpenReviewProofs = { job -> navController.navigate("review/${job.jobId}") },
                        onBrowseJobs = { navController.navigate(BottomTab.HOME.route) },
                        onGoPostJob = { navController.navigate(BottomTab.POST.route) }
                    )
                }

                composable(BottomTab.POST.route) {
                    PostJobScreen(
                        user = user,
                        isPosting = state.isProcessingAction,
                        onPostJob = { draft ->
                            vm.postJob(draft) {
                                navController.navigate(BottomTab.MY_JOBS.route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(BottomTab.WALLET.route) {
                    WalletScreen(
                        user = user,
                        transactions = state.transactions,
                        onOpenDeposit = { navController.navigate("deposit") },
                        onOpenWithdraw = { method -> navController.navigate("withdraw/${method.name}") }
                    )
                }

                composable("deposit") {
                    DepositScreen(
                        user = user,
                        remoteConfig = state.remoteConfig,
                        onBack = { navController.popBackStack() },
                        onSubmitDeposit = { method, number, amount, trxId ->
                            vm.requestDeposit(method, number, amount, trxId)
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = "withdraw/{method}",
                    arguments = listOf(navArgument("method") { type = NavType.StringType })
                ) { entry ->
                    val methodName = entry.arguments?.getString("method") ?: PaymentMethod.BKASH.name
                    val initMethod = runCatching { PaymentMethod.valueOf(methodName) }.getOrDefault(PaymentMethod.BKASH)
                    WithdrawScreen(
                        user = user,
                        initialMethod = initMethod,
                        onBack = { navController.popBackStack() },
                        onSubmitWithdraw = { method, number, amount ->
                            vm.requestWithdraw(method, number, amount)
                            navController.popBackStack()
                        }
                    )
                }

                composable(BottomTab.PROFILE.route) {
                    ProfileScreen(
                        user = user,
                        isLiveFirebase = vm.isUsingFirebase,
                        onPreviewMaintenance = { vm.setPreviewMaintenance(true) },
                        onPreviewUpdate = { vm.setPreviewUpdate(true) },
                        onPreviewSuspended = { vm.setPreviewSuspended(true) },
                        onOpenTerms = { showTerms = true },
                        onSignOut = vm::signOut
                    )
                }

                composable(
                    route = "job/{jobId}",
                    arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                ) { entry ->
                    val jobId = entry.arguments?.getString("jobId").orEmpty()
                    val job = state.jobs.find { it.jobId == jobId }
                        ?: state.myPostedJobs.find { it.jobId == jobId }
                    if (job != null) {
                        val existingSub = state.myTakenSubmissions.find { it.jobId == jobId }
                        JobDetailScreen(
                            job = job,
                            currentUserId = user.uid,
                            existingSubmission = existingSub,
                            isTaking = state.isProcessingAction,
                            onBack = { navController.popBackStack() },
                            onTakeJob = {
                                vm.takeJob(job.jobId) { sub ->
                                    navController.navigate("proof/${sub.submissionId}")
                                }
                            },
                            onOpenSubmitProof = { sub ->
                                navController.navigate("proof/${sub.submissionId}")
                            },
                            onOpenReviewProofs = {
                                navController.navigate("review/${job.jobId}")
                            }
                        )
                    }
                }

                composable(
                    route = "proof/{submissionId}",
                    arguments = listOf(navArgument("submissionId") { type = NavType.StringType })
                ) { entry ->
                    val subId = entry.arguments?.getString("submissionId").orEmpty()
                    val sub = state.myTakenSubmissions.find { it.submissionId == subId }
                    if (sub != null) {
                        SubmitProofScreen(
                            submission = sub,
                            isSubmitting = state.isProcessingAction,
                            onBack = { navController.popBackStack() },
                            onSubmit = { text, link, imageUri ->
                                vm.submitProof(
                                    context = context,
                                    submissionId = sub.submissionId,
                                    proofText = text,
                                    proofLink = link,
                                    imageUri = imageUri
                                ) {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }
                }

                composable(
                    route = "review/{jobId}",
                    arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                ) { entry ->
                    val jobId = entry.arguments?.getString("jobId").orEmpty()
                    val job = state.myPostedJobs.find { it.jobId == jobId }
                        ?: state.jobs.find { it.jobId == jobId }

                    LaunchedEffect(jobId) {
                        vm.loadSubmissionsForJob(jobId)
                    }

                    if (job != null) {
                        ReviewProofsScreen(
                            job = job,
                            submissions = state.activeReviewSubmissions,
                            isLoading = state.isLoadingReviews,
                            isProcessing = state.isProcessingAction,
                            onBack = { navController.popBackStack() },
                            onApprove = vm::approveSubmission,
                            onReject = vm::rejectSubmission
                        )
                    }
                }
            }
        }
    }

    // Popups & Dialogs
    if (state.showDemoAccountPicker) {
        DemoGoogleAccountPickerDialog(
            accounts = vm.demoAccounts,
            boundEmail = state.boundMaskedEmail?.let { masked ->
                vm.demoAccounts.find { maskMatches(it.email, masked) }?.email
            },
            onSelect = vm::onDemoAccountSelected,
            onDismiss = vm::dismissDemoAccountPicker
        )
    }

    state.deviceMismatch?.let { mismatch ->
        DeviceMismatchDialog(
            boundMaskedEmail = mismatch.boundMaskedEmail,
            attemptedEmail = mismatch.attemptedEmail,
            onDismiss = vm::dismissDeviceMismatch
        )
    }

    state.welcomeBackUser?.let { returningUser ->
        WelcomeBackDialog(
            user = returningUser,
            isAutoLogin = state.isAutoLoginPopup,
            onContinue = vm::dismissWelcomeBackDialog
        )
    }
}

private fun maskMatches(email: String, masked: String): Boolean {
    val parts = email.split("@")
    val mParts = masked.split("@")
    if (parts.size != 2 || mParts.size != 2) return false
    return parts[1] == mParts[1] && parts[0].startsWith(mParts[0].removeSuffix("***"))
}
