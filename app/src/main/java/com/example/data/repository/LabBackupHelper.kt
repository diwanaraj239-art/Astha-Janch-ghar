package com.example.data.repository

import com.example.data.model.Bill
import com.example.data.model.BillLineItem
import com.example.data.model.Expense
import com.example.data.model.LabOrder
import com.example.data.model.Patient
import com.example.data.model.ReportResultEntry
import org.json.JSONArray
import org.json.JSONObject

data class LabBackupData(
    val patients: List<Patient>,
    val orders: List<LabOrder>,
    val bills: List<Bill>,
    val expenses: List<Expense>
)

object LabBackupHelper {
    fun exportToJsonString(
        patients: List<Patient>,
        orders: List<LabOrder>,
        bills: List<Bill>,
        expenses: List<Expense>
    ): String {
        val root = JSONObject()
        root.put("app", "ASTHA JANCH GHAR")
        root.put("version", 1)

        val patientsArr = JSONArray()
        patients.forEach { p ->
            patientsArr.put(JSONObject().apply {
                put("id", p.id)
                put("regNo", p.regNo)
                put("name", p.name)
                put("ageYears", p.ageYears)
                put("ageUnit", p.ageUnit)
                put("dob", p.dob)
                put("gender", p.gender)
                put("mobile", p.mobile)
                put("address", p.address)
                put("referredBy", p.referredBy)
                put("registrationDate", p.registrationDate)
                put("sampleCollectionDate", p.sampleCollectionDate)
                put("sampleStatus", p.sampleStatus)
                put("clinicalHistory", p.clinicalHistory)
            })
        }
        root.put("patients", patientsArr)

        val ordersArr = JSONArray()
        orders.forEach { o ->
            ordersArr.put(JSONObject().apply {
                put("id", o.id)
                put("patientId", o.patientId)
                put("patientRegNo", o.patientRegNo)
                put("patientName", o.patientName)
                put("patientAge", o.patientAge)
                put("patientAgeUnit", o.patientAgeUnit)
                put("patientGender", o.patientGender)
                put("patientMobile", o.patientMobile)
                put("referredBy", o.referredBy)
                put("testId", o.testId)
                put("testCode", o.testCode)
                put("testName", o.testName)
                put("category", o.category)
                put("reportFormat", o.reportFormat)
                put("sampleType", o.sampleType)
                put("method", o.method)
                put("sampleCollectionDate", o.sampleCollectionDate)
                put("sampleStatus", o.sampleStatus)
                put("reportDate", o.reportDate)
                put("reportStatus", o.reportStatus)
                put("remarks", o.remarks)
                put("enteredBy", o.enteredBy)
                put("approvedBy", o.approvedBy)
                put("approvedAt", o.approvedAt)
                put("billId", o.billId)
                put("price", o.price)
                val resArr = JSONArray()
                o.results.forEach { r ->
                    resArr.put(JSONObject().apply {
                        put("key", r.key)
                        put("name", r.name)
                        put("value", r.value)
                        put("unit", r.unit)
                        put("refRange", r.refRange)
                        put("flag", r.flag)
                        put("method", r.method)
                        put("section", r.section)
                        if (r.refMin != null) put("refMin", r.refMin)
                        if (r.refMax != null) put("refMax", r.refMax)
                    })
                }
                put("results", resArr)
            })
        }
        root.put("orders", ordersArr)

        val billsArr = JSONArray()
        bills.forEach { b ->
            billsArr.put(JSONObject().apply {
                put("id", b.id)
                put("billNumber", b.billNumber)
                put("patientId", b.patientId)
                put("patientRegNo", b.patientRegNo)
                put("patientName", b.patientName)
                put("patientMobile", b.patientMobile)
                put("referredBy", b.referredBy)
                put("billDate", b.billDate)
                put("subtotal", b.subtotal)
                put("discount", b.discount)
                put("totalAmount", b.totalAmount)
                put("paidAmount", b.paidAmount)
                put("dueAmount", b.dueAmount)
                put("paymentMode", b.paymentMode)
                put("paymentStatus", b.paymentStatus)
                put("notes", b.notes)
                val itemsArr = JSONArray()
                b.items.forEach { item ->
                    itemsArr.put(JSONObject().apply {
                        put("testId", item.testId)
                        put("testName", item.testName)
                        put("price", item.price)
                    })
                }
                put("items", itemsArr)
            })
        }
        root.put("bills", billsArr)

        val expArr = JSONArray()
        expenses.forEach { e ->
            expArr.put(JSONObject().apply {
                put("id", e.id)
                put("title", e.title)
                put("category", e.category)
                put("amount", e.amount)
                put("expenseDate", e.expenseDate)
                put("notes", e.notes)
            })
        }
        root.put("expenses", expArr)

        return root.toString(2)
    }

