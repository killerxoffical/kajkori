package com.kajkori.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kajkori.app.data.JobItem
import com.kajkori.app.data.Submission
import com.kajkori.app.data.SubmissionStatus
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.components.DeadlinePill
import com.kajkori.app.ui.components.EmptyStateCard
import com.kajkori.app.ui.components.RewardBadge
import com.kajkori.app.ui.components.SlotProgressBar
import com.kajkori.app.ui.components.SubmissionStatusBadge
import com.kajkori.app.ui.theme.AmberDark
import com.kajkori.app.ui.theme.AmberSoft
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.CardBorderStrong
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.ErrorDark
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.ErrorSoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary

/**
 * Exact match to Stitch screen 8._my_jobs.
 */
@Composable
fun MyJobsScreen(
    takenSubmissions: List<Submission>,
    postedJobs: List<JobItem>,
    pendingProofCounts: Map<String, Int>,
    onOpenSubmitProof: (Submission) -> Unit,
    onOpenReviewProofs: (JobItem) -> Unit,
    onBrowseJobs: () -> Unit,
    onGoPostJob: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val totalPendingReviews = pendingProofCounts.values.sum()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Stitch Header & Segmented Pill Toggle (Pure white active pill on #F5F7F9 track)
        Surface(color = SurfaceWhite) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "My Jobs",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                val badge = if (totalPendingReviews > 0) " · $totalPendingReviews" else ""
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    color = SurfaceSubtle,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            color = if (selectedTab == 0) SurfaceWhite else SurfaceSubtle,
                            border = if (selectedTab == 0) BorderStroke(1.dp, CardBorder) else null
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Taking (${takenSubmissions.size})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selectedTab == 0) TextPrimary else TextMuted,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            color = if (selectedTab == 1) SurfaceWhite else SurfaceSubtle,
                            border = if (selectedTab == 1) BorderStroke(1.dp, CardBorder) else null
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Posted (${postedJobs.size}$badge)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selectedTab == 1) TextPrimary else TextMuted,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = CardBorder)

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (takenSubmissions.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Assignment,
                            title = "No jobs taken yet",
                            subtitle = "Pick a micro-job from the feed and submit your proof to earn.",
                            actionLabel = "Browse Jobs",
                            onAction = onBrowseJobs
                        )
                    }
                } else {
                    items(takenSubmissions, key = { it.submissionId }) { sub ->
                        StitchTakenSubmissionCard(
                            submission = sub,
                            onSubmitClick = { onOpenSubmitProof(sub) }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (postedJobs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.PostAdd,
                            title = "You haven't posted a job",
                            subtitle = "Post a task with escrow protection and review worker proofs here.",
                            actionLabel = "Post a Job",
                            onAction = onGoPostJob
                        )
                    }
                } else {
                    items(postedJobs, key = { it.jobId }) { job ->
                        StitchPostedJobCard(
                            job = job,
                            pendingCount = pendingProofCounts[job.jobId] ?: 0,
                            onReviewClick = { onOpenReviewProofs(job) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StitchTakenSubmissionCard(
    submission: Submission,
    onSubmitClick: () -> Unit
) {
    val st = submission.submissionStatus
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = submission.jobTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = submission.posterName,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RewardBadge(
                        amount = submission.rewardAmount,
                        prefix = if (st == SubmissionStatus.APPROVED) "+" else ""
                    )
                    SubmissionStatusBadge(status = st)
                }
            }

            when (st) {
                SubmissionStatus.TAKEN -> {
                    DeadlinePill(deadlineAt = submission.deadlineAt)
                    Button(
                        onClick = onSubmitClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text(
                            text = "Submit Proof",
                            style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite),
                            maxLines = 1
                        )
                    }
                }
                SubmissionStatus.REJECTED -> {
                    if (submission.rejectionReason.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ErrorSoft,
                            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Error,
                                        contentDescription = null,
                                        tint = ErrorDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Rejection Reason",
                                        style = MaterialTheme.typography.labelSmall.copy(color = ErrorDark)
                                    )
                                }
                                Text(
                                    text = submission.rejectionReason,
                                    style = MaterialTheme.typography.bodySmall.copy(color = ErrorDark)
                                )
                            }
                        }
                    }
                    Button(
                        onClick = onSubmitClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                    ) {
                        Text(
                            text = "Fix & Resubmit Proof",
                            style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite),
                            maxLines = 1
                        )
                    }
                }
                SubmissionStatus.SUBMITTED -> {
                    Text(
                        text = "Proof submitted · Waiting for poster review",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
                SubmissionStatus.APPROVED -> {
                    Text(
                        text = "Credited to your Available Balance",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }
        }
    }
}

@Composable
private fun StitchPostedJobCard(
    job: JobItem,
    pendingCount: Int,
    onReviewClick: () -> Unit
) {
    val escrowRemaining = (job.maxSlots - job.completedCount).coerceAtLeast(0) * job.rewardAmount
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${job.rewardAmount.formatTaka()} / slot · ${escrowRemaining.formatTaka()} in escrow",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
                if (pendingCount > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AmberSoft
                    ) {
                        Text(
                            text = "$pendingCount pending review",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AmberDark,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            SlotProgressBar(
                taken = job.takenCount,
                max = job.maxSlots,
                completed = job.completedCount,
                pending = pendingCount
            )

            OutlinedButton(
                onClick = onReviewClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderStrong)
            ) {
                Text(
                    text = if (pendingCount > 0) "Review $pendingCount Proofs" else "View Submissions",
                    style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary),
                    maxLines = 1
                )
            }
        }
    }
}
