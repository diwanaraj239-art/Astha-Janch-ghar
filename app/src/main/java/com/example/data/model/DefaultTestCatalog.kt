package com.example.data.model

object DefaultTestCatalog {
    val allTemplates: List<TestCatalogItem> by lazy {
        hematologyDengueWidalTemplates() +
            biochemistryThyroidUrineStoolTemplates() +
            serologyCardiacHormoneOtherTemplates()
    }
}
