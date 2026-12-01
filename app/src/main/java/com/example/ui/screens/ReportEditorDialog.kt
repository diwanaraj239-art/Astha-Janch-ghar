package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.LabOrder
import com.example.data.model.LabProfile
import com.example.data.model.ReportFormat
import com.example.data.model.ReportResultEntry
import com.example.data.model.ReportStatus
import com.example.data.model.StaffRole
import com.example.data.model.UiStrings
import com.example.data.model.computeResultFlag
import com.example.pdf.LabPdfGenerator
import com.example.ui.theme.LabBlueDark
import com.example.ui.theme.LabBluePrimary
import com.example.ui.theme.LabGreenSecondary
import com.example.ui.theme.StatusHighRed
import com.example.ui.theme.StatusLowAmber
import com.example.ui.theme.StatusNormalGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportEditorDialog(
    strings: UiStrings,
    profile: LabProfile,
    order: LabOrder,
    staffRole: StaffRole,
    onDismiss: () -> Unit,
    onSaveResults: (List<ReportResultEntry>, String) -> Unit,
    onApprove: (String, String) -> Unit,
    onReopen: (String) -> Unit,
    onUpdateSampleStatus: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val isApproved = order.reportStatus == ReportStatus.APPROVED.name
    val editableResults = remember(order.id, order.results) {
        mutableStateListOf<ReportResultEntry>().apply { addAll(order.results) }
    }
    var remarks by remember(order.id, order.remarks) { mutableStateOf(order.remarks) }
    var showApprovePinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf(if (staffRole == StaffRole.ADMIN_PATHOLOGIST) profile.adminPin else "") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(order.testName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${order.patientName} (${order.patientRegNo})", style = MaterialTheme.typography.bodySmall)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = LabBlueDark,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Approval Warning or Verified Banner
                Surface(
                    color = if (isApproved) StatusNormalGreen.copy(alpha = 0.12f) else StatusLowAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isApproved) Icons.Default.Verified else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (isApproved) StatusNormalGreen else StatusLowAmber
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isApproved) "APPROVED BY ${order.approvedBy}" else strings.draftNotice,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isApproved) StatusNormalGreen else StatusLowAmber
                            )
                            if (isApproved && order.approvedAt.isNotBlank()) {
                                Text("Approved At: ${order.approvedAt}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Lab Header & Patient Info A4 Preview Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_lab_logo),
                                contentDescription = "Lab Logo",
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(profile.labName, style = MaterialTheme.typography.titleMedium, color = LabBlueDark, fontWeight = FontWeight.Bold)
                                Text("${profile.address} | ${profile.phone}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                            }
                        }

                        HorizontalDivider()

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Patient: ${order.patientName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text("Age/Gender: ${order.patientAge} ${order.patientAgeUnit} / ${order.patientGender}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                Text("Ref. Doctor: ${order.referredBy}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("ID: ${order.patientRegNo}", style = MaterialTheme.typography.labelSmall, color = LabBluePrimary)
                                Text("Sample: ${order.sampleCollectionDate}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                Text("Report: ${order.reportDate.ifBlank { "Pending" }}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                            }
                        }

                        if (!isApproved) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("COLLECTED", "IN_TESTING").forEach { st ->
                                    FilterChip(
                                        selected = order.sampleStatus == st,
                                        onClick = { onUpdateSampleStatus(st) },
                                        label = { Text(st.replace("_", " ")) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Parameter Entry Table (CBC Multi-Column / Tabular / Widal / Descriptive)
                val isCbc = order.reportFormat == ReportFormat.CBC_DIFFERENTIAL.name
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isCbc) "CBC Differential & Indices Parameters" else "Investigation Parameters (${order.method})",
                            style = MaterialTheme.typography.titleSmall,
                            color = LabBluePrimary,
                            fontWeight = FontWeight.Bold
                        )

                        var currentSection = ""
                        editableResults.forEachIndexed { index, param ->
                            if (param.section.isNotBlank() && param.section != currentSection) {
                                currentSection = param.section
                                Surface(
                                    color = LabBluePrimary.copy(alpha = 0.09f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = currentSection.uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LabBlueDark,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            val flagColor = when (param.flag) {
                                "HIGH", "POSITIVE" -> StatusHighRed
                                "LOW" -> StatusLowAmber
                                "NORMAL" -> StatusNormalGreen
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(param.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    if (param.value.isNotBlank()) {
                                        Surface(color = flagColor.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = param.flag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = flagColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = param.value,
                                        onValueChange = { newVal ->
                                            val flag = computeResultFlag(newVal, param.refMin, param.refMax)
                                            editableResults[index] = param.copy(value = newVal, flag = flag)
                                        },
                                        enabled = !isApproved,
                                        label = { Text(if (param.unit.isNotBlank()) "Value (${param.unit})" else "Observed Value") },
                                        singleLine = order.reportFormat != ReportFormat.DESCRIPTIVE.name,
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .testTag("result_input_${param.key}")
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Ref. Range", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = param.refRange.ifBlank { "-" },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (param.unit.isNotBlank()) {
                                            Text("Unit: ${param.unit}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = remarks,
                            onValueChange = { remarks = it },
                            enabled = !isApproved,
                            label = { Text("Final Remarks / Clinical Notes") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Signatory & Action Bar
                if (!isApproved) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSaveResults(editableResults.toList(), remarks) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_results_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Results")
                        }
                        Button(
                            onClick = { showApprovePinDialog = true },
                            enabled = editableResults.any { it.value.isNotBlank() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("approve_report_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = LabGreenSecondary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.approveReport)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { onReopen("Reopened for authorised clinical revision") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reopen Report for Revision")
                    }
                }

                // Print A4, Save PDF & WhatsApp Share Actions
                val previewOrder = order.copy(results = editableResults.toList(), remarks = remarks)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { LabPdfGenerator.printReportA4(context, profile, previewOrder) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("print_a4_report_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = LabBluePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.printA4, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val file = LabPdfGenerator.generateReportPdfFile(context, profile, previewOrder)
                            LabPdfGenerator.sharePdfFile(
                                context,
                                file,
                                "Save or Share A4 PDF - ${order.patientName}",
                                "${profile.labName} Pathology Report for ${order.patientName}",
                                preferWhatsApp = false
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("download_pdf_report_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.downloadPdf, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            val file = LabPdfGenerator.generateReportPdfFile(context, profile, previewOrder)
                            val body = "*${profile.labName}*\nPatient: ${order.patientName} (${order.patientRegNo})\nTest: ${order.testName}\nStatus: ${order.reportStatus}"
                            LabPdfGenerator.sharePdfFile(
                                context,
                                file,
                                "Report - ${order.patientName}",
                                body,
                                preferWhatsApp = true
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("whatsapp_share_report_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = LabGreenSecondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.shareWhatsapp, maxLines = 1)
                    }
                }

                // Medical Disclaimer Box
                Text(
                    text = "Disclaimer: ${profile.disclaimer}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }

    if (showApprovePinDialog) {
        AlertDialog(
            onDismissRequest = { showApprovePinDialog = false },
            title = { Text("Pathologist Approval Verification") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter authorized Pathologist / Admin PIN to digitally sign and release this report as ${profile.pathologistName}.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = { Text("Approval PIN (default: 1234)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("approval_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showApprovePinDialog = false
                        onSaveResults(editableResults.toList(), remarks)
                        onApprove(pinInput, remarks)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LabGreenSecondary),
                    modifier = Modifier.testTag("confirm_approval_button")
                ) {
                    Text("Sign & Approve")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApprovePinDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
