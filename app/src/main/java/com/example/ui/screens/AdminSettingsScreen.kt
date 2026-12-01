package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.Bill
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.LabProfile
import com.example.data.model.StaffRole
import com.example.data.model.UiStrings
import com.example.ui.theme.LabBlueDark
import com.example.ui.theme.LabBluePrimary
import com.example.ui.theme.LabGreenSecondary
import com.example.ui.theme.StatusHighRed
import com.example.ui.viewmodel.DashboardMetrics
import com.example.ui.viewmodel.LabViewModel
import kotlin.math.roundToInt

@Composable
fun AdminSettingsScreen(
    strings: UiStrings,
    profile: LabProfile,
    metrics: DashboardMetrics,
    bills: List<Bill>,
    expenses: List<Expense>,
    staffRole: StaffRole,
    onSwitchRole: (StaffRole, String) -> Boolean,
    onToggleLanguage: () -> Unit,
    onUpdateProfile: (LabProfile) -> Unit,
    onAddExpense: (Expense) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onBuildBackupJson: () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onSignOut: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showRolePinDialog by remember { mutableStateOf(false) }

    var labName by remember(profile) { mutableStateOf(profile.labName) }
    var tagline by remember(profile) { mutableStateOf(profile.tagline) }
    var address by remember(profile) { mutableStateOf(profile.address) }
    var phone by remember(profile) { mutableStateOf(profile.phone) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var regNo by remember(profile) { mutableStateOf(profile.regNo) }
    var techName by remember(profile) { mutableStateOf(profile.technologistName) }
    var techQual by remember(profile) { mutableStateOf(profile.technologistQualification) }
    var pathName by remember(profile) { mutableStateOf(profile.pathologistName) }
    var pathQual by remember(profile) { mutableStateOf(profile.pathologistQualification) }
    var disclaimer by remember(profile) { mutableStateOf(profile.disclaimer) }
    var adminPin by remember(profile) { mutableStateOf(profile.adminPin) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = onBuildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                onFeedback("Backup exported successfully")
            } catch (e: Exception) {
                onFeedback("Export failed: ${e.localizedMessage}")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!json.isNullOrBlank()) {
                    onRestoreBackupJson(json)
                }
            } catch (e: Exception) {
                onFeedback("Restore failed: ${e.localizedMessage}")
            }
        }
    }

    val dailyCollections = remember(bills) {
        bills.groupBy { it.billDate }
            .entries
            .sortedByDescending { it.key }
            .take(7)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Role & Language Controls
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = LabBluePrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Staff Access & Language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (staffRole == StaffRole.ADMIN_PATHOLOGIST) {
                                    onSwitchRole(StaffRole.TECHNOLOGIST, "")
                                } else {
                                    showRolePinDialog = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                if (staffRole == StaffRole.ADMIN_PATHOLOGIST) "Switch to Tech Mode" else "Unlock Pathologist",
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleLanguage,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_language_toggle"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (profile.language == AppLanguage.EN.code) "हिन्दी चुनें" else "Switch to English")
                        }
                    }
                }
            }
        }

        // Profit & Loss and Collection Breakdown
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.profitLossSummary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LabBlueDark)
                        Button(
                            onClick = { showExpenseDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = LabBluePrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Expense")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Monthly Income", style = MaterialTheme.typography.bodySmall)
                            Text("₹${metrics.monthlyIncome.roundToInt()}", style = MaterialTheme.typography.titleMedium, color = LabGreenSecondary, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Monthly Expense", style = MaterialTheme.typography.bodySmall)
                            Text("₹${metrics.monthlyExpenses.roundToInt()}", style = MaterialTheme.typography.titleMedium, color = StatusHighRed, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Net Profit", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "₹${metrics.monthlyNetProfit.roundToInt()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (metrics.monthlyNetProfit >= 0) LabGreenSecondary else StatusHighRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider()
                    Text("Daily Collection Report (Recent)", style = MaterialTheme.typography.labelLarge, color = LabBluePrimary)
                    if (dailyCollections.isEmpty()) {
                        Text("No collections recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        dailyCollections.forEach { (date, dayBills) ->
                            val dayPaid = dayBills.sumOf { it.paidAmount }
                            val dayDue = dayBills.sumOf { it.dueAmount }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("$date (${dayBills.size} bills)", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "Paid: ₹${dayPaid.roundToInt()} | Due: ₹${dayDue.roundToInt()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LabBlueDark
                                )
                            }
                        }
                    }

                    if (expenses.isNotEmpty()) {
                        HorizontalDivider()
                        Text("Recent Lab Expenses", style = MaterialTheme.typography.labelLarge, color = LabBluePrimary)
                        expenses.take(8).forEach { exp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exp.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text("${exp.expenseDate} • ${exp.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("₹${exp.amount.roundToInt()}", color = StatusHighRed, style = MaterialTheme.typography.labelLarge)
                                IconButton(onClick = { onDeleteExpense(exp.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Expense", tint = StatusHighRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Doctor-wise Patient List
        if (metrics.doctorSummaries.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalHospital, contentDescription = null, tint = LabGreenSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text("Doctor-Wise Patient & Billing Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        metrics.doctorSummaries.forEach { doc ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${doc.doctorName} (${doc.patientCount} pts)", style = MaterialTheme.typography.bodySmall)
                                Text("₹${doc.totalRevenue.roundToInt()}", style = MaterialTheme.typography.labelLarge, color = LabBluePrimary)
                            }
                        }
                    }
                }
            }
        }

        // Lab Profile & Signatures
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Lab Header, Signatories & Disclaimer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LabBlueDark)
                    OutlinedTextField(value = labName, onValueChange = { labName = it }, label = { Text("Lab Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Lab Address") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = regNo, onValueChange = { regNo = it }, label = { Text("Reg / NABL No.") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Lab Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = techName, onValueChange = { techName = it }, label = { Text("Technologist Name") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = techQual, onValueChange = { techQual = it }, label = { Text("Tech Qualification") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pathName, onValueChange = { pathName = it }, label = { Text("Pathologist Name") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = pathQual, onValueChange = { pathQual = it }, label = { Text("Pathologist Qual.") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = adminPin, onValueChange = { adminPin = it }, label = { Text("Pathologist Approval PIN (4+ chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = disclaimer, onValueChange = { disclaimer = it }, label = { Text("A4 Report Disclaimer") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            onUpdateProfile(
                                profile.copy(
                                    labName = labName,
                                    tagline = tagline,
                                    address = address,
                                    phone = phone,
                                    email = email,
                                    regNo = regNo,
                                    technologistName = techName,
                                    technologistQualification = techQual,
                                    pathologistName = pathName,
                                    pathologistQualification = pathQual,
                                    disclaimer = disclaimer,
                                    adminPin = adminPin
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = LabBluePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Lab Profile")
                    }
                }
            }
        }

        // Backup & Restore + Sign Out
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backup, Restore & Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { exportLauncher.launch("AsthaJanchGhar_Backup_${LabViewModel.todayDate()}.json") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.backupJson, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_backup_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.restoreJson, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_out_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusHighRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.signOut)
                    }
                }
            }
        }
    }

    if (showExpenseDialog) {
        AddExpenseDialog(
            onDismiss = { showExpenseDialog = false },
            onSave = { exp ->
                onAddExpense(exp)
                showExpenseDialog = false
            }
        )
    }

    if (showRolePinDialog) {
        var pin by remember { mutableStateOf("") }
        var pinErr by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showRolePinDialog = false },
            title = { Text("Unlock Pathologist / Admin Mode") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it; pinErr = false },
                        label = { Text("Enter Admin PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinErr) Text("Incorrect PIN", color = StatusHighRed, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onSwitchRole(StaffRole.ADMIN_PATHOLOGIST, pin)) {
                            showRolePinDialog = false
                        } else {
                            pinErr = true
                        }
                    }
                ) { Text("Unlock") }
            },
            dismissButton = {
                TextButton(onClick = { showRolePinDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LabViewModel.todayDate()) }
    var category by remember { mutableStateOf(ExpenseCategory.REAGENTS.name) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Lab Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Expense Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExpenseCategory.entries) { cat ->
                        FilterChip(selected = category == cat.name, onClick = { category = cat.name }, label = { Text(cat.labelEn) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (title.isNotBlank() && amt != null && amt > 0.0) {
                        onSave(Expense(title = title, category = category, amount = amt, expenseDate = date, notes = notes))
                    }
                }
            ) { Text("Save Expense") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
