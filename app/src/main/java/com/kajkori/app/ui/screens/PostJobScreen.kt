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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kajkori.app.data.JobCategory
import com.kajkori.app.data.JobDraft
import com.kajkori.app.data.ProofType
import com.kajkori.app.data.UserProfile
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimaryDark
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextHint
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

/**
 * Exact match to Stitch screen 9._post_a_job.
 */
@Composable
fun PostJobScreen(
    user: UserProfile,
    isPosting: Boolean,
    onPostJob: (JobDraft) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(JobCategory.DATA_ENTRY) }
    var proofType by remember { mutableStateOf(ProofType.SCREENSHOT) }
    var instructions by remember { mutableStateOf("") }
    var proofRequirement by remember { mutableStateOf("") }
    var rewardText by remember { mutableStateOf("20") }
    var slotsText by remember { mutableStateOf("20") }
    var minutesText by remember { mutableStateOf("4") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val reward = rewardText.toDoubleOrNull() ?: 0.0
    val slots = slotsText.toIntOrNull() ?: 0
    val minutes = minutesText.toIntOrNull() ?: 5
    val totalEscrow = reward * slots
    val hasEnoughBalance = user.availableBalance >= totalEscrow

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = CardBorder,
        focusedContainerColor = SurfaceWhite,
        unfocusedContainerColor = SurfaceWhite,
        cursorColor = EmeraldPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Stitch Top Header: "Post a Job" + mint pill "Balance: ৳640"
        Surface(color = SurfaceWhite) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Post a Job",
                    style = MaterialTheme.typography.headlineMedium
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldPrimarySoft
                ) {
                    Text(
                        text = "Balance: ${user.availableBalance.formatTaka()}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = EmeraldPrimaryDark,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                }
            }
        }
        HorizontalDivider(color = CardBorder)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Job Title, Category, Proof Type
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Job Title",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it; validationError = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            placeholder = {
                                Text("e.g., Verify 5 Restaurant Menu Prices in Banani", color = TextHint)
                            },
                            colors = fieldColors
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(JobCategory.entries.filter { it != JobCategory.ALL }) { item ->
                                val selected = item == category
                                Surface(
                                    onClick = { category = item },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) EmeraldPrimary else SurfaceSubtle,
                                    border = if (selected) null else BorderStroke(1.dp, CardBorder)
                                ) {
                                    Text(
                                        text = item.label,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (selected) SurfaceWhite else TextSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Proof Type",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProofType.entries.forEach { pt ->
                                val selected = pt == proofType
                                val shortLabel = when (pt) {
                                    ProofType.SCREENSHOT -> "Screenshot"
                                    ProofType.LINK -> "Link"
                                    ProofType.TEXT -> "Text"
                                }
                                Surface(
                                    onClick = { proofType = pt },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) EmeraldPrimarySoft else SurfaceSubtle,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) EmeraldPrimary else CardBorder
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = shortLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (selected) EmeraldPrimaryDark else TextSecondary,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Card 2: Instructions & Required Proof
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Step-by-Step Instructions",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
                        )
                        OutlinedTextField(
                            value = instructions,
                            onValueChange = { instructions = it; validationError = null },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            placeholder = {
                                Text("1. Open the app or link...\n2. Complete the task...", color = TextHint)
                            },
                            colors = fieldColors
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Required Proof Description",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
                        )
                        OutlinedTextField(
                            value = proofRequirement,
                            onValueChange = { proofRequirement = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            placeholder = { Text(proofType.hint, color = TextHint) },
                            colors = fieldColors
                        )
                    }
                }
            }

            // Card 3: 3-Column Budget & Time Row
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Reward (৳)",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                            maxLines = 1
                        )
                        OutlinedTextField(
                            value = rewardText,
                            onValueChange = { rewardText = it.filter { c -> c.isDigit() || c == '.' } },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Max Workers",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                            maxLines = 1
                        )
                        OutlinedTextField(
                            value = slotsText,
                            onValueChange = { slotsText = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Est. Minutes",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                            maxLines = 1
                        )
                        OutlinedTextField(
                            value = minutesText,
                            onValueChange = { minutesText = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors
                        )
                    }
                }
            }

            // Highlighted Escrow Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = EmeraldPrimarySoft,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Escrow Summary",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimaryDark)
                        )
                        Text(
                            text = "${reward.formatTaka()} × $slots Workers",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = EmeraldPrimaryDark,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Total Escrow Locked",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimaryDark),
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = totalEscrow.formatTaka(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = if (hasEnoughBalance) EmeraldPrimaryDark else ErrorRed,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = ErrorRed,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Button(
                onClick = {
                    when {
                        title.trim().length < 6 ->
                            validationError = "Job title must be at least 6 characters."
                        instructions.trim().length < 15 ->
                            validationError = "Please write clearer instructions (min 15 characters)."
                        reward < 0.5 ->
                            validationError = "Minimum reward per worker is ৳0.5."
                        slots < 1 ->
                            validationError = "At least 1 worker slot is required."
                        !hasEnoughBalance ->
                            validationError = "Insufficient balance. Need ${totalEscrow.formatTaka()}."
                        else -> {
                            validationError = null
                            onPostJob(
                                JobDraft(
                                    title = title.trim(),
                                    category = category,
                                    proofType = proofType,
                                    instructions = instructions.trim(),
                                    proofRequirement = proofRequirement.trim().ifBlank { proofType.hint },
                                    rewardAmount = reward,
                                    maxSlots = slots,
                                    estimatedMinutes = minutes.coerceAtLeast(1)
                                )
                            )
                        }
                    }
                },
                enabled = !isPosting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                if (isPosting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = SurfaceWhite
                    )
                } else {
                    Text(
                        text = "Publish Job & Lock Escrow",
                        style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite),
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
