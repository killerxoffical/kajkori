package com.kajkori.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.kajkori.app.data.JobItem
import com.kajkori.app.data.Submission
import com.kajkori.app.data.SubmissionStatus
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.components.EmptyStateCard
import com.kajkori.app.ui.components.SubmissionStatusBadge
import com.kajkori.app.ui.components.UserAvatar
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.ErrorDark
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.ErrorSoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextHint
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

/**
 * Exact match to Stitch screen 10._review_proofs.
 */
@Composable
fun ReviewProofsScreen(
    job: JobItem,
    submissions: List<Submission>,
    isLoading: Boolean,
    isProcessing: Boolean,
    onBack: () -> Unit,
    onApprove: (Submission) -> Unit,
    onReject: (Submission, String) -> Unit
) {
    var rejectingTarget by remember { mutableStateOf<Submission?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    var rejectError by remember { mutableStateOf<String?>(null) }
    var zoomImageUrl by remember { mutableStateOf<String?>(null) }

    val pendingCount = submissions.count { it.submissionStatus == SubmissionStatus.SUBMITTED }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            Surface(color = SurfaceWhite) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = SurfaceSubtle,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = job.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (pendingCount > 0) {
                                    "$pendingCount submissions awaiting review"
                                } else {
                                    "${submissions.size} total submissions"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Normal,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1
                            )
                        }
                    }
                    HorizontalDivider(color = CardBorder)
                }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (submissions.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.FactCheck,
                            title = "No proofs submitted yet",
                            subtitle = "Once workers take this job and upload proof, you can approve or reject them here."
                        )
                    }
                } else {
                    items(submissions, key = { it.submissionId }) { sub ->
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
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(name = sub.workerName, sizeDp = 36)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sub.workerName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = sub.workerEmail,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextMuted,
                                                fontWeight = FontWeight.Normal
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SubmissionStatusBadge(status = sub.submissionStatus)
                                }

                                // Light Gray Submitted Proof Preview Box
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceSubtle,
                                    border = BorderStroke(1.dp, CardBorder)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (sub.proofImageUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = sub.proofImageUrl,
                                                contentDescription = "Worker submitted proof screenshot",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(150.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { zoomImageUrl = sub.proofImageUrl }
                                            )
                                        }
                                        if (sub.proofLink.isNotBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Link,
                                                    contentDescription = null,
                                                    tint = EmeraldPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = sub.proofLink,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = EmeraldPrimary
                                                    ),
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (sub.proofText.isNotBlank()) {
                                            Text(
                                                text = "\"${sub.proofText}\"",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextSecondary
                                                )
                                            )
                                        }
                                    }
                                }

                                if (sub.submissionStatus == SubmissionStatus.REJECTED &&
                                    sub.rejectionReason.isNotBlank()
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        color = ErrorSoft,
                                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.25f))
                                    ) {
                                        Text(
                                            text = "Rejected reason: ${sub.rejectionReason}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorDark),
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                if (sub.submissionStatus == SubmissionStatus.SUBMITTED) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                rejectingTarget = sub
                                                rejectReason = ""
                                                rejectError = null
                                            },
                                            enabled = !isProcessing,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ErrorRed)
                                        ) {
                                            Text(
                                                text = "Reject",
                                                style = MaterialTheme.typography.labelLarge.copy(color = ErrorRed),
                                                maxLines = 1
                                            )
                                        }
                                        Button(
                                            onClick = { onApprove(sub) },
                                            enabled = !isProcessing,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                        ) {
                                            Text(
                                                text = "Approve ${sub.rewardAmount.formatTaka()}",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = SurfaceWhite,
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
                }
            }
        }
    }

    // Stitch Reject Proof Modal
    if (rejectingTarget != null) {
        Dialog(
            onDismissRequest = { rejectingTarget = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reject Proof",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ErrorSoft
                        ) {
                            Text(
                                text = "Reason Required",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(color = ErrorDark)
                            )
                        }
                    }

                    Text(
                        text = "Explain clearly why this submission is rejected so ${rejectingTarget!!.workerName} can fix it:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it; rejectError = null },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodySmall,
                        placeholder = {
                            Text(
                                text = "e.g. Restaurant name is not visible in the screenshot...",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextHint)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ErrorRed,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    if (rejectError != null) {
                        Text(
                            text = rejectError!!,
                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { rejectingTarget = null },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Text(
                                text = "Cancel",
                                style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
                            )
                        }
                        Button(
                            onClick = {
                                if (rejectReason.trim().length < 4) {
                                    rejectError = "Please enter a clear reason (min 4 characters)."
                                } else {
                                    val target = rejectingTarget!!
                                    rejectingTarget = null
                                    onReject(target, rejectReason.trim())
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                        ) {
                            Text(
                                text = "Confirm Reject",
                                style = MaterialTheme.typography.labelMedium.copy(color = SurfaceWhite)
                            )
                        }
                    }
                }
            }
        }
    }

    if (zoomImageUrl != null) {
        Dialog(
            onDismissRequest = { zoomImageUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TextPrimary.copy(alpha = 0.85f))
                    .clickable { zoomImageUrl = null }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = zoomImageUrl,
                    contentDescription = "Full screenshot proof",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }
    }
}
