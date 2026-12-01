package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Patient
import com.example.data.model.UiStrings
import com.example.ui.theme.LabBluePrimary
import com.example.ui.theme.LabGreenSecondary
import com.example.ui.theme.StatusLowAmber
import com.example.ui.viewmodel.LabViewModel

@Composable
fun PatientsScreen(
    strings: UiStrings,
    patients: List<Patient>,
    defaultRegNo: String,
    openRegistrationInitially: Boolean,
    onDismissInitialRegistration: () -> Unit,
    onSavePatient: (Patient, Boolean, (Patient) -> Unit) -> Unit,
    onUpdateSampleStatus: (String, String) -> Unit,
    onOrderTestsForPatient: (Patient) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") }
    var selectedDoctorFilter by remember { mutableStateOf("ALL") }
    var editingPatient by remember { mutableStateOf<Patient?>(null) }
    var showFormDialog by remember { mutableStateOf(openRegistrationInitially) }

    val doctors = remember(patients) {
        patients.map { it.referredBy.ifBlank { "Self" } }.distinct().sorted()
    }

    val filtered = remember(patients, searchQuery, selectedStatusFilter, selectedDoctorFilter) {
        patients.filter { p ->
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.regNo.lowercase().contains(q) ||
                p.mobile.contains(q) ||
                p.referredBy.lowercase().contains(q)
            val matchesStatus = selectedStatusFilter == "ALL" || p.sampleStatus == selectedStatusFilter
            val matchesDoctor = selectedDoctorFilter == "ALL" || p.referredBy.ifBlank { "Self" } == selectedDoctorFilter
            matchesQuery && matchesStatus && matchesDoctor
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPatient = null
                    showFormDialog = true
                },
                containerColor = LabBluePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_patient_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = strings.registerPatient)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchPatientHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val statuses = listOf(
                        "ALL" to "All (${patients.size})",
                        "PENDING_COLLECTION" to "Pending Sample",
                        "COLLECTED" to "Collected",
                        "PROCESSING" to "Processing",
                        "COMPLETED" to "Completed"
                    )
                    items(statuses) { (code, label) ->
                        FilterChip(
                            selected = selectedStatusFilter == code,
                            onClick = { selectedStatusFilter = code },
                            label = { Text(label) }
                        )
                    }
                }

                if (doctors.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedDoctorFilter == "ALL",
                                onClick = { selectedDoctorFilter = "ALL" },
                                label = { Text("All Doctors") }
                            )
                        }
                        items(doctors) { doc ->
                            FilterChip(
                                selected = selectedDoctorFilter == doc,
                                onClick = { selectedDoctorFilter = doc },
                                label = { Text(doc) }
                            )
                        }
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
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = LabBluePrimary.copy(alpha = 0.45f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (patients.isEmpty()) "No patients registered yet" else "No matching patients found",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tap + to register a patient and track sample collection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { patient ->
                        PatientCard(
                            patient = patient,
                            onEdit = {
                                editingPatient = patient
                                showFormDialog = true
                            },
                            onAdvanceSample = { nextStatus ->
                                onUpdateSampleStatus(patient.id, nextStatus)
                            },
                            onOrderTests = { onOrderTestsForPatient(patient) }
                        )
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showFormDialog) {
        PatientRegistrationDialog(
            strings = strings,
            initial = editingPatient,
            suggestedRegNo = defaultRegNo,
            onDismiss = {
                showFormDialog = false
                onDismissInitialRegistration()
            },
            onSave = { patient, isEdit, orderNow ->
                onSavePatient(patient, isEdit) { savedPatient ->
                    showFormDialog = false
                    onDismissInitialRegistration()
                    if (orderNow) {
                        onOrderTestsForPatient(savedPatient)
                    }
                }
            }
        )
    }
}

