package com.kajkori.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kajkori.app.BuildConfig
import com.kajkori.app.R
import com.kajkori.app.data.AppRemoteConfig
import com.kajkori.app.ui.components.KajKoriMark
import com.kajkori.app.ui.theme.BrandBlueDark
import com.kajkori.app.ui.theme.BrandBlueSoft
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimaryDark
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

/**
 * Exact match to Stitch screen 14._update_app.
 */
@Composable
fun UpdateScreen(
    config: AppRemoteConfig,
    isPreview: Boolean = false,
    onDownloadNow: () -> Unit,
    onLater: () -> Unit
) {
    val isForce = config.forceUpdate && !isPreview
    val noteLines = config.releaseNotes
        .lines()
        .map { it.trim().trimStart('•', '-', '*').trim() }
        .filter { it.isNotBlank() }
        .ifEmpty {
            listOf(
                "Faster auto-compressed screenshot uploads on 3G/4G networks.",
                "Instant bKash & Nagad payout status notifications.",
                "Improved Bangla keyboard & form reliability."
            )
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        // Stitch Top Brand & Update Badge Header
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
                color = BrandBlueSoft
            ) {
                Text(
                    text = if (config.forceUpdate) "Required Update" else "Update Available",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall.copy(color = BrandBlueDark),
                    maxLines = 1
                )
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
                painter = painterResource(id = R.drawable.illus_update),
                contentDescription = "Kaj Kori app update illustration",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "New Version Available",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Stitch Version Comparison Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextMuted,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (config.latestVersionCode > BuildConfig.VERSION_CODE) {
                            "v${config.latestVersionName}"
                        } else {
                            "v${config.latestVersionName} (Patch #${config.hotUpdateId})"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = EmeraldPrimary,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Stitch What's New Release Notes Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "What's New in v${config.latestVersionName}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldPrimarySoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = EmeraldPrimaryDark,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Cloudflare R2",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimaryDark)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    noteLines.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (idx < noteLines.lastIndex) 8.dp else 0.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onDownloadNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download Update Now", style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite))
            }
            if (!isForce) {
                OutlinedButton(
                    onClick = onLater,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = if (isPreview) "Close Preview" else "Update Later",
                        style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary)
                    )
                }
            }
        }
    }
}