    fun parseFromJsonString(json: String): LabBackupData {
        val root = JSONObject(json)
        val patients = mutableListOf<Patient>()
        val pArr = root.optJSONArray("patients") ?: JSONArray()
        for (i in 0 until pArr.length()) {
            val obj = pArr.getJSONObject(i)
            patients += Patient(
                id = obj.optString("id"),
                regNo = obj.optString("regNo"),
                name = obj.optString("name"),
                ageYears = obj.optLong("ageYears", 0L),
                ageUnit = obj.optString("ageUnit", "Years"),
                dob = obj.optString("dob"),
                gender = obj.optString("gender", "Male"),
                mobile = obj.optString("mobile"),
                address = obj.optString("address"),
                referredBy = obj.optString("referredBy", "Self"),
                registrationDate = obj.optString("registrationDate"),
                sampleCollectionDate = obj.optString("sampleCollectionDate"),
                sampleStatus = obj.optString("sampleStatus", "PENDING_COLLECTION"),
                clinicalHistory = obj.optString("clinicalHistory")
            )
        }

        val orders = mutableListOf<LabOrder>()
        val oArr = root.optJSONArray("orders") ?: JSONArray()
        for (i in 0 until oArr.length()) {
            val obj = oArr.getJSONObject(i)
            val resList = mutableListOf<ReportResultEntry>()
            val rArr = obj.optJSONArray("results") ?: JSONArray()
            for (j in 0 until rArr.length()) {
                val r = rArr.getJSONObject(j)
                resList += ReportResultEntry(
                    key = r.optString("key"),
                    name = r.optString("name"),
                    value = r.optString("value"),
                    unit = r.optString("unit"),
                    refRange = r.optString("refRange"),
                    flag = r.optString("flag", "NORMAL"),
                    method = r.optString("method"),
                    section = r.optString("section"),
                    refMin = if (r.has("refMin")) r.optDouble("refMin") else null,
                    refMax = if (r.has("refMax")) r.optDouble("refMax") else null
                )
            }
            orders += LabOrder(
                id = obj.optString("id"),
                patientId = obj.optString("patientId"),
                patientRegNo = obj.optString("patientRegNo"),
                patientName = obj.optString("patientName"),
                patientAge = obj.optLong("patientAge", 0L),
                patientAgeUnit = obj.optString("patientAgeUnit", "Years"),
                patientGender = obj.optString("patientGender", "Male"),
                patientMobile = obj.optString("patientMobile"),
                referredBy = obj.optString("referredBy", "Self"),
                testId = obj.optString("testId"),
                testCode = obj.optString("testCode"),
                testName = obj.optString("testName"),
                category = obj.optString("category"),
                reportFormat = obj.optString("reportFormat", "TABULAR"),
                sampleType = obj.optString("sampleType"),
                method = obj.optString("method"),
                sampleCollectionDate = obj.optString("sampleCollectionDate"),
                sampleStatus = obj.optString("sampleStatus", "COLLECTED"),
                reportDate = obj.optString("reportDate"),
                reportStatus = obj.optString("reportStatus", "PENDING"),
                results = resList,
                remarks = obj.optString("remarks"),
                enteredBy = obj.optString("enteredBy"),
                approvedBy = obj.optString("approvedBy"),
                approvedAt = obj.optString("approvedAt"),
                billId = obj.optString("billId"),
                price = obj.optDouble("price", 0.0)
            )
        }

        val bills = mutableListOf<Bill>()
        val bArr = root.optJSONArray("bills") ?: JSONArray()
        for (i in 0 until bArr.length()) {
            val obj = bArr.getJSONObject(i)
            val itemsList = mutableListOf<BillLineItem>()
            val iArr = obj.optJSONArray("items") ?: JSONArray()
            for (j in 0 until iArr.length()) {
                val itObj = iArr.getJSONObject(j)
                itemsList += BillLineItem(
                    testId = itObj.optString("testId"),
                    testName = itObj.optString("testName"),
                    price = itObj.optDouble("price", 0.0)
                )
            }
            bills += Bill(
                id = obj.optString("id"),
                billNumber = obj.optString("billNumber"),
                patientId = obj.optString("patientId"),
                patientRegNo = obj.optString("patientRegNo"),
                patientName = obj.optString("patientName"),
                patientMobile = obj.optString("patientMobile"),
                referredBy = obj.optString("referredBy"),
                billDate = obj.optString("billDate"),
                items = itemsList,
                subtotal = obj.optDouble("subtotal", 0.0),
                discount = obj.optDouble("discount", 0.0),
                totalAmount = obj.optDouble("totalAmount", 0.0),
                paidAmount = obj.optDouble("paidAmount", 0.0),
                dueAmount = obj.optDouble("dueAmount", 0.0),
                paymentMode = obj.optString("paymentMode", "CASH"),
                paymentStatus = obj.optString("paymentStatus", "PAID"),
                notes = obj.optString("notes")
            )
        }

        val expenses = mutableListOf<Expense>()
        val eArr = root.optJSONArray("expenses") ?: JSONArray()
        for (i in 0 until eArr.length()) {
            val obj = eArr.getJSONObject(i)
            expenses += Expense(
                id = obj.optString("id"),
                title = obj.optString("title"),
                category = obj.optString("category", "OTHER"),
                amount = obj.optDouble("amount", 0.0),
                expenseDate = obj.optString("expenseDate"),
                notes = obj.optString("notes")
            )
        }

        return LabBackupData(patients, orders, bills, expenses)
    }
}
