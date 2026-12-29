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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kajkori.app.data.JobCategory
import com.kajkori.app.data.JobDraft
import com.kajkori.app.data.ProofType
import com.kajkori.app.data.UserProfile
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.components.KajKoriCard
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimaryDark
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextHint
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

@Composable
fun PostJobScreen(
    user: UserProfile,
    isPosting: Boolean,
    onPostJob: (JobDraft) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(JobCategory.SURVEY) }
    var proofType by remember { mutableStateOf(ProofType.SCREENSHOT) }
    var instructions by remember { mutableStateOf("") }
    var proofRequirement by remember { mutableStateOf("") }
    var rewardText by remember { mutableStateOf("20") }
    var slotsText by remember { mutableStateOf("10") }
    var minutesText by remember { mutableStateOf("5") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val reward = rewardText.toDoubleOrNull() ?: 0.0
    val slots = slotsText.toIntOrNull() ?: 0
    val minutes = minutesText.toIntOrNull() ?: 5
    val totalEscrow = reward * slots
    val hasEnoughBalance = user.availableBalance >= totalEscrow

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = CardBorder,
        focusedContainerColor = AppBackground,
        unfocusedContainerColor = AppBackground,
        cursorColor = EmeraldPrimary
    )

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
                    text = "Post a Micro-Job",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Available balance: ${user.availableBalance.formatTaka()}",
                    style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimaryDark)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CardBorder)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KajKoriCard {
                Text(text = "Job Title", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("e.g., Fill 2-minute student survey", color = TextHint) },
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "Category", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(JobCategory.entries.filter { it != JobCategory.ALL }) { item ->
                        val selected = item == category
                        FilterChip(
                            selected = selected,
                            onClick = { category = item },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (selected) SurfaceWhite else TextSecondary
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                containerColor = SurfaceSubtle
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "Proof Type", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProofType.entries.forEach { pt ->
                        val selected = pt == proofType
                        FilterChip(
                            selected = selected,
                            onClick = { proofType = pt },
                            modifier = Modifier.weight(1f),
                            label = {
                                Text(
                                    text = pt.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (selected) SurfaceWhite else TextSecondary
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                containerColor = SurfaceSubtle
                            )
                        )
                    }
                }
            }

            KajKoriCard {
                Text(text = "Instructions for Workers", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it; validationError = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = RoundedCornerShape(14.dp),
                    placeholder = {
                        Text("Write clear step-by-step instructions...", color = TextHint)
                    },
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Required Proof Description", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = proofRequirement,
                    onValueChange = { proofRequirement = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text(proofType.hint, color = TextHint) },
                    colors = fieldColors
                )
            }

            KajKoriCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Reward (৳)", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = rewardText,
                            onValueChange = { rewardText = it.filter { c -> c.isDigit() || c == '.' } },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Max Workers", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = slotsText,
                            onValueChange = { slotsText = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )
                    }
                    Column(modifier = Modifier.weight(0.8f)) {
                        Text(text = "Minutes", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = minutesText,
                            onValueChange = { minutesText = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )
                    }
                }
            }

            // Live Escrow Summary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = EmeraldPrimarySoft,
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = EmeraldPrimaryDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Escrow Budget",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = EmeraldPrimaryDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "${reward.formatTaka()} × $slots workers",
                                style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimaryDark)
                            )
                        }
                    }
                    Text(
                        text = totalEscrow.formatTaka(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = if (hasEnoughBalance) EmeraldPrimaryDark else ErrorRed
                        ),
                        maxLines = 1
                    )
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
                        reward < 5.0 ->
                            validationError = "Minimum reward per worker is ৳5."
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
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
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
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
