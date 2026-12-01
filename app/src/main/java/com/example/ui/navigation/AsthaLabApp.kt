package com.example.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.auth.signOut
import com.example.data.model.AppLanguage
import com.example.data.model.LabOrder
import com.example.data.model.LabProfile
import com.example.data.model.Patient
import com.example.data.model.stringsFor
import com.example.data.repository.LabRepository
import com.example.ui.screens.AdminSettingsScreen
import com.example.ui.screens.BillingScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PatientsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.TestMasterScreen
import com.example.ui.theme.LabBlueDark
import com.example.ui.theme.LabBluePrimary
import com.example.ui.viewmodel.LabViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.firestore.FirebaseFirestore

object LabRoutes {
    const val DASHBOARD = "dashboard"
    const val PATIENTS = "patients"
    const val REPORTS = "reports"
    const val BILLING = "billing"
    const val TESTS = "tests"
    const val ADMIN = "admin"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsthaLabApp(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: LabViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LabViewModel(LabRepository(db), currentUserId)
            }
        }
    )

    val profileState by viewModel.labProfileState.collectAsStateWithLifecycle()
    val patientsState by viewModel.patientsState.collectAsStateWithLifecycle()
    val catalogState by viewModel.testCatalogState.collectAsStateWithLifecycle()
    val ordersState by viewModel.labOrdersState.collectAsStateWithLifecycle()
    val billsState by viewModel.billsState.collectAsStateWithLifecycle()
    val expensesState by viewModel.expensesState.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val staffRole by viewModel.staffRole.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data ?: LabProfile(userId = currentUserId)
    val patients = (patientsState as? UiState.Success)?.data ?: emptyList()
    val catalog = (catalogState as? UiState.Success)?.data ?: emptyList()
    val orders = (ordersState as? UiState.Success)?.data ?: emptyList()
    val bills = (billsState as? UiState.Success)?.data ?: emptyList()
    val expenses = (expensesState as? UiState.Success)?.data ?: emptyList()

    val language = AppLanguage.fromCode(profile.language)
    val strings = remember(language) { stringsFor(language) }

    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: LabRoutes.DASHBOARD

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val msg = feedback
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    var openPatientRegOnNavigate by remember { mutableStateOf(false) }
    var preselectedPatientForBill by remember { mutableStateOf<Patient?>(null) }
    var selectedOrderForReport by remember { mutableStateOf<LabOrder?>(null) }

    val destinations = listOf(
        NavDestination(LabRoutes.DASHBOARD, strings.navDashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        NavDestination(LabRoutes.PATIENTS, strings.navPatients, Icons.Filled.Groups, Icons.Outlined.Groups),
        NavDestination(LabRoutes.REPORTS, strings.navReports, Icons.Filled.Assignment, Icons.Outlined.Assignment),
        NavDestination(LabRoutes.BILLING, strings.navBilling, Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
        NavDestination(LabRoutes.TESTS, strings.navTests, Icons.Filled.Biotech, Icons.Outlined.Biotech),
        NavDestination(LabRoutes.ADMIN, strings.navAdmin, Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
    )

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(LabRoutes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(34.dp)) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_lab_logo),
                                    contentDescription = "Lab Logo",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = profile.labName.ifBlank { strings.labTitle },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = destinations.firstOrNull { it.route == currentRoute }?.label ?: strings.labSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleLanguage() },
                            modifier = Modifier.testTag("topbar_language_button")
                        ) {
                            Icon(Icons.Default.Language, contentDescription = "Switch Language", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = LabBlueDark,
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        dest.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }

                val isInitialLoading = patientsState is UiState.Loading && catalogState is UiState.Loading
                if (isInitialLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(color = LabBluePrimary)
                            Text("Loading Astha Janch Ghar Workspace...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    NavHost(
                        navController = navController,
                        startDestination = LabRoutes.DASHBOARD,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(LabRoutes.DASHBOARD) {
                            DashboardScreen(
                                strings = strings,
                                profile = profile,
                                metrics = metrics,
                                orders = orders,
                                staffRole = staffRole,
                                onRegisterPatient = {
                                    openPatientRegOnNavigate = true
                                    navigateTo(LabRoutes.PATIENTS)
                                },
                                onCreateOrderBill = {
                                    preselectedPatientForBill = patients.firstOrNull()
                                    navigateTo(LabRoutes.BILLING)
                                },
                                onOpenReports = { navigateTo(LabRoutes.REPORTS) },
                                onOpenOrder = { order ->
                                    selectedOrderForReport = order
                                    navigateTo(LabRoutes.REPORTS)
                                },
                                onOpenAdmin = { navigateTo(LabRoutes.ADMIN) }
                            )
                        }

                        composable(LabRoutes.PATIENTS) {
                            PatientsScreen(
                                strings = strings,
                                patients = patients,
                                defaultRegNo = viewModel.nextPatientRegNo(),
                                openRegistrationInitially = openPatientRegOnNavigate,
                                onDismissInitialRegistration = { openPatientRegOnNavigate = false },
                                onSavePatient = { p, isEdit, onSaved ->
                                    viewModel.savePatient(p, isEdit, onSaved)
                                },
                                onUpdateSampleStatus = { pid, status ->
                                    viewModel.updatePatientSampleStatus(pid, status)
                                },
                                onOrderTestsForPatient = { p ->
                                    preselectedPatientForBill = p
                                    navigateTo(LabRoutes.BILLING)
                                }
                            )
                        }

                        composable(LabRoutes.REPORTS) {
                            ReportsScreen(
                                strings = strings,
                                profile = profile,
                                orders = orders,
                                staffRole = staffRole,
                                selectedOrderInitial = selectedOrderForReport,
                                onClearInitialOrder = { selectedOrderForReport = null },
                                onSaveResults = { oid, res, rem, done ->
                                    viewModel.saveLabOrderResults(oid, res, rem, done)
                                },
                                onApproveReport = { oid, pin, rem, done ->
                                    viewModel.approveLabOrder(oid, pin, rem, done)
                                },
                                onReopenReport = { oid, note ->
                                    viewModel.reopenOrderForRevision(oid, note)
                                },
                                onUpdateSampleStatus = { oid, status ->
                                    viewModel.updateOrderSampleStatus(oid, status)
                                },
                                onFeedback = { viewModel.showFeedback(it) }
                            )
                        }

                        composable(LabRoutes.BILLING) {
                            BillingScreen(
                                strings = strings,
                                profile = profile,
                                bills = bills,
                                patients = patients,
                                testCatalog = catalog,
                                preselectedPatient = preselectedPatientForBill,
                                onClearPreselectedPatient = { preselectedPatientForBill = null },
                                onCreateOrdersAndBill = { p, tests, disc, paid, mode, notes, done ->
                                    viewModel.createOrdersAndBill(p, tests, disc, paid, mode, notes) {
                                        done()
                                    }
                                },
                                onRecordPayment = { bill, addPay, disc, mode, notes, done ->
                                    viewModel.recordBillPayment(bill, addPay, disc, mode, notes, done)
                                }
                            )
                        }

                        composable(LabRoutes.TESTS) {
                            TestMasterScreen(
                                strings = strings,
                                language = language,
                                catalog = catalog,
                                onSaveTest = { item, isEdit, done ->
                                    viewModel.saveTestCatalogItem(item, isEdit, done)
                                },
                                onRestoreDefaults = { viewModel.resetDefaultTestCatalog() }
                            )
                        }

                        composable(LabRoutes.ADMIN) {
                            AdminSettingsScreen(
                                strings = strings,
                                profile = profile,
                                metrics = metrics,
                                bills = bills,
                                expenses = expenses,
                                staffRole = staffRole,
                                onSwitchRole = { role, pin -> viewModel.switchStaffRole(role, pin) },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onUpdateProfile = { viewModel.updateLabProfile(it) },
                                onAddExpense = { viewModel.addExpense(it) },
                                onDeleteExpense = { viewModel.deleteExpense(it) },
                                onBuildBackupJson = { viewModel.buildBackupJson() },
                                onRestoreBackupJson = { viewModel.restoreFromBackupJson(it) },
                                onSignOut = {
                                    signOut(credentialManager, scope)
                                },
                                onFeedback = { viewModel.showFeedback(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
