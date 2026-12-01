package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.Bill
import com.example.data.model.Expense
import com.example.data.model.LabOrder
import com.example.data.model.LabProfile
import com.example.data.model.Patient
import com.example.data.model.PaymentMode
import com.example.data.model.ReportResultEntry
import com.example.data.model.ReportStatus
import com.example.data.model.StaffRole
import com.example.data.model.TestCatalogItem
import com.example.data.repository.LabBackupData
import com.example.data.repository.LabBackupHelper
import com.example.data.repository.LabRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DoctorSummary(
    val doctorName: String,
    val patientCount: Int,
    val totalRevenue: Double
)

data class DashboardMetrics(
    val totalPatients: Int = 0,
    val todaysPatients: Int = 0,
    val totalTests: Int = 0,
    val todaysCollection: Double = 0.0,
    val pendingPayments: Double = 0.0,
    val pendingReports: Int = 0,
    val completedReports: Int = 0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpenses: Double = 0.0,
    val monthlyNetProfit: Double = 0.0,
    val cashTotal: Double = 0.0,
    val upiTotal: Double = 0.0,
    val cardTotal: Double = 0.0,
    val doctorSummaries: List<DoctorSummary> = emptyList()
)

class LabViewModel(
    private val repository: LabRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _staffRole = MutableStateFlow(StaffRole.ADMIN_PATHOLOGIST)
    val staffRole: StateFlow<StaffRole> = _staffRole.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _busy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultDataSeeded().onFailure { e ->
                Log.w(TAG, "Default data seed check failed: ${e.message}")
            }
        }
    }

    private fun <T> Flow<T>.toSafeUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val labProfileState: StateFlow<UiState<LabProfile>> = repository.observeLabProfile()
        .map { it ?: LabProfile(userId = currentUserId) }
        .toSafeUiState("lab profile")

    val patientsState: StateFlow<UiState<List<Patient>>> = repository.observePatients()
        .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
        .toSafeUiState("patients")

    val testCatalogState: StateFlow<UiState<List<TestCatalogItem>>> = repository.observeTestCatalog()
        .map { list -> list.sortedWith(compareBy({ it.category }, { it.name })) }
        .toSafeUiState("test catalog")

    val labOrdersState: StateFlow<UiState<List<LabOrder>>> = repository.observeLabOrders()
        .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
        .toSafeUiState("lab orders")

    val billsState: StateFlow<UiState<List<Bill>>> = repository.observeBills()
        .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
        .toSafeUiState("bills")

    val expensesState: StateFlow<UiState<List<Expense>>> = repository.observeExpenses()
        .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
        .toSafeUiState("expenses")

    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(
        patientsState,
        labOrdersState,
        billsState,
        expensesState
    ) { pState, oState, bState, eState ->
        val patients = (pState as? UiState.Success)?.data ?: emptyList()
        val orders = (oState as? UiState.Success)?.data ?: emptyList()
        val bills = (bState as? UiState.Success)?.data ?: emptyList()
        val expenses = (eState as? UiState.Success)?.data ?: emptyList()

        val today = todayDate()
        val monthPrefix = today.take(7) // YYYY-MM

        val todaysPatients = patients.count { it.registrationDate == today }
        val todaysCollection = bills.filter { it.billDate == today }.sumOf { it.paidAmount }
        val pendingPayments = bills.sumOf { it.dueAmount }
        val pendingReports = orders.count { it.reportStatus != ReportStatus.APPROVED.name }
        val completedReports = orders.count { it.reportStatus == ReportStatus.APPROVED.name }

        val monthlyBills = bills.filter { it.billDate.startsWith(monthPrefix) }
        val monthlyIncome = monthlyBills.sumOf { it.paidAmount }
        val monthlyExpenses = expenses.filter { it.expenseDate.startsWith(monthPrefix) }.sumOf { it.amount }

        val cashTotal = bills.filter { it.paymentMode == PaymentMode.CASH.name }.sumOf { it.paidAmount }
        val upiTotal = bills.filter { it.paymentMode == PaymentMode.UPI.name }.sumOf { it.paidAmount }
        val cardTotal = bills.filter { it.paymentMode == PaymentMode.CARD.name || it.paymentMode == PaymentMode.MIXED.name }.sumOf { it.paidAmount }

        val revenueByDoctor = bills.groupBy { it.referredBy.ifBlank { "Self" } }
        val doctors = patients.groupBy { it.referredBy.ifBlank { "Self" } }
            .map { (doc, pList) ->
                DoctorSummary(
                    doctorName = doc,
                    patientCount = pList.size,
                    totalRevenue = revenueByDoctor[doc]?.sumOf { it.totalAmount } ?: 0.0
                )
            }
            .sortedByDescending { it.patientCount }

        DashboardMetrics(
            totalPatients = patients.size,
            todaysPatients = todaysPatients,
            totalTests = orders.size,
            todaysCollection = todaysCollection,
            pendingPayments = pendingPayments,
            pendingReports = pendingReports,
            completedReports = completedReports,
            monthlyIncome = monthlyIncome,
            monthlyExpenses = monthlyExpenses,
            monthlyNetProfit = monthlyIncome - monthlyExpenses,
            cashTotal = cashTotal,
            upiTotal = upiTotal,
            cardTotal = cardTotal,
            doctorSummaries = doctors
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DashboardMetrics())

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    fun switchStaffRole(role: StaffRole, enteredPin: String): Boolean {
        val currentProfile = (labProfileState.value as? UiState.Success)?.data ?: LabProfile()
        return if (role == StaffRole.TECHNOLOGIST) {
            _staffRole.value = StaffRole.TECHNOLOGIST
            true
        } else {
            if (enteredPin == currentProfile.adminPin) {
                _staffRole.value = StaffRole.ADMIN_PATHOLOGIST
                true
            } else {
                false
            }
        }
    }

    fun toggleLanguage() {
        val currentProfile = (labProfileState.value as? UiState.Success)?.data ?: return
        val nextLang = if (currentProfile.language == AppLanguage.EN.code) AppLanguage.HI.code else AppLanguage.EN.code
        viewModelScope.launch {
            repository.updateLabProfile(currentProfile.copy(language = nextLang))
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to switch language" }
        }
    }

    fun updateLabProfile(profile: LabProfile, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            repository.updateLabProfile(profile)
                .onSuccess {
                    _feedbackMessage.value = "Lab profile updated"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update lab profile" }
            _busy.value = false
        }
    }

    fun savePatient(patient: Patient, isEdit: Boolean, onSaved: (Patient) -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            val regNo = if (!isEdit && patient.regNo.isBlank()) nextPatientRegNo() else patient.regNo
            val regDate = if (patient.registrationDate.isBlank()) todayDate() else patient.registrationDate
            val sampleDate = if (patient.sampleCollectionDate.isBlank()) nowDateTime() else patient.sampleCollectionDate
            val normalized = patient.copy(
                regNo = regNo,
                registrationDate = regDate,
                sampleCollectionDate = sampleDate
            )
            repository.savePatient(normalized, isEdit)
                .onSuccess { docId ->
                    _feedbackMessage.value = if (isEdit) "Patient updated" else "Patient registered: $regNo"
                    onSaved(normalized.copy(id = docId))
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to save patient" }
            _busy.value = false
        }
    }

    fun updatePatientSampleStatus(patientId: String, status: String) {
        viewModelScope.launch {
            repository.updatePatientSampleStatus(patientId, status, nowDateTime())
                .onSuccess { _feedbackMessage.value = "Sample status updated" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update sample" }
        }
    }

    fun createOrdersAndBill(
        patient: Patient,
        selectedTests: List<TestCatalogItem>,
        discount: Double,
        paidAmount: Double,
        paymentMode: String,
        notes: String,
        onSuccess: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val billNo = nextBillNumber()
            repository.createOrdersAndBill(
                patient = patient,
                selectedTests = selectedTests,
                billNumber = billNo,
                billDate = todayDate(),
                discount = discount,
                paidAmount = paidAmount,
                paymentMode = paymentMode,
                notes = notes
            ).onSuccess { billId ->
                _feedbackMessage.value = "Bill $billNo & ${selectedTests.size} test order(s) created"
                onSuccess(billId)
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to create bill"
            }
            _busy.value = false
        }
    }

    fun saveLabOrderResults(
        orderId: String,
        results: List<ReportResultEntry>,
        remarks: String,
        onSuccess: () -> Unit = {}
    ) {
        val profile = (labProfileState.value as? UiState.Success)?.data ?: LabProfile()
        viewModelScope.launch {
            _busy.value = true
            repository.saveLabOrderResults(
                orderId = orderId,
                results = results,
                remarks = remarks,
                enteredBy = profile.technologistName.ifBlank { "Lab Technologist" },
                reportDate = nowDateTime()
            ).onSuccess {
                _feedbackMessage.value = "Results saved (Awaiting Pathologist Approval)"
                onSuccess()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to save results"
            }
            _busy.value = false
        }
    }

    fun approveLabOrder(
        orderId: String,
        pin: String,
        remarks: String,
        onSuccess: () -> Unit = {}
    ) {
        val profile = (labProfileState.value as? UiState.Success)?.data ?: LabProfile()
        if (pin != profile.adminPin && _staffRole.value != StaffRole.ADMIN_PATHOLOGIST) {
            _feedbackMessage.value = "Invalid Pathologist Approval PIN"
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val approver = "${profile.pathologistName} (${profile.pathologistQualification})".trim()
            repository.approveLabOrder(
                orderId = orderId,
                approvedBy = approver.ifBlank { "Dr. Pathologist" },
                approvedAt = nowDateTime(),
                remarks = remarks
            ).onSuccess {
                _feedbackMessage.value = "Report approved & digitally signed"
                onSuccess()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Approval failed"
            }
            _busy.value = false
        }
    }

    fun reopenOrderForRevision(orderId: String, reason: String) {
        viewModelScope.launch {
            _busy.value = true
            repository.reopenApprovedOrder(orderId, reason)
                .onSuccess { _feedbackMessage.value = "Report reopened for correction" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to reopen report" }
            _busy.value = false
        }
    }

    fun updateOrderSampleStatus(orderId: String, status: String) {
        viewModelScope.launch {
            repository.updateOrderSampleStatus(orderId, status, nowDateTime())
                .onSuccess { _feedbackMessage.value = "Order sample status updated" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun recordBillPayment(
        bill: Bill,
        additionalPayment: Double,
        newDiscount: Double,
        paymentMode: String,
        notes: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            repository.recordBillPayment(bill, additionalPayment, newDiscount, paymentMode, notes)
                .onSuccess {
                    _feedbackMessage.value = "Payment recorded"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Payment failed" }
            _busy.value = false
        }
    }

    fun saveTestCatalogItem(item: TestCatalogItem, isEdit: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            repository.saveTestCatalogItem(item, isEdit)
                .onSuccess {
                    _feedbackMessage.value = "Test template saved"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to save test" }
            _busy.value = false
        }
    }

    fun resetDefaultTestCatalog() {
        viewModelScope.launch {
            _busy.value = true
            repository.seedCatalogTemplates()
                .onSuccess { _feedbackMessage.value = "99 Pathology Test Templates restored" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Restore failed" }
            _busy.value = false
        }
    }

    fun addExpense(expense: Expense, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            repository.addExpense(expense.copy(expenseDate = expense.expenseDate.ifBlank { todayDate() }))
                .onSuccess {
                    _feedbackMessage.value = "Expense added"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to add expense" }
            _busy.value = false
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
                .onSuccess { _feedbackMessage.value = "Expense removed" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to remove expense" }
        }
    }

    fun buildBackupJson(): String {
        val patients = (patientsState.value as? UiState.Success)?.data ?: emptyList()
        val orders = (labOrdersState.value as? UiState.Success)?.data ?: emptyList()
        val bills = (billsState.value as? UiState.Success)?.data ?: emptyList()
        val expenses = (expensesState.value as? UiState.Success)?.data ?: emptyList()
        return LabBackupHelper.exportToJsonString(patients, orders, bills, expenses)
    }

    fun restoreFromBackupJson(json: String) {
        viewModelScope.launch {
            _busy.value = true
            try {
                val parsed: LabBackupData = LabBackupHelper.parseFromJsonString(json)
                repository.restoreFromBackupPayload(parsed)
                    .onSuccess { count -> _feedbackMessage.value = "Restored $count records from backup" }
                    .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Restore failed" }
            } catch (e: Exception) {
                _feedbackMessage.value = "Invalid backup file: ${e.localizedMessage}"
            }
            _busy.value = false
        }
    }

    fun nextPatientRegNo(): String {
        val patients = (patientsState.value as? UiState.Success)?.data ?: emptyList()
        val year = SimpleDateFormat("yyyy", Locale.US).format(Date())
        val seq = patients.size + 1
        return "AJG-$year-${seq.toString().padStart(4, '0')}"
    }

    fun nextBillNumber(): String {
        val bills = (billsState.value as? UiState.Success)?.data ?: emptyList()
        val year = SimpleDateFormat("yyyy", Locale.US).format(Date())
        val seq = bills.size + 1
        return "BILL-$year-${seq.toString().padStart(4, '0')}"
    }

    companion object {
        private const val TAG = "LabViewModel"

        fun todayDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        fun nowDateTime(): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
    }
}
