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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.BrandBlueDark
import com.kajkori.app.ui.theme.BrandBlueSoft
import com.kajkori.app.ui.theme.BrandIndigoDeep
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

/**
 * Stitch-styled Terms of Service & Privacy Policy screen.
 */
@Composable
fun TermsPrivacyScreen(
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            Surface(color = SurfaceWhite) {
                Column(modifier = Modifier.statusBarsPadding()) {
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
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Legal & Privacy",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(shape = RoundedCornerShape(50), color = BrandBlueSoft) {
                            Text(
                                text = "Kaj Kori",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(color = BrandBlueDark)
                            )
                        }
                    }

                    // Stitch Segmented Pill Toggle
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50),
                            color = SurfaceSubtle,
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(4.dp),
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
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Terms of Service",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (selectedTab == 0) TextPrimary else TextMuted
                                            )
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
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Privacy Policy",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (selectedTab == 1) TextPrimary else TextMuted
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = CardBorder)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                LegalSectionCard(
                    icon = Icons.Rounded.PhonelinkLock,
                    iconBg = BrandBlueSoft,
                    iconTint = BrandIndigoDeep,
                    title = "1. One Account Per Device",
                    body = "To keep micro-job slots fair and prevent automated bots, Kaj Kori binds one verified Google account to each Android device. Attempting to bypass or create duplicate accounts may result in account suspension."
                )
                LegalSectionCard(
                    icon = Icons.Rounded.Lock,
                    iconBg = EmeraldPrimarySoft,
                    iconTint = EmeraldPrimary,
                    title = "2. Escrow & Task Rules",
                    body = "Job posters lock full reward funds in escrow before a task goes live. Workers must submit genuine proof within 30 minutes of taking a slot. Submitting fake, cropped, or duplicate screenshots violates platform policy."
                )
                LegalSectionCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconBg = EmeraldPrimarySoft,
                    iconTint = EmeraldPrimary,
                    title = "3. Deposits & Withdrawals",
                    body = "Minimum deposit and withdrawal is ৳50. Withdrawals via bKash, Nagad, or Rocket carry a 10% platform fee plus applicable Send Money charges. Admin reserves the right to verify suspicious transactions."
                )
                LegalSectionCard(
                    icon = Icons.Rounded.Gavel,
                    iconBg = BrandBlueSoft,
                    iconTint = BrandIndigoDeep,
                    title = "4. Fair Review & Appeals",
                    body = "Posters must provide a clear rejection reason when declining a proof so workers can fix and resubmit. Suspended accounts may contact support@kajkori.app for review."
                )
            } else {
                LegalSectionCard(
                    icon = Icons.Rounded.VerifiedUser,
                    iconBg = BrandBlueSoft,
                    iconTint = BrandIndigoDeep,
                    title = "1. Google Profile Information",
                    body = "We collect only your Google display name, email address, and profile photo to authenticate your account, display your verified identity, and process rewards."
                )
                LegalSectionCard(
                    icon = Icons.Rounded.PhonelinkLock,
                    iconBg = BrandBlueSoft,
                    iconTint = BrandIndigoDeep,
                    title = "2. Device Identifier",
                    body = "Your Android Device ID is stored securely in Firebase solely to enforce our single-device anti-fraud policy and enable seamless auto-login."
                )
                LegalSectionCard(
                    icon = Icons.Rounded.PrivacyTip,
                    iconBg = EmeraldPrimarySoft,
                    iconTint = EmeraldPrimary,
                    title = "3. Proof Screenshots & Media",
                    body = "Screenshots you upload as task proof are compressed on your device and stored in Cloudflare R2 object storage, visible only to the job poster and platform moderators."
                )
                LegalSectionCard(
                    icon = Icons.Rounded.Lock,
                    iconBg = EmeraldPrimarySoft,
                    iconTint = EmeraldPrimary,
                    title = "4. Data Protection",
                    body = "We never sell your personal data or mobile banking numbers to third parties. All communication with Firebase and Cloudflare R2 uses encrypted HTTPS."
                )
            }
            Text(
                text = "Last updated: December 2026 · Kaj Kori Bangladesh",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun LegalSectionCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    body: String
) {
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
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = body, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            }
        }
    }
}
