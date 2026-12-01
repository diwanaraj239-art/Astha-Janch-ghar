package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AssignmentLate
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LabOrder
import com.example.data.model.LabProfile
import com.example.data.model.ReportStatus
import com.example.data.model.StaffRole
import com.example.data.model.UiStrings
import com.example.ui.theme.LabBlueDark
import com.example.ui.theme.LabBluePrimary
import com.example.ui.theme.LabGreenSecondary
import com.example.ui.theme.StatusHighRed
import com.example.ui.theme.StatusLowAmber
import com.example.ui.theme.StatusNormalGreen
import com.example.ui.viewmodel.DashboardMetrics
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    strings: UiStrings,
    profile: LabProfile,
    metrics: DashboardMetrics,
    orders: List<LabOrder>,
    staffRole: StaffRole,
    onRegisterPatient: () -> Unit,
    onCreateOrderBill: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenOrder: (LabOrder) -> Unit,
    onOpenAdmin: () -> Unit
) {
    val pendingOrders = orders.filter { it.reportStatus != ReportStatus.APPROVED.name }.take(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Lab Hero Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LabBlueDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(LabBlueDark, LabBluePrimary)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(54.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_lab_logo),
                                    contentDescription = "Lab Logo",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.labName.ifBlank { strings.labTitle },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = profile.tagline.ifBlank { strings.labSubtitle },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = LabGreenSecondary,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = if (staffRole == StaffRole.ADMIN_PATHOLOGIST) "Pathologist" else "Tech",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onRegisterPatient,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quick_register_patient_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = LabGreenSecondary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.registerPatient, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onCreateOrderBill,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quick_new_bill_btn"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.newBillOrder, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Responsive KPI Grid (All 8 core metrics)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 680.dp) 4 else 2
                val kpis = listOf(
                    KpiData(strings.todaysPatients, metrics.todaysPatients.toString(), Icons.Default.CalendarToday, LabBluePrimary),
                    KpiData(strings.totalPatients, metrics.totalPatients.toString(), Icons.Default.Groups, LabBlueDark),
                    KpiData(strings.todaysCollection, "₹${metrics.todaysCollection.roundToInt()}", Icons.Default.CurrencyRupee, LabGreenSecondary),
                    KpiData(strings.pendingPayments, "₹${metrics.pendingPayments.roundToInt()}", Icons.Default.AccountBalanceWallet, StatusHighRed),
                    KpiData(strings.totalTests, metrics.totalTests.toString(), Icons.Default.Biotech, LabBluePrimary),
                    KpiData(strings.pendingReports, metrics.pendingReports.toString(), Icons.Default.PendingActions, StatusLowAmber),
                    KpiData(strings.completedReports, metrics.completedReports.toString(), Icons.Default.AssignmentTurnedIn, StatusNormalGreen),
                    KpiData(strings.monthlyIncome, "₹${metrics.monthlyIncome.roundToInt()}", Icons.Default.TrendingUp, LabGreenSecondary)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    kpis.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { kpi ->
                                KpiCard(kpi = kpi, modifier = Modifier.weight(1f))
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Profit & Loss Summary Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAdmin)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.profitLossSummary,
                            style = MaterialTheme.typography.titleMedium,
                            color = LabBlueDark,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = if (metrics.monthlyNetProfit >= 0) LabGreenSecondary.copy(alpha = 0.14f) else StatusHighRed.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${strings.netProfit}: ₹${metrics.monthlyNetProfit.roundToInt()}",
                                color = if (metrics.monthlyNetProfit >= 0) LabGreenSecondary else StatusHighRed,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    val totalFlow = (metrics.monthlyIncome + metrics.monthlyExpenses).coerceAtLeast(1.0)
                    val incomeRatio = (metrics.monthlyIncome / totalFlow).toFloat().coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { incomeRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = LabGreenSecondary,
                        trackColor = StatusHighRed.copy(alpha = 0.35f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(strings.monthlyIncome, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹${metrics.monthlyIncome.roundToInt()}", style = MaterialTheme.typography.titleSmall, color = LabGreenSecondary, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.totalExpenses, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹${metrics.monthlyExpenses.roundToInt()}", style = MaterialTheme.typography.titleSmall, color = StatusHighRed, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Cash / UPI / Card", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "₹${metrics.cashTotal.roundToInt()} / ₹${metrics.upiTotal.roundToInt()} / ₹${metrics.cardTotal.roundToInt()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = LabBluePrimary
                            )
                        }
                    }
                }
            }
        }

        // Pending Report Queue
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.pendingResultEntry} (${metrics.pendingReports})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(onClick = onOpenReports) {
                    Text("View All")
                }
            }
        }

        if (pendingOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = LabGreenSecondary, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "All ordered tests are approved & ready. Register a patient or add a new test order to get started.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(pendingOrders, key = { it.id }) { order ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenOrder(order) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = LabBluePrimary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Science, contentDescription = null, tint = LabBluePrimary)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(order.testName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${order.patientName} (${order.patientRegNo}) • ${order.referredBy}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (order.reportStatus == ReportStatus.ENTERED.name)
                                LabBluePrimary.copy(alpha = 0.12f) else StatusLowAmber.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (order.reportStatus == ReportStatus.ENTERED.name) "Verify" else "Enter",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (order.reportStatus == ReportStatus.ENTERED.name) LabBluePrimary else StatusLowAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Doctor-Wise Summary Preview
        if (metrics.doctorSummaries.isNotEmpty()) {
            item {
                Text(
                    text = "Doctor-Wise Referrals",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(metrics.doctorSummaries.take(5)) { doc ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = LabGreenSecondary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.doctorName, style = MaterialTheme.typography.titleSmall)
                            Text("${doc.patientCount} patient(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("₹${doc.totalRevenue.roundToInt()}", style = MaterialTheme.typography.titleSmall, color = LabBluePrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class KpiData(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun KpiCard(kpi: KpiData, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = kpi.accent.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(kpi.icon, contentDescription = null, tint = kpi.accent, modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = kpi.value,
                    style = MaterialTheme.typography.titleLarge,
                    color = kpi.accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Text(
                text = kpi.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
