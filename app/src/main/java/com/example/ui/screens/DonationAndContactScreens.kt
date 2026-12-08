package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.LocalSQuranColors
import com.example.ui.theme.QuranDeepBlue
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DonationScreen(
    onBack: () -> Unit,
    onProceedToCheckout: (method: String, amountGhs: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extra = LocalSQuranColors.current

    val methods = listOf(
        "MTN Mobile Money",
        "Vodafone Cash / Telecel Cash",
        "AirtelTigo Money",
        "Visa",
        "Mastercard"
    )
    val presetAmounts = listOf("10", "20", "50", "100")

    var selectedMethod by remember { mutableStateOf(methods.first()) }
    var selectedPreset by remember { mutableStateOf("20") }
    var customAmount by remember { mutableStateOf("") }
    var isOtherSelected by remember { mutableStateOf(false) }

    val effectiveAmount = if (isOtherSelected) customAmount.trim() else selectedPreset

    Scaffold(
        modifier = modifier.testTag("donation_screen"),
        topBar = {
            TopAppBar(
                title = { Text("Support SQuranTwi") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Islamic Hero Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = QuranDeepBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolunteerActivism,
                        contentDescription = null,
                        tint = Color(0xFFF6E3A6),
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Support the SQuranTwi Project",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Support the SQuranTwi project. Your generous contribution helps us continue making Quran translations and audio resources accessible to more people.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Mobile Money Direct Numbers Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = extra.emeraldContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Mobile Money Numbers",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = extra.emerald
                    )
                    Text(
                        text = "Account Name: ISHAQ SANAULLAH FRIMPONG",
                        style = MaterialTheme.typography.labelLarge,
                        color = extra.textPrimary
                    )

                    MoMoNumberRow(
                        number = "0547915212",
                        tagSuffix = "1",
                        onCopy = { copyToClipboard(context, "0547915212") }
                    )
                    MoMoNumberRow(
                        number = "0530205925",
                        tagSuffix = "2",
                        onCopy = { copyToClipboard(context, "0530205925") }
                    )
                }
            }

            // Payment Method Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select Donation Method",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    methods.forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (method == "Visa" || method == "Mastercard") {
                                        Icons.Filled.CreditCard
                                    } else Icons.Filled.PhoneAndroid,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(method) },
                            modifier = Modifier.testTag("method_chip_${method.lowercase().replace(" ", "_").replace("/", "_")}")
                        )
                    }
                }
            }

            // Donation Amount Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Donation Amount (Ghana Cedis)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetAmounts.forEach { amt ->
                        FilterChip(
                            selected = !isOtherSelected && selectedPreset == amt,
                            onClick = {
                                isOtherSelected = false
                                selectedPreset = amt
                            },
                            label = { Text("GH₵$amt") },
                            modifier = Modifier.testTag("amount_chip_$amt")
                        )
                    }
                    FilterChip(
                        selected = isOtherSelected,
                        onClick = { isOtherSelected = true },
                        label = { Text("Other amount") },
                        modifier = Modifier.testTag("amount_chip_other")
                    )
                }

                if (isOtherSelected) {
                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { input ->
                            customAmount = input.filter { it.isDigit() || it == '.' }
                        },
                        label = { Text("Enter amount in GH₵") },
                        prefix = { Text("GH₵ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_amount_input")
                    )
                }
            }

            val validAmount = effectiveAmount.toDoubleOrNull()?.let { it > 0.0 } == true
            Button(
                onClick = { onProceedToCheckout(selectedMethod, effectiveAmount) },
                enabled = validAmount,
                colors = ButtonDefaults.buttonColors(containerColor = extra.emerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("proceed_donation_checkout_button")
            ) {
                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (validAmount) "Continue to Checkout (GH₵$effectiveAmount)" else "Enter Valid Amount",
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Donations are completely optional. All Quran recitations and Twi audio features remain 100% accessible offline.",
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MoMoNumberRow(
    number: String,
    tagSuffix: String,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = onCopy,
                modifier = Modifier.testTag("copy_momo_button_$tagSuffix")
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("COPY NUMBER")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationCheckoutScreen(
    method: String,
    amountGhs: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extra = LocalSQuranColors.current
    val isOnline = remember(context) { isInternetAvailable(context) }

    Scaffold(
        modifier = modifier.testTag("donation_checkout_screen"),
        topBar = {
            TopAppBar(
                title = { Text("Payment Checkout") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Donation Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    HorizontalDivider(color = extra.divider)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Method", color = extra.textSecondary)
                        Text(method, fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Amount", color = extra.textSecondary)
                        Text("GH₵ $amountGhs", fontWeight = FontWeight.Bold, color = extra.emerald)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Recipient", color = extra.textSecondary)
                        Text("ISHAQ SANAULLAH FRIMPONG", fontWeight = FontWeight.Medium)
                    }
                }
            }

            // External Hosted Payment Gateway (Paystack / Hubtel)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Secure External Hosted Checkout",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "SQuranTwi never stores card numbers, MoMo PINs, or payment credentials inside the app. Online card (Visa/Mastercard) and gateway MoMo payments open in your device's encrypted browser via Paystack/Hubtel and are verified directly by the payment provider.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textSecondary
                    )

                    if (!isOnline) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = "You are currently offline. Connect to the internet to open hosted checkout, or use the manual Mobile Money instructions below.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val checkoutUri = Uri.parse(BuildConfig.DONATION_CHECKOUT_BASE_URL)
                                .buildUpon()
                                .appendQueryParameter("amount", amountGhs)
                                .appendQueryParameter("method", method)
                                .build()
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, checkoutUri))
                            }.onFailure {
                                Toast.makeText(context, "No browser available to open checkout.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = isOnline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_hosted_checkout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Hosted Payment Checkout")
                    }
                }
            }

            // Manual Mobile Money Instructions
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = extra.emeraldContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Manual Mobile Money Instructions (Ghana)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = extra.emerald
                    )
                    Text(
                        text = "1. Dial *170# (MTN MoMo) or *110# (Telecel Cash / AirtelTigo Money).\n" +
                            "2. Choose Transfer Money -> MoMo User / Mobile Network.\n" +
                            "3. Enter Number: 0547915212 or 0530205925.\n" +
                            "4. Confirm Account Name: ISHAQ SANAULLAH FRIMPONG.\n" +
                            "5. Enter Amount: GH₵ $amountGhs and Reference: SQuranTwi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { copyToClipboard(context, "0547915212") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Copy 0547915212")
                        }
                        OutlinedButton(
                            onClick = { copyToClipboard(context, "0530205925") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Copy 0530205925")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extra = LocalSQuranColors.current

    Scaffold(
        modifier = modifier.testTag("contact_us_screen"),
        topBar = {
            TopAppBar(
                title = { Text("Contact Us") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Get in Touch with SQuranTwi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Have questions, suggestions, or feedback? Feel free to contact us.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = extra.textPrimary
                    )
                }
            }

            // WhatsApp Section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "WhatsApp Support",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { openWhatsApp(context, "233547915212") },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("whatsapp_button_1")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "WhatsApp", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WhatsApp +233547915212", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { openWhatsApp(context, "233530205925") },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("whatsapp_button_2")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "WhatsApp", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WhatsApp +233530205925", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Telephone Section (ACTION_DIAL only — never places calls automatically)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Telephone Call",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { openDialer(context, "tel:+233547915212") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("call_button_1")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Call")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call +233547915212", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { openDialer(context, "tel:+233530205925") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("call_button_2")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Call")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call +233530205925", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Mobile Money Number", value))
    Toast.makeText(context, "Copied $value", Toast.LENGTH_SHORT).show()
}

private fun openWhatsApp(context: Context, internationalNumberNoPlus: String) {
    val waUri = Uri.parse("https://wa.me/$internationalNumberNoPlus")
    val directIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
        setPackage("com.whatsapp")
    }
    try {
        context.startActivity(directIntent)
    } catch (_: Exception) {
        try {
            // Browser fallback if WhatsApp app is unavailable
            context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open WhatsApp or browser.", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun openDialer(context: Context, telUri: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse(telUri))
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "No dialer application found.", Toast.LENGTH_SHORT).show()
    }
}

private fun isInternetAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