@Composable
private fun PatientCard(
    patient: Patient,
    onEdit: () -> Unit,
    onAdvanceSample: (String) -> Unit,
    onOrderTests: () -> Unit
) {
    val nextSampleStatus = when (patient.sampleStatus) {
        "PENDING_COLLECTION" -> "COLLECTED"
        "COLLECTED" -> "PROCESSING"
        "PROCESSING" -> "COMPLETED"
        else -> "COLLECTED"
    }
    val statusColor = when (patient.sampleStatus) {
        "COMPLETED" -> LabGreenSecondary
        "COLLECTED", "PROCESSING" -> LabBluePrimary
        else -> StatusLowAmber
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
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
                    color = LabBluePrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = patient.regNo,
                        style = MaterialTheme.typography.labelSmall,
                        color = LabBluePrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = statusColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = patient.sampleStatus.replace("_", " "),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Patient", tint = LabBluePrimary)
                    }
                }
            }

            Text(
                text = "${patient.name} • ${patient.ageYears} ${patient.ageUnit} / ${patient.gender}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(patient.mobile, style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null, modifier = Modifier.size(14.dp), tint = LabGreenSecondary)
                    Spacer(Modifier.width(4.dp))
                    Text(patient.referredBy, style = MaterialTheme.typography.bodySmall)
                }
            }

            Text(
                text = "Reg: ${patient.registrationDate}  |  Sample: ${patient.sampleCollectionDate}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (patient.clinicalHistory.isNotBlank()) {
                Text(
                    text = "History: ${patient.clinicalHistory}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onAdvanceSample(nextSampleStatus) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Vaccines, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Mark $nextSampleStatus", maxLines = 1)
                }
                Button(
                    onClick = onOrderTests,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = LabGreenSecondary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Order & Bill", maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun PatientRegistrationDialog(
    strings: UiStrings,
    initial: Patient?,
    suggestedRegNo: String,
    onDismiss: () -> Unit,
    onSave: (Patient, Boolean, Boolean) -> Unit
) {
    val isEdit = initial != null
    var regNo by remember { mutableStateOf(initial?.regNo ?: suggestedRegNo) }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var ageText by remember { mutableStateOf(initial?.ageYears?.toString() ?: "") }
    var ageUnit by remember { mutableStateOf(initial?.ageUnit ?: "Years") }
    var dob by remember { mutableStateOf(initial?.dob ?: "") }
    var gender by remember { mutableStateOf(initial?.gender ?: "Male") }
    var mobile by remember { mutableStateOf(initial?.mobile ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var referredBy by remember { mutableStateOf(initial?.referredBy ?: "Dr. Self") }
    var registrationDate by remember { mutableStateOf(initial?.registrationDate ?: LabViewModel.todayDate()) }
    var sampleDate by remember { mutableStateOf(initial?.sampleCollectionDate ?: LabViewModel.nowDateTime()) }
    var sampleStatus by remember { mutableStateOf(initial?.sampleStatus ?: "COLLECTED") }
    var history by remember { mutableStateOf(initial?.clinicalHistory ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isEdit) "Edit Patient Details" else strings.registerPatient, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = regNo,
                    onValueChange = { if (!isEdit) regNo = it },
                    enabled = !isEdit,
                    label = { Text(strings.patientId) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("${strings.patientName} *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("${strings.age} *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("patient_age_input")
                    )
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text("DOB (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Years", "Months", "Days").forEach { unit ->
                        FilterChip(
                            selected = ageUnit == unit,
                            onClick = { ageUnit = unit },
                            label = { Text(unit) }
                        )
                    }
                }

                Text(strings.gender, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(g) }
                        )
                    }
                }

                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it.take(15) },
                    label = { Text("${strings.mobile} *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_mobile_input")
                )
                OutlinedTextField(
                    value = referredBy,
                    onValueChange = { referredBy = it },
                    label = { Text(strings.referredBy) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(strings.address) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = registrationDate,
                        onValueChange = { registrationDate = it },
                        label = { Text(strings.regDate) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sampleDate,
                        onValueChange = { sampleDate = it },
                        label = { Text(strings.sampleDate) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = history,
                    onValueChange = { history = it },
                    label = { Text(strings.patientHistory) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isEdit) {
                    OutlinedButton(
                        onClick = {
                            val age = ageText.toLongOrNull()
                            if (name.isBlank() || age == null || mobile.isBlank()) {
                                errorMsg = "Enter Name, Age, and Mobile Number."
                                return@OutlinedButton
                            }
                            val p = Patient(
                                regNo = regNo,
                                name = name,
                                ageYears = age,
                                ageUnit = ageUnit,
                                dob = dob,
                                gender = gender,
                                mobile = mobile,
                                address = address,
                                referredBy = referredBy.ifBlank { "Self" },
                                registrationDate = registrationDate,
                                sampleCollectionDate = sampleDate,
                                sampleStatus = sampleStatus,
                                clinicalHistory = history
                            )
                            onSave(p, false, false)
                        }
                    ) {
                        Text(strings.save)
                    }
                }
                Button(
                    onClick = {
                        val age = ageText.toLongOrNull()
                        if (name.isBlank() || age == null || mobile.isBlank()) {
                            errorMsg = "Enter Name, Age, and Mobile Number."
                            return@Button
                        }
                        val p = (initial ?: Patient()).copy(
                            regNo = regNo,
                            name = name,
                            ageYears = age,
                            ageUnit = ageUnit,
                            dob = dob,
                            gender = gender,
                            mobile = mobile,
                            address = address,
                            referredBy = referredBy.ifBlank { "Self" },
                            registrationDate = registrationDate,
                            sampleCollectionDate = sampleDate,
                            sampleStatus = sampleStatus,
                            clinicalHistory = history
                        )
                        onSave(p, isEdit, !isEdit)
                    },
                    modifier = Modifier.testTag("save_patient_button")
                ) {
                    Text(if (isEdit) "Update" else "Save & Order")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
