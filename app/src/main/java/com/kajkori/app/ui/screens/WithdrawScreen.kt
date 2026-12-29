package com.kajkori.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kajkori.app.data.PaymentMethod
import com.kajkori.app.data.UserProfile
import com.kajkori.app.data.formatTaka
import com.kajkori.app.ui.components.PaymentBrandBadge
import com.kajkori.app.ui.theme.AppBackground
import com.kajkori.app.ui.theme.CardBorder
import com.kajkori.app.ui.theme.EmeraldPrimary
import com.kajkori.app.ui.theme.EmeraldPrimaryDark
import com.kajkori.app.ui.theme.EmeraldPrimarySoft
import com.kajkori.app.ui.theme.ErrorDark
import com.kajkori.app.ui.theme.ErrorRed
import com.kajkori.app.ui.theme.ErrorSoft
import com.kajkori.app.ui.theme.SurfaceSubtle
import com.kajkori.app.ui.theme.SurfaceWhite
import com.kajkori.app.ui.theme.TextHint
import com.kajkori.app.ui.theme.TextMuted
import com.kajkori.app.ui.theme.TextPrimary
import com.kajkori.app.ui.theme.TextSecondary

/**
 * Dedicated Stitch-styled Withdraw Funds screen with 10% fee + Send Money charge breakdown.
 */
@Composable
fun WithdrawScreen(
    user: UserProfile,
    initialMethod: PaymentMethod = PaymentMethod.BKASH,
    onBack: () -> Unit,
    onSubmitWithdraw: (PaymentMethod, String, Double) -> Unit
) {
    var method by remember { mutableStateOf(initialMethod) }
    var amountText by remember { mutableStateOf("") }
    var receiverNumber by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val feeAmount = amount * 0.10
    val netReceive = (amount - feeAmount).coerceAtLeast(0.0)
    val isAllowed = user.withdrawEnabled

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
                            text = "Withdraw Funds",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(shape = RoundedCornerShape(50), color = EmeraldPrimarySoft) {
                            Text(
                                text = "Avail: ${user.availableBalance.formatTaka()}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldPrimaryDark,
                                    fontFeatureSettings = "tnum"
                                )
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
                                when {
                                    !isAllowed -> error = "Withdrawals are disabled for your account."
                                    amount < 50.0 -> error = "Minimum withdrawal is ৳50."
                                    amount > user.availableBalance -> error = "Amount exceeds your available balance."
                                    receiverNumber.length < 11 -> error = "Enter a valid 11-digit ${method.label} number."
                                    else -> {
                                        error = null
                                        onSubmitWithdraw(method, receiverNumber, amount)
                                    }
                                }
                            },
                            enabled = isAllowed,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text(
                                text = if (!isAllowed) {
                                    "Withdrawals Disabled"
                                } else if (amount >= 50.0) {
                                    "Confirm Withdraw ${amount.formatTaka()}"
                                } else {
                                    "Confirm Withdraw"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = SurfaceWhite,
                                    fontFeatureSettings = "tnum"
                                )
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
            if (!isAllowed) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ErrorSoft,
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = ErrorDark, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Withdrawals are currently turned off for your account by Admin.",
                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorDark, fontWeight = FontWeight.Medium)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = EmeraldPrimarySoft,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Withdrawable Balance",
                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimaryDark)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = user.availableBalance.formatTaka(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = EmeraldPrimaryDark,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Minimum ৳50 · 10% fee + Send Money charge applies",
                        style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimaryDark)
                    )
                }
            }

            // Payout Method Selector with bKash / Nagad / Rocket icons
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
                    Text("Payout Method", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaymentMethod.entries.forEach { pm ->
                            val selected = pm == method
                            Surface(
                                onClick = { method = pm },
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
                    Text("Amount (৳)", style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("50" to 50.0, "100" to 100.0, "300" to 300.0, "Max" to user.availableBalance).forEach { (label, valAmt) ->
                            val strVal = if (valAmt % 1.0 == 0.0) valAmt.toInt().toString() else valAmt.toString()
                            val selected = amountText == strVal && valAmt > 0
                            Surface(
                                onClick = {
                                    if (valAmt > 0) {
                                        amountText = strVal
                                        error = null
                                    }
                                },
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
                                        text = if (label == "Max") "Max" else "৳$label",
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
                        leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors
                    )

                    Text("${method.label} Personal Number", style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary))
                    OutlinedTextField(
                        value = receiverNumber,
                        onValueChange = { receiverNumber = it.filter(Char::isDigit).take(11); error = null },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("01XXXXXXXXX", color = TextHint) },
                        leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = fieldColors
                    )
                }
            }

            // 10% Fee + Send Money Charge Breakdown Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Withdraw Fee (10%)", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                        Text(
                            text = "-${feeAmount.formatTaka()}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ErrorRed,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Send Money Charge", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                        Text("Deducted on payout", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    }
                    HorizontalDivider(color = CardBorder)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Estimated You Receive", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = netReceive.formatTaka(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = EmeraldPrimaryDark,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Text(
                        text = "10% ফি ও Send Money চার্জ বাদে বাকি টাকা আপনার ${method.label} নম্বরে পাঠানো হবে।",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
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
