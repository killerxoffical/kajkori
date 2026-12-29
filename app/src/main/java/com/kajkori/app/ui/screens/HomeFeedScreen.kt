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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kajkori.app.data.JobCategory
import com.kajkori.app.data.JobItem
import com.kajkori.app.data.UserProfile
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.components.EmptyStateCard
import com.kajkori.app.ui.components.KajKoriMark
import com.kajkori.app.ui.components.RewardBadge
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.BrandIndigoDeep
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimaryBright
import com.kajkori.app.ui.theme.EmeraldPrimaryDark
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

/**
 * Exact match to Stitch screen 5._home_job_feed.
 */
@Composable
fun HomeFeedScreen(
    user: UserProfile,
    jobs: List<JobItem>,
    remoteConfig: com.kajkori.app.data.AppRemoteConfig,
    selectedCategory: JobCategory,
    searchQuery: String,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    hasMore: Boolean,
    refreshCooldownSeconds: Int,
    onCategorySelect: (JobCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onJobClick: (JobItem) -> Unit,
    onWalletClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Stitch Top Header: K-check mark + Kaj Kori / Hi, Name + wallet pill + circular refresh
        Surface(color = SurfaceWhite) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KajKoriMark(sizeDp = 30)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kaj Kori",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Hi, ${user.name.substringBefore(" ")}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Normal
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onWalletClick),
                    shape = RoundedCornerShape(50),
                    color = EmeraldPrimarySoft,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = user.availableBalance.formatTaka(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = EmeraldPrimaryDark,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onRefresh,
                    enabled = refreshCooldownSeconds == 0 && !isLoading,
                    shape = CircleShape,
                    color = SurfaceSubtle,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (refreshCooldownSeconds > 0) {
                            Text(
                                text = "${refreshCooldownSeconds}s",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = CardBorder)

        if (isLoading && jobs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Stitch Pill Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        placeholder = {
                            Text(
                                text = "Search micro-jobs, surveys, testing...",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = CardBorder,
                            focusedContainerColor = SurfaceWhite,
                            unfocusedContainerColor = SurfaceSubtle,
                            cursorColor = EmeraldPrimary
                        )
                    )
                }

                // Stitch Pill Category Chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(JobCategory.entries) { cat ->
                            val selected = cat == selectedCategory
                            Surface(
                                onClick = { onCategorySelect(cat) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) EmeraldPrimary else SurfaceSubtle,
                                border = if (selected) null else BorderStroke(1.dp, CardBorder)
                            ) {
                                Text(
                                    text = cat.label,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(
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

                // Admin Promotional Banner (if enabled)
                if (remoteConfig.promoBannerEnabled &&
                    (remoteConfig.promoBannerImageUrl.isNotBlank() || remoteConfig.promoBannerTitle.isNotBlank())
                ) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = remoteConfig.promoBannerActionUrl.isNotBlank()) {
                                    runCatching {
                                        val i = android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse(remoteConfig.promoBannerActionUrl)
                                        )
                                        context.startActivity(i)
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = EmeraldPrimarySoft,
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Column {
                                if (remoteConfig.promoBannerImageUrl.isNotBlank()) {
                                    coil.compose.AsyncImage(
                                        model = remoteConfig.promoBannerImageUrl,
                                        contentDescription = remoteConfig.promoBannerTitle.ifBlank { "Promotional Banner" },
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(118.dp)
                                    )
                                }
                                if (remoteConfig.promoBannerTitle.isNotBlank() || remoteConfig.promoBannerSubtitle.isNotBlank()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        if (remoteConfig.promoBannerTitle.isNotBlank()) {
                                            Text(
                                                text = remoteConfig.promoBannerTitle,
                                                style = MaterialTheme.typography.titleSmall.copy(color = EmeraldPrimaryDark)
                                            )
                                        }
                                        if (remoteConfig.promoBannerSubtitle.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = remoteConfig.promoBannerSubtitle,
                                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Stitch Compact Summary Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceSubtle,
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "${user.approvalRate}% approval rate · ${user.jobsCompleted} tasks done · ${jobs.size} live jobs",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = TextPrimary,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SummaryPillButton(
                                    label = "All Jobs",
                                    onClick = { onCategorySelect(JobCategory.ALL) }
                                )
                                SummaryPillButton(
                                    label = "Surveys",
                                    onClick = { onCategorySelect(JobCategory.SURVEY) }
                                )
                                SummaryPillButton(
                                    label = "Wallet",
                                    onClick = onWalletClick
                                )
                            }
                        }
                    }
                }

                if (jobs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.WorkOutline,
                            title = "No matching jobs right now",
                            subtitle = "Try another category or refresh in a moment.",
                            actionLabel = "Show All Jobs",
                            onAction = {
                                onSearchChange("")
                                onCategorySelect(JobCategory.ALL)
                            }
                        )
                    }
                } else {
                    items(jobs, key = { it.jobId }) { job ->
                        StitchJobFeedCard(job = job, onClick = { onJobClick(job) })
                    }

                    if (hasMore) {
                        item {
                            OutlinedButton(
                                onClick = onLoadMore,
                                enabled = !isLoadingMore,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                if (isLoadingMore) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = EmeraldPrimary
                                    )
                                } else {
                                    Text("Load More Jobs", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(6.dp)) }
            }
        }
    }
}

@Composable
private fun SummaryPillButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun StitchJobFeedCard(
    job: JobItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = job.posterName,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (job.posterVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified",
                                tint = BrandIndigoDeep,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                RewardBadge(amount = job.rewardAmount)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(50), color = SurfaceSubtle) {
                    Text(
                        text = job.requiredProofType.label.substringBefore(" "),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                        maxLines = 1
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = SurfaceSubtle) {
                    Text(
                        text = "~${job.estimatedMinutes}m",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { job.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = EmeraldPrimaryBright,
                trackColor = SurfaceSubtle,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${job.takenCount} / ${job.maxSlots} taken · ${job.completedCount} done · ${job.remainingSlots} left",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
