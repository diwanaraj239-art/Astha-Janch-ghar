package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.Bill
import com.example.data.model.BillLineItem
import com.example.data.model.DefaultTestCatalog
import com.example.data.model.Expense
import com.example.data.model.LabOrder
import com.example.data.model.LabProfile
import com.example.data.model.Patient
import com.example.data.model.ReportResultEntry
import com.example.data.model.ReportStatus
import com.example.data.model.SampleStatus
import com.example.data.model.TestCatalogItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LabRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> observeSubcollection(
        collectionName: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$collectionName"
        emitAll(
            db.collection("users").document(uid).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLabProfile(): Flow<LabProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid/lab_profile/main"
        emitAll(
            db.collection("users").document(uid).collection("lab_profile").document("main")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(LabProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePatients(): Flow<List<Patient>> = observeSubcollection("patients", Patient::class.java)
    fun observeTestCatalog(): Flow<List<TestCatalogItem>> = observeSubcollection("test_catalog", TestCatalogItem::class.java)
    fun observeLabOrders(): Flow<List<LabOrder>> = observeSubcollection("lab_orders", LabOrder::class.java)
    fun observeBills(): Flow<List<Bill>> = observeSubcollection("bills", Bill::class.java)
    fun observeExpenses(): Flow<List<Expense>> = observeSubcollection("expenses", Expense::class.java)

    suspend fun ensureDefaultDataSeeded(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val profilePath = "users/$uid/lab_profile/main"
        return try {
            val profileRef = db.collection("users").document(uid).collection("lab_profile").document("main")
            val profileSnap = profileRef.get().await()
            if (!profileSnap.exists()) {
                val defaults = LabProfile(userId = uid)
                val payload = mapOf(
                    "userId" to uid,
                    "labName" to defaults.labName,
                    "tagline" to defaults.tagline,
                    "address" to defaults.address,
                    "phone" to defaults.phone,
                    "email" to defaults.email,
                    "regNo" to defaults.regNo,
                    "technologistName" to defaults.technologistName,
                    "technologistQualification" to defaults.technologistQualification,
                    "pathologistName" to defaults.pathologistName,
                    "pathologistQualification" to defaults.pathologistQualification,
                    "disclaimer" to defaults.disclaimer,
                    "language" to defaults.language,
                    "adminPin" to defaults.adminPin,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                profileRef.set(payload).await()
            }

            val catalogRef = db.collection("users").document(uid).collection("test_catalog")
            val existingCatalog = catalogRef.limit(1).get().await()
            if (existingCatalog.isEmpty) {
                seedCatalogTemplates(uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun seedCatalogTemplates(uidParam: String? = null): Result<Unit> {
        var path = "users/unknown/test_catalog"
        return try {
            val uid = uidParam ?: requireUserId()
            path = "users/$uid/test_catalog"
            val catalogRef = db.collection("users").document(uid).collection("test_catalog")
            val templates = DefaultTestCatalog.allTemplates
            val batch = db.batch()
            for (item in templates) {
                val docRef = catalogRef.document(item.code)
                val payload = mapOf(
                    "userId" to uid,
                    "code" to item.code,
                    "name" to item.name,
                    "nameHi" to item.nameHi,
                    "category" to item.category,
                    "price" to item.price,
                    "sampleType" to item.sampleType,
                    "method" to item.method,
                    "reportFormat" to item.reportFormat,
                    "parameters" to item.parameters.map { it.toFirestoreMap() },
                    "active" to item.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLabProfile(profile: LabProfile): Result<Unit> {
        var path = "users/unknown/lab_profile/main"
        return try {
            val uid = requireUserId()
            path = "users/$uid/lab_profile/main"
            val ref = db.collection("users").document(uid).collection("lab_profile").document("main")
            ref.update(
                mapOf(
                    "labName" to profile.labName.trim().take(100).ifBlank { "ASTHA JANCH GHAR" },
                    "tagline" to profile.tagline.trim().take(150),
                    "address" to profile.address.trim().take(300),
                    "phone" to profile.phone.trim().take(30),
                    "email" to profile.email.trim().take(100),
                    "regNo" to profile.regNo.trim().take(60),
                    "technologistName" to profile.technologistName.trim().take(100),
                    "technologistQualification" to profile.technologistQualification.trim().take(100),
                    "pathologistName" to profile.pathologistName.trim().take(100),
                    "pathologistQualification" to profile.pathologistQualification.trim().take(100),
                    "disclaimer" to profile.disclaimer.trim().take(500),
                    "language" to if (profile.language == "HI") "HI" else "EN",
                    "adminPin" to profile.adminPin.trim().take(20).ifBlank { "1234" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePatient(patient: Patient, isEdit: Boolean): Result<String> {
        var path = "users/unknown/patients"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("patients")
            val docRef = if (isEdit && patient.id.isNotBlank()) colRef.document(patient.id) else colRef.document()
            path = docRef.path
            if (isEdit && patient.id.isNotBlank()) {
                docRef.update(
                    mapOf(
                        "name" to patient.name.trim().take(100),
                        "ageYears" to patient.ageYears.coerceIn(0L, 150L),
                        "ageUnit" to patient.ageUnit,
                        "dob" to patient.dob.trim().take(20),
                        "gender" to patient.gender,
                        "mobile" to patient.mobile.trim().take(20),
                        "address" to patient.address.trim().take(250),
                        "referredBy" to patient.referredBy.trim().take(100).ifBlank { "Self" },
                        "sampleCollectionDate" to patient.sampleCollectionDate.trim().take(30),
                        "sampleStatus" to patient.sampleStatus,
                        "clinicalHistory" to patient.clinicalHistory.trim().take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "regNo" to patient.regNo.trim().take(40),
                    "name" to patient.name.trim().take(100),
                    "ageYears" to patient.ageYears.coerceIn(0L, 150L),
                    "ageUnit" to patient.ageUnit,
                    "dob" to patient.dob.trim().take(20),
                    "gender" to patient.gender,
                    "mobile" to patient.mobile.trim().take(20),
                    "address" to patient.address.trim().take(250),
                    "referredBy" to patient.referredBy.trim().take(100).ifBlank { "Self" },
                    "registrationDate" to patient.registrationDate.trim().take(20),
                    "sampleCollectionDate" to patient.sampleCollectionDate.trim().take(30),
                    "sampleStatus" to patient.sampleStatus,
                    "clinicalHistory" to patient.clinicalHistory.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isEdit) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePatientSampleStatus(patientId: String, status: String, sampleDate: String): Result<Unit> {
        var path = "users/unknown/patients/$patientId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("patients").document(patientId)
            path = ref.path
            ref.update(
                mapOf(
                    "sampleStatus" to status,
                    "sampleCollectionDate" to sampleDate.trim().take(30),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTestCatalogItem(item: TestCatalogItem, isEdit: Boolean): Result<Unit> {
        var path = "users/unknown/test_catalog"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("test_catalog")
            val safeId = item.code.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "_").take(40)
            val docRef = if (isEdit && item.id.isNotBlank()) col.document(item.id) else col.document(safeId.ifBlank { col.document().id })
            path = docRef.path
            if (isEdit && item.id.isNotBlank()) {
                docRef.update(
                    mapOf(
                        "code" to item.code.trim().take(40),
                        "name" to item.name.trim().take(120),
                        "nameHi" to item.nameHi.trim().take(160),
                        "category" to item.category,
                        "price" to item.price.coerceIn(0.0, 100000.0),
                        "sampleType" to item.sampleType.trim().take(80),
                        "method" to item.method.trim().take(120),
                        "reportFormat" to item.reportFormat,
                        "parameters" to item.parameters.take(30).map { it.toFirestoreMap() },
                        "active" to item.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "code" to item.code.trim().take(40),
                        "name" to item.name.trim().take(120),
                        "nameHi" to item.nameHi.trim().take(160),
                        "category" to item.category,
                        "price" to item.price.coerceIn(0.0, 100000.0),
                        "sampleType" to item.sampleType.trim().take(80),
                        "method" to item.method.trim().take(120),
                        "reportFormat" to item.reportFormat,
                        "parameters" to item.parameters.take(30).map { it.toFirestoreMap() },
                        "active" to item.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createOrdersAndBill(
        patient: Patient,
        selectedTests: List<TestCatalogItem>,
        billNumber: String,
        billDate: String,
        discount: Double,
        paidAmount: Double,
        paymentMode: String,
        notes: String
    ): Result<String> {
        var path = "users/unknown/bills"
        return try {
            val uid = requireUserId()
            require(selectedTests.isNotEmpty()) { "Select at least one diagnostic test." }
            val userDoc = db.collection("users").document(uid)
            val billRef = userDoc.collection("bills").document()
            path = billRef.path

            val subtotal = selectedTests.sumOf { it.price }
            val safeDiscount = discount.coerceIn(0.0, subtotal)
            val totalAmount = (subtotal - safeDiscount).coerceAtLeast(0.0)
            val safePaid = paidAmount.coerceIn(0.0, totalAmount)
            val dueAmount = (totalAmount - safePaid).coerceAtLeast(0.0)
            val paymentStatus = when {
                dueAmount <= 0.01 -> "PAID"
                safePaid > 0.0 -> "PARTIAL"
                else -> "UNPAID"
            }

            val batch = db.batch()
            val billPayload = mapOf(
                "userId" to uid,
                "billNumber" to billNumber,
                "patientId" to patient.id,
                "patientRegNo" to patient.regNo,
                "patientName" to patient.name,
                "patientMobile" to patient.mobile,
                "referredBy" to patient.referredBy.ifBlank { "Self" },
                "billDate" to billDate,
                "items" to selectedTests.take(30).map {
                    BillLineItem(it.id, it.name, it.price).toFirestoreMap()
                },
                "subtotal" to subtotal,
                "discount" to safeDiscount,
                "totalAmount" to totalAmount,
                "paidAmount" to safePaid,
                "dueAmount" to dueAmount,
                "paymentMode" to paymentMode,
                "paymentStatus" to paymentStatus,
                "notes" to notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(billRef, billPayload)

            for (test in selectedTests.take(30)) {
                val orderRef = userDoc.collection("lab_orders").document()
                val initialResults = test.parameters.take(30).map { param ->
                    ReportResultEntry(
                        key = param.key,
                        name = param.name,
                        value = "",
                        unit = param.unit,
                        refRange = param.resolveRefRange(patient.ageYears, patient.ageUnit, patient.gender),
                        flag = "PENDING",
                        method = param.method.ifBlank { test.method },
                        section = param.section,
                        refMin = param.refMin,
                        refMax = param.refMax
                    ).toFirestoreMap()
                }
                val orderPayload = mapOf(
                    "userId" to uid,
                    "patientId" to patient.id,
                    "patientRegNo" to patient.regNo,
                    "patientName" to patient.name,
                    "patientAge" to patient.ageYears,
                    "patientAgeUnit" to patient.ageUnit,
                    "patientGender" to patient.gender,
                    "patientMobile" to patient.mobile,
                    "referredBy" to patient.referredBy.ifBlank { "Self" },
                    "testId" to test.id,
                    "testCode" to test.code,
                    "testName" to test.name,
                    "category" to test.category,
                    "reportFormat" to test.reportFormat,
                    "sampleType" to test.sampleType,
                    "method" to test.method,
                    "sampleCollectionDate" to patient.sampleCollectionDate,
                    "sampleStatus" to SampleStatus.COLLECTED.name,
                    "reportDate" to "",
                    "reportStatus" to ReportStatus.PENDING.name,
                    "results" to initialResults,
                    "remarks" to "",
                    "enteredBy" to "",
                    "approvedBy" to "",
                    "approvedAt" to "",
                    "billId" to billRef.id,
                    "price" to test.price,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(orderRef, orderPayload)
            }
            batch.commit().await()
            Result.success(billRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLabOrderResults(
        orderId: String,
        results: List<ReportResultEntry>,
        remarks: String,
        enteredBy: String,
        reportDate: String
    ): Result<Unit> {
        var path = "users/unknown/lab_orders/$orderId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("lab_orders").document(orderId)
            path = ref.path
            ref.update(
                mapOf(
                    "results" to results.take(30).map { it.toFirestoreMap() },
                    "remarks" to remarks.trim().take(1000),
                    "enteredBy" to enteredBy.trim().take(100),
                    "reportDate" to reportDate.trim().take(30),
                    "reportStatus" to ReportStatus.ENTERED.name,
                    "sampleStatus" to SampleStatus.IN_TESTING.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun approveLabOrder(
        orderId: String,
        approvedBy: String,
        approvedAt: String,
        remarks: String
    ): Result<Unit> {
        var path = "users/unknown/lab_orders/$orderId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("lab_orders").document(orderId)
            path = ref.path
            ref.update(
                mapOf(
                    "reportStatus" to ReportStatus.APPROVED.name,
                    "approvedBy" to approvedBy.trim().take(100),
                    "approvedAt" to approvedAt.trim().take(30),
                    "sampleStatus" to SampleStatus.REPORT_READY.name,
                    "reportDate" to approvedAt.trim().take(30),
                    "remarks" to remarks.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun reopenApprovedOrder(orderId: String, revisionNote: String): Result<Unit> {
        var path = "users/unknown/lab_orders/$orderId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("lab_orders").document(orderId)
            path = ref.path
            ref.update(
                mapOf(
                    "reportStatus" to ReportStatus.ENTERED.name,
                    "remarks" to revisionNote.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderSampleStatus(orderId: String, sampleStatus: String, sampleDate: String): Result<Unit> {
        var path = "users/unknown/lab_orders/$orderId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("lab_orders").document(orderId)
            path = ref.path
            ref.update(
                mapOf(
                    "sampleStatus" to sampleStatus,
                    "sampleCollectionDate" to sampleDate.trim().take(30),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordBillPayment(
        bill: Bill,
        additionalPayment: Double,
        newDiscount: Double,
        paymentMode: String,
        notes: String
    ): Result<Unit> {
        var path = "users/unknown/bills/${bill.id}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bills").document(bill.id)
            path = ref.path
            val safeDiscount = newDiscount.coerceIn(0.0, bill.subtotal)
            val totalAmount = (bill.subtotal - safeDiscount).coerceAtLeast(0.0)
            val newPaid = (bill.paidAmount + additionalPayment).coerceIn(0.0, totalAmount)
            val newDue = (totalAmount - newPaid).coerceAtLeast(0.0)
            val status = when {
                newDue <= 0.01 -> "PAID"
                newPaid > 0.0 -> "PARTIAL"
                else -> "UNPAID"
            }
            ref.update(
                mapOf(
                    "discount" to safeDiscount,
                    "totalAmount" to totalAmount,
                    "paidAmount" to newPaid,
                    "dueAmount" to newDue,
                    "paymentMode" to paymentMode,
                    "paymentStatus" to status,
                    "notes" to notes.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addExpense(expense: Expense): Result<Unit> {
        var path = "users/unknown/expenses"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("expenses").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to expense.title.trim().take(120),
                    "category" to expense.category,
                    "amount" to expense.amount.coerceIn(0.01, 10000000.0),
                    "expenseDate" to expense.expenseDate.trim().take(20),
                    "notes" to expense.notes.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(expenseId: String): Result<Unit> {
        var path = "users/unknown/expenses/$expenseId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("expenses").document(expenseId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun restoreFromBackupPayload(backup: LabBackupData): Result<Int> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            path = userDoc.path
            var restoredCount = 0

            // 1. Patients MUST be written first so lab_orders & bills security rule `exists(.../patients/...)` passes!
            for (chunk in backup.patients.chunked(400)) {
                val batch = db.batch()
                for (p in chunk) {
                    val docId = p.id.ifBlank { userDoc.collection("patients").document().id }
                    batch.set(
                        userDoc.collection("patients").document(docId),
                        mapOf(
                            "userId" to uid,
                            "regNo" to p.regNo,
                            "name" to p.name,
                            "ageYears" to p.ageYears,
                            "ageUnit" to p.ageUnit,
                            "dob" to p.dob,
                            "gender" to p.gender,
                            "mobile" to p.mobile,
                            "address" to p.address,
                            "referredBy" to p.referredBy,
                            "registrationDate" to p.registrationDate,
                            "sampleCollectionDate" to p.sampleCollectionDate,
                            "sampleStatus" to p.sampleStatus,
                            "clinicalHistory" to p.clinicalHistory,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    restoredCount++
                }
                batch.commit().await()
            }

            // 2. Lab Orders
            for (chunk in backup.orders.chunked(400)) {
                val batch = db.batch()
                for (o in chunk) {
                    val docId = o.id.ifBlank { userDoc.collection("lab_orders").document().id }
                    batch.set(
                        userDoc.collection("lab_orders").document(docId),
                        mapOf(
                            "userId" to uid,
                            "patientId" to o.patientId,
                            "patientRegNo" to o.patientRegNo,
                            "patientName" to o.patientName,
                            "patientAge" to o.patientAge,
                            "patientAgeUnit" to o.patientAgeUnit,
                            "patientGender" to o.patientGender,
                            "patientMobile" to o.patientMobile,
                            "referredBy" to o.referredBy,
                            "testId" to o.testId,
                            "testCode" to o.testCode,
                            "testName" to o.testName,
                            "category" to o.category,
                            "reportFormat" to o.reportFormat,
                            "sampleType" to o.sampleType,
                            "method" to o.method,
                            "sampleCollectionDate" to o.sampleCollectionDate,
                            "sampleStatus" to o.sampleStatus,
                            "reportDate" to o.reportDate,
                            "reportStatus" to o.reportStatus,
                            "results" to o.results.map { it.toFirestoreMap() },
                            "remarks" to o.remarks,
                            "enteredBy" to o.enteredBy,
                            "approvedBy" to o.approvedBy,
                            "approvedAt" to o.approvedAt,
                            "billId" to o.billId,
                            "price" to o.price,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    restoredCount++
                }
                batch.commit().await()
            }

            // 3. Bills
            for (chunk in backup.bills.chunked(400)) {
                val batch = db.batch()
                for (b in chunk) {
                    val docId = b.id.ifBlank { userDoc.collection("bills").document().id }
                    batch.set(
                        userDoc.collection("bills").document(docId),
                        mapOf(
                            "userId" to uid,
                            "billNumber" to b.billNumber,
                            "patientId" to b.patientId,
                            "patientRegNo" to b.patientRegNo,
                            "patientName" to b.patientName,
                            "patientMobile" to b.patientMobile,
                            "referredBy" to b.referredBy,
                            "billDate" to b.billDate,
                            "items" to b.items.map { it.toFirestoreMap() },
                            "subtotal" to b.subtotal,
                            "discount" to b.discount,
                            "totalAmount" to b.totalAmount,
                            "paidAmount" to b.paidAmount,
                            "dueAmount" to b.dueAmount,
                            "paymentMode" to b.paymentMode,
                            "paymentStatus" to b.paymentStatus,
                            "notes" to b.notes,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    restoredCount++
                }
                batch.commit().await()
            }

            // 4. Expenses
            for (chunk in backup.expenses.chunked(400)) {
                val batch = db.batch()
                for (e in chunk) {
                    val docId = e.id.ifBlank { userDoc.collection("expenses").document().id }
                    batch.set(
                        userDoc.collection("expenses").document(docId),
                        mapOf(
                            "userId" to uid,
                            "title" to e.title,
                            "category" to e.category,
                            "amount" to e.amount,
                            "expenseDate" to e.expenseDate,
                            "notes" to e.notes,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    restoredCount++
                }
                batch.commit().await()
            }

            Result.success(restoredCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
