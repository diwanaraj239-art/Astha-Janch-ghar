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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.AppLanguage
import com.example.data.model.ReportFormat
import com.example.data.model.TestCatalogItem
import com.example.data.model.TestCategory
import com.example.data.model.TestParameterDef
import com.example.data.model.UiStrings
import com.example.ui.theme.LabBluePrimary
import com.example.ui.theme.LabGreenSecondary
import kotlin.math.roundToInt

@Composable
fun TestMasterScreen(
    strings: UiStrings,
    language: AppLanguage,
    catalog: List<TestCatalogItem>,
    onSaveTest: (TestCatalogItem, Boolean, () -> Unit) -> Unit,
    onRestoreDefaults: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var editingTest by remember { mutableStateOf<TestCatalogItem?>(null) }
    var showTestDialog by remember { mutableStateOf(false) }

    val filtered = remember(catalog, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        catalog.filter { t ->
            val matchesQ = q.isEmpty() ||
                t.name.lowercase().contains(q) ||
                t.nameHi.lowercase().contains(q) ||
                t.code.lowercase().contains(q)
            val matchesCat = selectedCategory == "ALL" || t.category == selectedCategory
            matchesQ && matchesCat
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTest = null
                    showTestDialog = true
                },
                containerColor = LabBluePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_custom_test_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Custom Test")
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Test Master & Rates (${catalog.size} Tests)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(onClick = onRestoreDefaults) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sync 99 Tests")
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchTestHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == "ALL",
                            onClick = { selectedCategory = "ALL" },
                            label = { Text("All (${catalog.size})") }
                        )
                    }
                    items(TestCategory.entries) { cat ->
                        val count = catalog.count { it.category == cat.name }
                        FilterChip(
                            selected = selectedCategory == cat.name,
                            onClick = { selectedCategory = cat.name },
                            label = { Text("${if (language == AppLanguage.HI) cat.titleHi else cat.titleEn} ($count)") }
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { test ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = LabBluePrimary.copy(alpha = 0.1f), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            test.code,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LabBluePrimary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        TestCategory.fromRaw(test.category).titleEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (language == AppLanguage.HI && test.nameHi.isNotBlank()) test.nameHi else test.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${test.sampleType} • ${test.parameters.size} parameter(s) • ${test.method}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${test.price.roundToInt()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LabGreenSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = {
                                        editingTest = test
                                        showTestDialog = true
                                    }
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Test Rate & Template", tint = LabBluePrimary)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    if (showTestDialog) {
        TestTemplateEditDialog(
            initial = editingTest,
            onDismiss = { showTestDialog = false },
            onSave = { item, isEdit ->
                onSaveTest(item, isEdit) { showTestDialog = false }
            }
        )
    }
}

@Composable
private fun TestTemplateEditDialog(
    initial: TestCatalogItem?,
    onDismiss: () -> Unit,
    onSave: (TestCatalogItem, Boolean) -> Unit
) {
    val isEdit = initial != null
    var code by remember { mutableStateOf(initial?.code ?: "") }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var nameHi by remember { mutableStateOf(initial?.nameHi ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: TestCategory.BIOCHEMISTRY.name) }
    var priceText by remember { mutableStateOf(initial?.price?.roundToInt()?.toString() ?: "250") }
    var sampleType by remember { mutableStateOf(initial?.sampleType ?: "Serum") }
    var method by remember { mutableStateOf(initial?.method ?: "Automated Analyzer") }
    var reportFormat by remember { mutableStateOf(initial?.reportFormat ?: ReportFormat.TABULAR.name) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    val params = remember {
        mutableStateListOf<TestParameterDef>().apply {
            if (initial != null) addAll(initial.parameters)
            else add(TestParameterDef(key = "param_1", name = "Result", unit = "", maleRefRange = "Normal"))
        }
    }
    var newParamName by remember { mutableStateOf("") }
    var newParamUnit by remember { mutableStateOf("") }
    var newParamRef by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Edit Test Rate & Template" else "Add Custom Pathology Test", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { if (!isEdit) code = it.uppercase() },
                        enabled = !isEdit,
                        label = { Text("Code *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Rate (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Test Name (English) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nameHi,
                    onValueChange = { nameHi = it },
                    label = { Text("Test Name (Hindi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sampleType,
                    onValueChange = { sampleType = it },
                    label = { Text("Sample Type") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = method,
                    onValueChange = { method = it },
                    label = { Text("Lab Method") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TestCategory.entries) { cat ->
                        FilterChip(
                            selected = category == cat.name,
                            onClick = { category = cat.name },
                            label = { Text(cat.titleEn) }
                        )
                    }
                }

                Text("Report Template Format", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ReportFormat.entries) { fmt ->
                        FilterChip(
                            selected = reportFormat == fmt.name,
                            onClick = { reportFormat = fmt.name },
                            label = { Text(fmt.name) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Active in Billing & Ordering")
                    Switch(checked = active, onCheckedChange = { active = it })
                }

                Text("Parameters (${params.size})", style = MaterialTheme.typography.labelLarge, color = LabBluePrimary)
                params.forEachIndexed { idx, param ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(param.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("Unit: ${param.unit.ifBlank { "-" }} | Ref: ${param.maleRefRange}", style = MaterialTheme.typography.labelSmall)
                        }
                        if (params.size > 1) {
                            TextButton(onClick = { params.removeAt(idx) }) { Text("Remove") }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = newParamName,
                        onValueChange = { newParamName = it },
                        label = { Text("Param") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = newParamUnit,
                        onValueChange = { newParamUnit = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = newParamRef,
                        onValueChange = { newParamRef = it },
                        label = { Text("Ref") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = {
                        if (newParamName.isNotBlank()) {
                            params.add(
                                TestParameterDef(
                                    key = "p_${params.size + 1}",
                                    name = newParamName.trim(),
                                    unit = newParamUnit.trim(),
                                    maleRefRange = newParamRef.trim()
                                )
                            )
                            newParamName = ""
                            newParamUnit = ""
                            newParamRef = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Parameter")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull() ?: 0.0
                    if (code.isBlank() || name.isBlank()) return@Button
                    val item = (initial ?: TestCatalogItem()).copy(
                        code = code.trim(),
                        name = name.trim(),
                        nameHi = nameHi.trim(),
                        category = category,
                        price = price,
                        sampleType = sampleType.ifBlank { "Serum" },
                        method = method.ifBlank { "Automated Analyzer" },
                        reportFormat = reportFormat,
                        parameters = params.toList(),
                        active = active
                    )
                    onSave(item, isEdit)
                }
            ) {
                Text("Save Test")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
