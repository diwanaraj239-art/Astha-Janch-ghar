package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LabOrder
import com.example.data.model.LabProfile
import com.example.data.model.ReportResultEntry
import com.example.data.model.ReportStatus
import com.example.data.model.StaffRole
import com.example.data.model.TestCategory
import com.example.data.model.UiStrings
import com.example.pdf.LabPdfGenerator
import com.example.ui.theme.LabBluePrimary
import com.example.ui.theme.LabGreenSecondary
import com.example.ui.theme.StatusHighRed
import com.example.ui.theme.StatusLowAmber
import com.example.ui.theme.StatusNormalGreen

@Composable
fun ReportsScreen(
    strings: UiStrings,
    profile: LabProfile,
    orders: List<LabOrder>,
    staffRole: StaffRole,
    selectedOrderInitial: LabOrder?,
    onClearInitialOrder: () -> Unit,
    onSaveResults: (String, List<ReportResultEntry>, String, () -> Unit) -> Unit,
    onApproveReport: (String, String, String, () -> Unit) -> Unit,
    onReopenReport: (String, String) -> Unit,
    onUpdateSampleStatus: (String, String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var categoryFilter by remember { mutableStateOf("ALL") }
    var activeOrder by remember(selectedOrderInitial) { mutableStateOf(selectedOrderInitial) }

    val filtered = remember(orders, searchQuery, statusFilter, categoryFilter) {
        orders.filter { o ->
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                o.patientName.lowercase().contains(q) ||
                o.patientRegNo.lowercase().contains(q) ||
                o.testName.lowercase().contains(q) ||
                o.sampleCollectionDate.lowercase().contains(q) ||
                o.reportDate.lowercase().contains(q) ||
                o.referredBy.lowercase().contains(q)
            val matchesStatus = when (statusFilter) {
                "PENDING" -> o.reportStatus == ReportStatus.PENDING.name
                "ENTERED" -> o.reportStatus == ReportStatus.ENTERED.name
                "APPROVED" -> o.reportStatus == ReportStatus.APPROVED.name
                else -> true
            }
            val matchesCat = categoryFilter == "ALL" || o.category == categoryFilter
            matchesQuery && matchesStatus && matchesCat
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchReportHint) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tabs = listOf(
                    "ALL" to "All (${orders.size})",
                    "PENDING" to "Pending (${orders.count { it.reportStatus == ReportStatus.PENDING.name }})",
                    "ENTERED" to "Awaiting Approval (${orders.count { it.reportStatus == ReportStatus.ENTERED.name }})",
                    "APPROVED" to "Approved (${orders.count { it.reportStatus == ReportStatus.APPROVED.name }})"
                )
                items(tabs) { (code, label) ->
                    FilterChip(
                        selected = statusFilter == code,
                        onClick = { statusFilter = code },
                        label = { Text(label) }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = categoryFilter == "ALL",
                        onClick = { categoryFilter = "ALL" },
                        label = { Text("All Categories") }
                    )
                }
                items(TestCategory.entries) { cat ->
                    FilterChip(
                        selected = categoryFilter == cat.name,
                        onClick = { categoryFilter = cat.name },
                        label = { Text(cat.titleEn) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Assignment,
                    contentDescription = null,
                    tint = LabBluePrimary.copy(alpha = 0.45f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text("No pathology reports found", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Create a test order & bill from Patients or Billing to start generating reports.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { order ->
                    ReportCard(
                        order = order,
                        onOpen = { activeOrder = order },
                        onPrint = {
                            if (order.reportStatus != ReportStatus.APPROVED.name) {
                                onFeedback("Printing DRAFT copy. Pathologist approval required for final release.")
                            }
                            LabPdfGenerator.printReportA4(context, profile, order)
                        },
                        onShareWhatsapp = {
                            val file = LabPdfGenerator.generateReportPdfFile(context, profile, order)
                            val msg = "*${profile.labName}*\nPatient: ${order.patientName} (${order.patientRegNo})\nTest: ${order.testName}\nStatus: ${order.reportStatus}"
                            LabPdfGenerator.sharePdfFile(context, file, "Pathology Report - ${order.patientName}", msg, preferWhatsApp = true)
                        }
                    )
                }
            }
        }
    }

    val currentOrder = activeOrder?.let { sel -> orders.firstOrNull { it.id == sel.id } ?: sel }
    if (currentOrder != null) {
        ReportEditorDialog(
            strings = strings,
            profile = profile,
            order = currentOrder,
            staffRole = staffRole,
            onDismiss = {
                activeOrder = null
                onClearInitialOrder()
            },
            onSaveResults = { updatedResults, remarks ->
                onSaveResults(currentOrder.id, updatedResults, remarks) {
                    onFeedback("Results saved. Ready for Pathologist approval.")
                }
            },
            onApprove = { pin, remarks ->
                onApproveReport(currentOrder.id, pin, remarks) {}
            },
            onReopen = { note ->
                onReopenReport(currentOrder.id, note)
            },
            onUpdateSampleStatus = { status ->
                onUpdateSampleStatus(currentOrder.id, status)
            },
            onFeedback = onFeedback
        )
    }
}

@Composable
private fun ReportCard(
    order: LabOrder,
    onOpen: () -> Unit,
    onPrint: () -> Unit,
    onShareWhatsapp: () -> Unit
) {
    val statusEnum = ReportStatus.fromRaw(order.reportStatus)
    val badgeColor = when (statusEnum) {
        ReportStatus.APPROVED -> StatusNormalGreen
        ReportStatus.ENTERED -> LabBluePrimary
        ReportStatus.PENDING -> StatusLowAmber
    }
    val abnormalCount = order.results.count { it.flag == "HIGH" || it.flag == "LOW" || it.flag == "POSITIVE" }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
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
                Surface(color = badgeColor.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = statusEnum.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (abnormalCount > 0) {
                        Surface(color = StatusHighRed.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "$abnormalCount Alert",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusHighRed,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = order.patientRegNo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(order.testName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${order.patientName} • ${order.patientAge} ${order.patientAgeUnit} / ${order.patientGender} • Ref: ${order.referredBy}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Sample: ${order.sampleCollectionDate} | Format: ${order.reportFormat.replace("_", " ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpen,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        if (statusEnum == ReportStatus.APPROVED) Icons.Default.CheckCircle else Icons.Default.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (statusEnum == ReportStatus.APPROVED) "View / Print" else "Enter / Verify", maxLines = 1)
                }
                IconButton(onClick = onPrint) {
                    Icon(Icons.Default.Print, contentDescription = "Print A4 PDF", tint = LabBluePrimary)
                }
                IconButton(onClick = onShareWhatsapp) {
                    Icon(Icons.Default.Share, contentDescription = "Share Report", tint = LabGreenSecondary)
                }
            }
        }
    }
}
