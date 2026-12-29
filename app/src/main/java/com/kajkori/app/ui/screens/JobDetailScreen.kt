package com.kajkori.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kajkori.app.data.JobItem
import com.kajkori.app.data.Submission
import com.kajkori.app.data.SubmissionStatus
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.components.AvatarInitials
import com.kajkori.app.ui.components.InfoPill
import com.kajkori.app.ui.components.KajKoriCard
import com.kajkori.app.ui.components.SlotProgressBar
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimaryDark
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.ErrorBorder
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.ErrorSoft
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

@Composable
fun JobDetailScreen(
    job: JobItem,
    currentUserId: String,
    existingSubmission: Submission?,
    isTaking: Boolean,
    onBack: () -> Unit,
    onTakeJob: () -> Unit,
    onOpenSubmitProof: (Submission) -> Unit,
    onOpenReviewProofs: () -> Unit
) {
    val isPoster = job.posterId == currentUserId
    val isFull = job.remainingSlots <= 0

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            Surface(color = SurfaceWhite) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Text(
                        text = "Job Details",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    InfoPill(text = job.jobCategory.label)
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        },
        bottomBar = {
            Surface(
                color = SurfaceWhite,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    when {
                        isPoster -> {
                            Button(
                                onClick = onOpenReviewProofs,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TextPrimary)
                            ) {
                                Text(
                                    text = "Review Submitted Proofs",
                                    style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite),
                                    maxLines = 1
                                )
                            }
                        }

                        existingSubmission?.submissionStatus == SubmissionStatus.TAKEN -> {
                            Button(
                                onClick = { onOpenSubmitProof(existingSubmission) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                            ) {
                                Text(
                                    text = "Submit Proof Now",
                                    style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite),
                                    maxLines = 1
                                )
                            }
                        }

                        existingSubmission?.submissionStatus == SubmissionStatus.REJECTED -> {
                            Button(
                                onClick = { onOpenSubmitProof(existingSubmission) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                            ) {
                                Text(
                                    text = "Fix & Resubmit Proof",
                                    style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite),
                                    maxLines = 1
                                )
                            }
                        }

                        existingSubmission != null -> {
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = existingSubmission.submissionStatus.label,
                                    maxLines = 1
                                )
                            }
                        }

                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "You earn",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = job.rewardAmount.formatTaka(),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            color = EmeraldPrimaryDark
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Button(
                                    onClick = onTakeJob,
                                    enabled = !isFull && !isTaking,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    if (isTaking) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = SurfaceWhite
                                        )
                                    } else {
                                        Text(
                                            text = if (isFull) "Slots Full" else "Take a Job",
                                            style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Reward Hero Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = EmeraldPrimarySoft,
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reward per completion",
                                style = MaterialTheme.typography.labelMedium.copy(color = EmeraldPrimaryDark)
                            )
                            Text(
                                text = job.rewardAmount.formatTaka(),
                                style = MaterialTheme.typography.headlineLarge.copy(color = EmeraldPrimaryDark),
                                maxLines = 1
                            )
                        }
                        InfoPill(
                            text = "~${job.estimatedMinutes} min",
                            containerColor = SurfaceWhite,
                            contentColor = EmeraldPrimaryDark,
                            borderColor = EmeraldBorder,
                            icon = Icons.Rounded.Schedule
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatMiniBox(
                            label = "Total Slots",
                            value = job.maxSlots.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniBox(
                            label = "Taken",
                            value = job.takenCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniBox(
                            label = "Approved",
                            value = job.completedCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Title & Poster card
            KajKoriCard {
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarInitials(name = job.posterName, sizeDp = 40)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = job.posterName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (job.posterVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isPoster) "You posted this job" else "Escrow budget verified",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                SlotProgressBar(
                    taken = job.takenCount,
                    max = job.maxSlots,
                    completed = job.completedCount
                )
            }

            // Rejection reason banner if worker previously got rejected
            if (existingSubmission?.submissionStatus == SubmissionStatus.REJECTED &&
                existingSubmission.rejectionReason.isNotBlank()
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ErrorSoft,
                    border = BorderStroke(1.dp, ErrorBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Previous Proof Rejected",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = ErrorRed,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = existingSubmission.rejectionReason,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                            )
                        }
                    }
                }
            }

            // Instructions Card
            KajKoriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Step-by-Step Instructions",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = job.instructions,
                    style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary)
                )
            }

            // Proof Requirement Card
            KajKoriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AssignmentTurnedIn,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Required Proof (${job.requiredProofType.label})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = job.proofRequirement.ifBlank { job.requiredProofType.hint },
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "After taking this job, submit proof within 30 minutes to keep your slot.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatMiniBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, EmeraldBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
