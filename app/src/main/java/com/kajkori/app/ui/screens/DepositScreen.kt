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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kajkori.app.data.AppRemoteConfig
import com.kajkori.app.data.PaymentMethod
import com.kajkori.app.data.UserProfile
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.components.PaymentBrandBadge
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.BrandBlueDark
import com.kajkori.app.ui.theme.BrandBlueSoft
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
 * Dedicated Stitch-styled Deposit Funds screen with Admin-configured Send Money number.
 */
@Composable
fun DepositScreen(
    user: UserProfile,
    remoteConfig: AppRemoteConfig,
    onBack: () -> Unit,
    onSubmitDeposit: (PaymentMethod, String, Double, String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var method by remember { mutableStateOf(PaymentMethod.BKASH) }
    var amountText by remember { mutableStateOf("500") }
    var senderNumber by remember { mutableStateOf("") }
    var trxId by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val targetNumber = when (method) {
        PaymentMethod.BKASH -> remoteConfig.depositBkashNumber
        PaymentMethod.NAGAD -> remoteConfig.depositNagadNumber
        PaymentMethod.ROCKET -> remoteConfig.depositRocketNumber
    }.ifBlank { "01700000000" }

    val quickAmounts = listOf(100, 200, 500, 1000)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = CardBorder,
        focusedContainerColor = SurfaceWhite,
        unfocusedContainerColor = SurfaceWhite,
        cursorColor = EmeraldPrimary
    )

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
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Deposit Funds",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(shape = RoundedCornerShape(50), color = BrandBlueSoft) {
                            Text(
                                text = "BDT (৳)",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(color = BrandBlueDark)
                            )
                        }
                    }
                    HorizontalDivider(color = CardBorder)
                }
            }
        },
        bottomBar = {
            Surface(color = SurfaceWhite) {
                Column {
                    HorizontalDivider(color = CardBorder)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = {
                                val amount = amountText.toDoubleOrNull() ?: 0.0
                                when {
                                    amount < 50.0 -> error = "Minimum deposit is ৳50."
                                    senderNumber.length < 11 -> error = "Enter your valid 11-digit ${method.label} number."
                                    trxId.trim().length < 5 -> error = "Enter a valid Transaction ID (TrxID)."
                                    else -> {
                                        error = null
                                        onSubmitDeposit(method, senderNumber, amount, trxId.trim())
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text(
                                text = "Submit Deposit Request",
                                style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite)
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Current Balance", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                        Text(
                            text = user.availableBalance.formatTaka(),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum")
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = EmeraldPrimarySoft) {
                        Text(
                            text = "0% Deposit Fee",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimaryDark)
                        )
                    }
                }
            }

            // Payment Method Selector with bKash / Nagad / Rocket icons + Admin Number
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
                    Text("Select Payment Method", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaymentMethod.entries.forEach { pm ->
                            val selected = pm == method
                            Surface(
                                onClick = { method = pm; copied = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(50),
                                color = if (selected) EmeraldPrimary else SurfaceSubtle,
                                border = if (selected) null else BorderStroke(1.dp, CardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    PaymentBrandBadge(method = pm, sizeDp = 20)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = pm.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (selected) SurfaceWhite else TextSecondary
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Admin Send Money Number Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = BrandBlueSoft,
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Send Money (${method.label}) to:",
                                    style = MaterialTheme.typography.labelSmall.copy(color = BrandBlueDark)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = targetNumber,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = BrandBlueDark,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(targetNumber))
                                    copied = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy number",
                                    tint = BrandBlueDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    if (copied) {
                        Text(
                            text = "Number copied! Send Money and paste TrxID below.",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary)
                        )
                    }
                }
            }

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
                    Text("Deposit Amount (৳)", style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickAmounts.forEach { amt ->
                            val selected = amountText == amt.toString()
                            Surface(
                                onClick = { amountText = amt.toString(); error = null },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(50),
                                color = if (selected) EmeraldPrimarySoft else SurfaceSubtle,
                                border = BorderStroke(1.dp, if (selected) EmeraldPrimary else CardBorder)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "৳$amt",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (selected) EmeraldPrimaryDark else TextSecondary,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("Enter amount (min ৳50)", color = TextHint) },
                        leadingIcon = { Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors
                    )

                    Text("${method.label} Sender Number", style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary))
                    OutlinedTextField(
                        value = senderNumber,
                        onValueChange = { senderNumber = it.filter(Char::isDigit).take(11); error = null },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("01XXXXXXXXX", color = TextHint) },
                        leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = fieldColors
                    )

                    Text("Transaction ID (TrxID)", style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary))
                    OutlinedTextField(
                        value = trxId,
                        onValueChange = { trxId = it; error = null },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("e.g., BKS92A7K10", color = TextHint) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = TextMuted) },
                        colors = fieldColors
                    )
                }
            }

            if (error != null) {
                Text(
                    text = error!!,
                    style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed, fontWeight = FontWeight.Medium)
                )
            }
        }
    }
}
