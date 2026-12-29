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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kajkori.app.BuildConfig
import com.kajkori.app.data.UserProfile
import com.kajkori.app.ui.components.UserAvatar
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.BrandBlueDark
import com.kajkori.app.ui.theme.BrandBlueSoft
import com.kajkori.app.ui.theme.BrandIndigoDeep
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimaryDark
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.ErrorDark
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.ErrorSoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

/**
 * Exact match to Stitch screen 12._profile.
 */
@Composable
fun ProfileScreen(
    user: UserProfile,
    isLiveFirebase: Boolean,
    onPreviewMaintenance: () -> Unit,
    onPreviewUpdate: () -> Unit,
    onPreviewSuspended: () -> Unit,
    onSignOut: () -> Unit
) {
    var showSignOutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Stitch Top Bar with blue Verified pill
        Surface(color = SurfaceWhite) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineMedium
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BrandBlueSoft
                ) {
                    Text(
                        text = "Verified",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(color = BrandBlueDark)
                    )
                }
            }
        }
        HorizontalDivider(color = CardBorder)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stitch Profile Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(
                        name = user.name,
                        photoUrl = user.photoUrl,
                        sizeDp = 64
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified",
                                tint = BrandIndigoDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BrandBlueSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = BrandBlueDark,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Google Account Verified",
                                    style = MaterialTheme.typography.labelSmall.copy(color = BrandBlueDark),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Stitch 3-Column Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceSubtle,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = user.jobsCompleted.toString(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = TextPrimary,
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceSubtle,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = user.jobsPosted.toString(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = TextPrimary,
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Text(
                            text = "Posted",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldPrimarySoft,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${user.approvalRate}%",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = EmeraldPrimary,
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Text(
                            text = "Approval",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimaryDark),
                            maxLines = 1
                        )
                    }
                }
            }

            // Stitch Single-Device Binding Active Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BrandBlueSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhonelinkLock,
                            contentDescription = null,
                            tint = BrandIndigoDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Single-Device Binding Active",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Your Kaj Kori account is locked to this Android device to protect your earnings and prevent duplicate accounts.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }
            }

            // Preview controls for Maintenance / Update / Ban Stitch screens
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "System Screen Previews (${if (isLiveFirebase) "Live Firebase" else "Demo"})",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPreviewMaintenance,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite)
                        ) {
                            Text("Maint.", style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onPreviewUpdate,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite)
                        ) {
                            Text("Update", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onPreviewSuspended,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite)
                        ) {
                            Text("Ban UI", style = MaterialTheme.typography.labelSmall.copy(color = ErrorRed), maxLines = 1)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Stitch Soft-Red Outlined Sign Out Button
            OutlinedButton(
                onClick = { showSignOutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f)),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = ErrorSoft)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = ErrorDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out",
                    style = MaterialTheme.typography.labelLarge.copy(color = ErrorDark)
                )
            }
            Text(
                text = "Kaj Kori Android · v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Sign Out?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Your device will stay linked to ${user.email}. Other Google accounts cannot be used on this phone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Sign Out", color = SurfaceWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = TextPrimary)
                }
            }
        )
    }
}
