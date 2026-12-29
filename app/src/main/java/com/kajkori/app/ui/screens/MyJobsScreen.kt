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
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.kajkori.app.ui.components.DeadlinePill
import com.kajkori.app.ui.components.EmptyStateCard
import com.kajkori.app.ui.components.InfoPill
import com.kajkori.app.ui.components.KajKoriCard
import com.kajkori.app.ui.components.RewardBadge
import com.kajkori.app.ui.components.SlotProgressBar
import com.kajkori.app.ui.components.SubmissionStatusBadge
import com.kajkori.app.ui.theme.AmberBorder
import com.kajkori.app.ui.theme.AmberSoft
import com.kajkori.app.ui.theme.AmberWarning
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.ErrorBorder
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.ErrorSoft
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary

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
                    shape = RoundedCornerShape(14.dp),
                    color = com.kajkori.app.ui.theme.SurfaceSubtle,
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
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedTab == 0) EmeraldPrimary else com.kajkori.app.ui.theme.SurfaceSubtle
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Taking (${takenSubmissions.size})",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selectedTab == 0) SurfaceWhite else TextPrimary
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedTab == 1) EmeraldPrimary else com.kajkori.app.ui.theme.SurfaceSubtle
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Posted (${postedJobs.size})$badge",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selectedTab == 1) SurfaceWhite else TextPrimary
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CardBorder)
        )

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
                        TakenSubmissionCard(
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
                        PostedJobCard(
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
private fun TakenSubmissionCard(
    submission: Submission,
    onSubmitClick: () -> Unit
) {
    KajKoriCard {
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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = submission.posterName,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            RewardBadge(amount = submission.rewardAmount)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SubmissionStatusBadge(status = submission.submissionStatus)
            if (submission.submissionStatus == SubmissionStatus.TAKEN) {
                DeadlinePill(deadlineAt = submission.deadlineAt)
            }
        }

        // Visible rejection reason box so the worker immediately knows why a proof was rejected
        if (submission.submissionStatus == SubmissionStatus.REJECTED &&
            submission.rejectionReason.isNotBlank()
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ErrorSoft,
                border = BorderStroke(1.dp, ErrorBorder)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rejection Reason",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ErrorRed,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = submission.rejectionReason,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                        )
                    }
                }
            }
        }

        if (submission.submissionStatus == SubmissionStatus.TAKEN ||
            submission.submissionStatus == SubmissionStatus.REJECTED
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSubmitClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (submission.submissionStatus == SubmissionStatus.REJECTED) {
                        ErrorRed
                    } else {
                        EmeraldPrimary
                    }
                )
            ) {
                Text(
                    text = if (submission.submissionStatus == SubmissionStatus.REJECTED) {
                        "Fix & Resubmit Proof"
                    } else {
                        "Submit Proof"
                    },
                    color = SurfaceWhite,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun PostedJobCard(
    job: JobItem,
    pendingCount: Int,
    onReviewClick: () -> Unit
) {
    KajKoriCard {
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
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoPill(text = job.jobCategory.label)
                    if (pendingCount > 0) {
                        InfoPill(
                            text = "$pendingCount pending review",
                            containerColor = AmberSoft,
                            contentColor = AmberWarning,
                            borderColor = AmberBorder
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            RewardBadge(amount = job.rewardAmount)
        }

        Spacer(modifier = Modifier.height(12.dp))

        SlotProgressBar(
            taken = job.takenCount,
            max = job.maxSlots,
            completed = job.completedCount
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onReviewClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (pendingCount > 0) EmeraldPrimary else CardBorder)
        ) {
            Icon(
                imageVector = Icons.Rounded.RateReview,
                contentDescription = null,
                tint = if (pendingCount > 0) EmeraldPrimary else TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (pendingCount > 0) "Review $pendingCount Proofs" else "View Submissions",
                color = if (pendingCount > 0) EmeraldPrimary else TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
