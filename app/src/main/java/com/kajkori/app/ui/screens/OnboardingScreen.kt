package com.kajkori.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kajkori.app.R
import com.kajkori.app.ui.theme.BrandBlueSoft
import com.kajkori.app.ui.theme.BrandIndigoDeep
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimaryDark
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private data class SlideData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val previewTitle: String,
    val previewMeta: String,
    val previewPill: String,
    val useBlueAccent: Boolean = false
)

private val slides = listOf(
    SlideData(
        icon = Icons.Rounded.WorkOutline,
        title = "Pick Simple Jobs\n& Start Earning",
        subtitle = "Discover verified surveys, testing, data entry, and translation tasks with clear rewards.",
        previewTitle = "Student Study Survey",
        previewMeta = "64 / 100 slots · Screenshot proof",
        previewPill = "৳25"
    ),
    SlideData(
        icon = Icons.Rounded.AccountBalanceWallet,
        title = "Escrow Protected\nFast Payouts",
        subtitle = "Submit proof easily. Approved work credits your wallet instantly — rejections always explain why.",
        previewTitle = "Proof Approved",
        previewMeta = "Added directly to your wallet",
        previewPill = "+৳40",
        useBlueAccent = true
    ),
    SlideData(
        icon = Icons.Rounded.Shield,
        title = "One Device,\nOne Real Account",
        subtitle = "Google-only sign-in keeps the community fair and protects your balance automatically.",
        previewTitle = "Account Protected",
        previewMeta = "Auto-login linked to this device",
        previewPill = "Verified"
    )
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == slides.lastIndex

    // Pure white minimalist onboarding matching the user's reference design
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            // Top brand row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.kajkori_logo),
                    contentDescription = "Kaj Kori",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(46.dp)
                )
                if (!isLast) {
                    TextButton(onClick = onFinish) {
                        Text(text = "Skip", color = TextMuted, fontWeight = FontWeight.Medium)
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { idx ->
                val slide = slides[idx]
                val accent = if (slide.useBlueAccent) BrandIndigoDeep else EmeraldPrimary
                val soft = if (slide.useBlueAccent) BrandBlueSoft else EmeraldPrimarySoft
                val border = if (slide.useBlueAccent) CardBorder else EmeraldBorder

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Clean elevated preview card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceSubtle,
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(CircleShape)
                                    .background(soft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = slide.icon,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, border),
                                shadowElevation = 1.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = slide.previewTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = slide.previewMeta,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = soft
                                    ) {
                                        Text(
                                            text = slide.previewPill,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (slide.useBlueAccent) BrandIndigoDeep else EmeraldPrimaryDark,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = TextPrimary,
                            fontSize = 25.sp,
                            lineHeight = 32.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = slide.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom row: dots on left + circular green arrow (or Let's Get Started on last slide)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(slides.size) { i ->
                        val active = i == pagerState.currentPage
                        val w by animateDpAsState(if (active) 24.dp else 8.dp, label = "dot_w")
                        val c by animateColorAsState(if (active) EmeraldPrimary else CardBorder, label = "dot_c")
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(w)
                                .clip(CircleShape)
                                .background(c)
                        )
                    }
                }

                if (isLast) {
                    Button(
                        onClick = onFinish,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = "Let's Get Started",
                            style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite),
                            maxLines = 1
                        )
                    }
                } else {
                    FloatingActionButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        },
                        shape = CircleShape,
                        containerColor = EmeraldPrimary,
                        contentColor = SurfaceWhite,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Next"
                        )
                    }
                }
            }
        }
    }
}
