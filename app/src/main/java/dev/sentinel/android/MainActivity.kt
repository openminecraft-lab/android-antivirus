package dev.sentinel.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Ink = Color(0xFF0B1220)
private val Panel = Color(0xFF141E2E)
private val Muted = Color(0xFF9BAAC0)
private val Mint = Color(0xFF67E6B1)
private val Amber = Color(0xFFFFC56D)
private val Coral = Color(0xFFFF8B83)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink,
                surface = Panel,
                primary = Mint,
                onPrimary = Ink,
                onBackground = Color.White,
                onSurface = Color.White,
            )) {
                SentinelScreen(
                    onScan = {
                        withContext(Dispatchers.IO) { AppScanner.scan(packageManager) }
                    },
                )
            }
        }
    }
}

@Composable
private fun SentinelScreen(onScan: suspend () -> ScanReport) {
    val scope = rememberCoroutineScope()
    var report by remember { mutableStateOf<ScanReport?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 20.dp,
                vertical = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Header()
            }
            item {
                SecurityCard(
                    report = report,
                    scanning = scanning,
                    scanError = scanError,
                    onScan = {
                        scope.launch {
                            scanning = true
                            scanError = null
                            try {
                                report = onScan()
                            } catch (error: Exception) {
                                scanError = error.localizedMessage
                                    ?: "The app audit could not be completed."
                            } finally {
                                scanning = false
                            }
                        }
                    },
                )
            }
            report?.let { scan ->
                item {
                    SummaryRow(scan)
                }
                item {
                    SectionTitle(
                        title = "Apps to review",
                        subtitle = "Permission exposure isn't proof of malware.",
                    )
                }
                if (scan.findings.isEmpty()) {
                    item {
                        EmptyFindings()
                    }
                } else {
                    items(scan.findings, key = { it.packageName }) { finding ->
                        FindingCard(finding)
                    }
                }
            }
            item {
                PrivacyNote()
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text("SENTINEL", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Your device, in view.", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Color(0xFF193A38), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("✳", color = Mint, fontSize = 24.sp)
        }
    }
}

@Composable
private fun SecurityCard(
    report: ScanReport?,
    scanning: Boolean,
    scanError: String?,
    onScan: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
        ) {
            Text(
                if (report == null) "SECURITY CHECK" else "ON-DEVICE APP AUDIT",
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                when {
                    scanning -> "Reviewing your apps"
                    report == null -> "Know what apps can access."
                    else -> "Your app audit is ready."
                },
                fontSize = 24.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                when {
                    scanning -> "Checking locally granted sensitive permissions…"
                    report == null -> "Check granted sensitive permissions on this device."
                    else -> "Checked ${report.appsChecked} third-party apps on this device."
                },
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            if (scanError != null) {
                Spacer(Modifier.height(10.dp))
                Text(scanError, color = Coral, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onScan,
                enabled = !scanning,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink),
            ) {
                if (scanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Ink,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.size(10.dp))
                }
                Text(
                    if (scanning) "AUDIT IN PROGRESS" else if (report == null) "RUN APP AUDIT" else "SCAN AGAIN",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(report: ScanReport) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SummaryTile(
            label = "To review",
            count = report.reviewCount,
            color = Amber,
            modifier = Modifier.weight(1f),
        )
        SummaryTile(
            label = "Elevated",
            count = report.elevatedCount,
            color = Coral,
            modifier = Modifier.weight(1f),
        )
        SummaryTile(
            label = "Checked",
            count = report.appsChecked,
            color = Mint,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SummaryTile(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.padding(15.dp)) {
            Text(count.toString(), color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(label, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun FindingCard(finding: AppFinding) {
    val color = if (finding.exposure == Exposure.ELEVATED) Coral else Amber
    val level = if (finding.exposure == Exposure.ELEVATED) "ELEVATED EXPOSURE" else "REVIEW"
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    finding.label,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(level, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Text(finding.packageName, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            Text(
                "Granted: ${finding.permissionNames.joinToString { it.substringAfterLast('.') }}",
                color = Color(0xFFD4DCE7),
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun EmptyFindings() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("No apps need review", color = Mint, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "No third-party apps crossed this audit's permission-exposure threshold.",
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun PrivacyNote() {
    Column(Modifier.padding(top = 4.dp, bottom = 8.dp)) {
        Text("PRIVATE BY DESIGN", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(5.dp))
        Text(
            "This audit stays on your device. It reviews permissions; it does not scan for or remove malware.",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
    }
}
