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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.kajkori.app.ui.components.AvatarInitials
import com.kajkori.app.ui.components.EmptyStateCard
import com.kajkori.app.ui.components.KajKoriCard
import com.kajkori.app.ui.components.SubmissionStatusBadge
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.ErrorBorder
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.ErrorSoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextHint
import com.kajkori.app.ui.theme.TextPrimary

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Review Proofs",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        Text(
                            text = job.title,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        KajKoriCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarInitials(name = sub.workerName, sizeDp = 38)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sub.workerName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = sub.workerEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                SubmissionStatusBadge(status = sub.submissionStatus)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceSubtle,
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Submitted Proof (${sub.requiredProofType.label})",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    if (sub.proofText.isNotBlank()) {
                                        Text(
                                            text = sub.proofText,
                                            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                                        )
                                    }
                                    if (sub.proofLink.isNotBlank()) {
                                        Text(
                                            text = "Link: ${sub.proofLink}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimary)
                                        )
                                    }
                                    if (sub.proofImageUrl.isNotBlank()) {
                                        Text(
                                            text = "Screenshot attached (verified)",
                                            style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimary)
                                        )
                                    }
                                }
                            }

                            if (sub.submissionStatus == SubmissionStatus.REJECTED &&
                                sub.rejectionReason.isNotBlank()
                            ) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = ErrorSoft,
                                    border = BorderStroke(1.dp, ErrorBorder)
                                ) {
                                    Text(
                                        text = "Rejected reason: ${sub.rejectionReason}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (sub.submissionStatus == SubmissionStatus.SUBMITTED) {
                                Spacer(modifier = Modifier.height(12.dp))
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
                                        border = BorderStroke(1.dp, ErrorBorder)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = ErrorRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Reject", color = ErrorRed, maxLines = 1)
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
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = SurfaceWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Approve ${sub.rewardAmount.formatTaka()}",
                                            color = SurfaceWhite,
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

    if (rejectingTarget != null) {
        AlertDialog(
            onDismissRequest = { rejectingTarget = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Reject Proof",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column {
                    Text(
                        text = "Explain clearly why this proof was rejected. ${rejectingTarget!!.workerName} will see this message.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it; rejectError = null },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        shape = RoundedCornerShape(12.dp),
                        placeholder = {
                            Text("e.g., Screenshot is cropped or missing confirmation code.", color = TextHint)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ErrorRed,
                            unfocusedBorderColor = CardBorder
                        )
                    )
                    if (rejectError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = rejectError!!,
                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                        )
                    }
                }
            },
            confirmButton = {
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
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "Confirm Reject", color = SurfaceWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectingTarget = null }) {
                    Text(text = "Cancel", color = TextPrimary)
                }
            }
        )
    }
}
