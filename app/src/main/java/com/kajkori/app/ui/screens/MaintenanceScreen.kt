package com.kajkori.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kajkori.app.R
import com.kajkori.app.data.AppRemoteConfig
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.components.KajKoriMark
import com.kajkori.app.ui.theme.AmberDark
import com.kajkori.app.ui.theme.AmberSoft
import com.kajkori.app.ui.theme.AmberWarning
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

/**
 * Exact match to Stitch screen 13._maintenance.
 */
@Composable
fun MaintenanceScreen(
    config: AppRemoteConfig,
    userBalance: Double = 0.0,
    isChecking: Boolean,
    isPreview: Boolean = false,
    onCheckAgain: () -> Unit,
    onExitPreview: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        // Stitch Top Brand & Status Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KajKoriMark(sizeDp = 26)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kaj Kori",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = AmberSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AmberWarning)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = config.maintenanceEta.ifBlank { "Back in ~30 min" },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AmberDark,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.illus_maintenance),
                contentDescription = "Scheduled server upgrade and escrow protection",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(192.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = config.maintenanceTitle.ifBlank { "We'll be right back" },
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = config.maintenanceMessage,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Escrow & Balance Reassurance Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = EmeraldPrimarySoft,
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (userBalance > 0) {
                                    "Your ${userBalance.formatTaka()} balance is 100% safe"
                                } else {
                                    "Your balance & jobs are 100% safe"
                                },
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "All escrow funds & pending proofs remain protected.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = CardBorder)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Maintenance Window",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                        Text(
                            text = config.maintenanceEta.ifBlank { "Scheduled Upgrade" },
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextPrimary,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCheckAgain,
                enabled = !isChecking,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                if (isChecking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = SurfaceWhite
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Checking...", style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite))
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Check Again", style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite))
                }
            }
            if (isPreview && onExitPreview != null) {
                OutlinedButton(
                    onClick = onExitPreview,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text("Close Preview", style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary))
                }
            }
            Text(
                text = "No action needed from your side",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}
