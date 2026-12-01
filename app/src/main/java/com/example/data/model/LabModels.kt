package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TestCategory(val titleEn: String, val titleHi: String) {
    HEMATOLOGY("A. Hematology", "A. हेमेटोलॉजी (रक्त जांच)"),
    DENGUE("B. Dengue", "B. डेंगू जांच"),
    WIDAL_TYPHOID("C. Widal & Typhoid", "C. विडाल व टाइफाइड"),
    BIOCHEMISTRY("D. Biochemistry", "D. बायोकेमिस्ट्री"),
    THYROID("E. Thyroid", "E. थायराइड"),
    URINE("F. Urine", "F. मूत्र जांच (Urine)"),
    STOOL("G. Stool", "G. मल जांच (Stool)"),
    SEROLOGY("H. Serology / Immunology", "H. सीरोलॉजी / इम्यूनोलॉजी"),
    CARDIAC("I. Cardiac Profile", "I. कार्डियक प्रोफाइल"),
    INFECTION("J. Infection & Other", "J. संक्रमण व अन्य"),
    HORMONE("K. Hormone", "K. हार्मोन जांच"),
    OTHER("L. Microbiology / Cytology", "L. माइक्रोबायोलॉजी / अन्य जांच");

    companion object {
        fun fromRaw(raw: String?): TestCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class ReportFormat {
    TABULAR,
    CBC_DIFFERENTIAL,
    WIDAL_GRID,
    SEMEN_PANEL,
    DESCRIPTIVE,
    QUALITATIVE;

    companion object {
        fun fromRaw(raw: String?): ReportFormat =
            entries.firstOrNull { it.name == raw } ?: TABULAR
    }
}

enum class SampleStatus(val labelEn: String, val labelHi: String) {
    PENDING_SAMPLE("Sample Pending", "सैंपल लंबित"),
    COLLECTED("Sample Collected", "सैंपल संग्रहित"),
    IN_TESTING("In Testing", "जांच प्रक्रिया में"),
    REPORT_READY("Report Ready", "रिपोर्ट तैयार");

    companion object {
        fun fromRaw(raw: String?): SampleStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING_SAMPLE
    }
}

enum class ReportStatus(val labelEn: String, val labelHi: String) {
    PENDING("Pending Entry", "प्रविष्टि लंबित"),
    ENTERED("Awaiting Approval", "अनुमोदन लंबित"),
    APPROVED("Approved & Signed", "स्वीकृत व हस्ताक्षरित");

    companion object {
        fun fromRaw(raw: String?): ReportStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PaymentMode(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    CARD("Card"),
    MIXED("Mixed");

    companion object {
        fun fromRaw(raw: String?): PaymentMode =
            entries.firstOrNull { it.name == raw } ?: CASH
    }
}

enum class PaymentStatus(val labelEn: String, val labelHi: String) {
    PAID("Paid", "पूर्ण भुगतान"),
    PARTIAL("Partial", "आंशिक भुगतान"),
    UNPAID("Due / Unpaid", "बकाया");

    companion object {
        fun fromRaw(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: UNPAID
    }
}

enum class ExpenseCategory(val labelEn: String, val labelHi: String) {
    REAGENTS("Reagents & Kits", "रीएजेंट्स व किट्स"),
    SALARY("Staff Salary", "स्टाफ वेतन"),
    RENT_UTILITIES("Rent & Utilities", "किराया व बिजली"),
    EQUIPMENT("Equipment & Maintenance", "मशीन व रखरखाव"),
    OTHER("Other Expenses", "अन्य खर्च");

    companion object {
        fun fromRaw(raw: String?): ExpenseCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class StaffRole(val labelEn: String, val labelHi: String) {
    ADMIN_PATHOLOGIST("Pathologist / Admin", "पैथोलॉजिस्ट / एडमिन"),
    TECHNOLOGIST("Medical Technologist", "मेडिकल टेक्नोलॉजिस्ट")
}

@Keep
@IgnoreExtraProperties
data class LabProfile(
    @DocumentId val id: String = "main",
    val userId: String = "",
    val labName: String = "ASTHA JANCH GHAR",
    val tagline: String = "Complete Computerised Pathology & Diagnostic Centre",
    val address: String = "Hospital Road, Near Main Chowk, Bihar - 842001",
    val phone: String = "+91 98765 43210",
    val email: String = "asthajanchghar@diagnostics.in",
    val regNo: String = "REG/PATH/2026/AJG-108",
    val technologistName: String = "R. K. Verma (DMLT)",
    val technologistQualification: String = "Senior Lab Technologist",
    val pathologistName: String = "Dr. A. K. Sharma",
    val pathologistQualification: String = "MBBS, MD (Pathology)",
    val disclaimer: String = "This report is intended for clinical correlation by the referring physician. Results depend on sample quality and biological variation. Unauthorized modification is prohibited. Not valid for medico-legal purposes without original seal.",
    val language: String = "EN",
    val adminPin: String = "1234",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Patient(
    @DocumentId val id: String = "",
    val userId: String = "",
    val regNo: String = "",
    val name: String = "",
    val ageYears: Long = 0L,
    val ageUnit: String = "Years",
    val dob: String = "",
    val gender: String = "Male",
    val mobile: String = "",
    val address: String = "",
    val referredBy: String = "Self",
    val registrationDate: String = "",
    val sampleCollectionDate: String = "",
    val sampleStatus: String = "PENDING_COLLECTION",
    val clinicalHistory: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestParameterDef(
    val key: String = "",
    val name: String = "",
    val unit: String = "",
    val maleRefRange: String = "",
    val femaleRefRange: String = "",
    val childRefRange: String = "",
    val refMin: Double? = null,
    val refMax: Double? = null,
    val method: String = "",
    val section: String = ""
) {
    fun toFirestoreMap(): Map<String, Any> = buildMap {
        put("key", key)
        put("name", name)
        put("unit", unit)
        put("maleRefRange", maleRefRange)
        put("femaleRefRange", femaleRefRange)
        put("childRefRange", childRefRange)
        if (refMin != null) put("refMin", refMin)
        if (refMax != null) put("refMax", refMax)
        put("method", method)
        put("section", section)
    }

    fun resolveRefRange(ageYears: Long, ageUnit: String, gender: String): String {
        val isChild = (ageUnit == "Days" || ageUnit == "Months" || (ageUnit == "Years" && ageYears < 14L))
        if (isChild && childRefRange.isNotBlank()) return childRefRange
        return when (gender) {
            "Female" -> femaleRefRange.ifBlank { maleRefRange }
            else -> maleRefRange.ifBlank { femaleRefRange }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class TestCatalogItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val code: String = "",
    val name: String = "",
    val nameHi: String = "",
    val category: String = TestCategory.HEMATOLOGY.name,
    val price: Double = 0.0,
    val sampleType: String = "Whole Blood / Serum",
    val method: String = "Automated Analyzer",
    val reportFormat: String = ReportFormat.TABULAR.name,
    val parameters: List<TestParameterDef> = emptyList(),
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportResultEntry(
    val key: String = "",
    val name: String = "",
    val value: String = "",
    val unit: String = "",
    val refRange: String = "",
    val flag: String = "NORMAL",
    val method: String = "",
    val section: String = "",
    val refMin: Double? = null,
    val refMax: Double? = null
) {
    fun toFirestoreMap(): Map<String, Any> = buildMap {
        put("key", key)
        put("name", name)
        put("value", value)
        put("unit", unit)
        put("refRange", refRange)
        put("flag", flag)
        put("method", method)
        put("section", section)
        if (refMin != null) put("refMin", refMin)
        if (refMax != null) put("refMax", refMax)
    }
}

@Keep
@IgnoreExtraProperties
data class LabOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val patientId: String = "",
    val patientRegNo: String = "",
    val patientName: String = "",
    val patientAge: Long = 0L,
    val patientAgeUnit: String = "Years",
    val patientGender: String = "Male",
    val patientMobile: String = "",
    val referredBy: String = "Self",
    val testId: String = "",
    val testCode: String = "",
    val testName: String = "",
    val category: String = TestCategory.HEMATOLOGY.name,
    val reportFormat: String = ReportFormat.TABULAR.name,
    val sampleType: String = "",
    val method: String = "",
    val sampleCollectionDate: String = "",
    val sampleStatus: String = SampleStatus.PENDING_SAMPLE.name,
    val reportDate: String = "",
    val reportStatus: String = ReportStatus.PENDING.name,
    val results: List<ReportResultEntry> = emptyList(),
    val remarks: String = "",
    val enteredBy: String = "",
    val approvedBy: String = "",
    val approvedAt: String = "",
    val billId: String = "",
    val price: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BillLineItem(
    val testId: String = "",
    val testName: String = "",
    val price: Double = 0.0
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "testId" to testId,
        "testName" to testName,
        "price" to price
    )
}

@Keep
@IgnoreExtraProperties
data class Bill(
    @DocumentId val id: String = "",
    val userId: String = "",
    val billNumber: String = "",
    val patientId: String = "",
    val patientRegNo: String = "",
    val patientName: String = "",
    val patientMobile: String = "",
    val referredBy: String = "",
    val billDate: String = "",
    val items: List<BillLineItem> = emptyList(),
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val dueAmount: Double = 0.0,
    val paymentMode: String = PaymentMode.CASH.name,
    val paymentStatus: String = PaymentStatus.UNPAID.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Expense(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = ExpenseCategory.REAGENTS.name,
    val amount: Double = 0.0,
    val expenseDate: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun computeResultFlag(rawValue: String, refMin: Double?, refMax: Double?): String {
    val trimmed = rawValue.trim()
    if (trimmed.isEmpty()) return "PENDING"
    val lower = trimmed.lowercase()
    if (lower == "positive" || lower == "reactive" || lower == "detected" || lower == "present" || lower == "+++" || lower == "++") {
        return "POSITIVE"
    }
    if (lower == "negative" || lower == "non-reactive" || lower == "not detected" || lower == "absent" || lower == "nil") {
        return "NORMAL"
    }
    val num = trimmed.toDoubleOrNull() ?: return "NORMAL"
    if (refMin != null && num < refMin) return "LOW"
    if (refMax != null && num > refMax) return "HIGH"
    return "NORMAL"
}
