package com.example.data.model

internal fun p(
    key: String,
    name: String,
    unit: String,
    male: String,
    female: String = male,
    child: String = male,
    min: Double? = null,
    max: Double? = null,
    method: String = "",
    section: String = ""
) = TestParameterDef(
    key = key,
    name = name,
    unit = unit,
    maleRefRange = male,
    femaleRefRange = female,
    childRefRange = child,
    refMin = min,
    refMax = max,
    method = method,
    section = section
)

internal fun tmpl(
    code: String,
    name: String,
    nameHi: String,
    category: TestCategory,
    price: Double,
    sampleType: String,
    method: String,
    format: ReportFormat = ReportFormat.TABULAR,
    params: List<TestParameterDef>
) = TestCatalogItem(
    id = code,
    code = code,
    name = name,
    nameHi = nameHi,
    category = category.name,
    price = price,
    sampleType = sampleType,
    method = method,
    reportFormat = format.name,
    parameters = params,
    active = true
)

internal fun hematologyDengueWidalTemplates(): List<TestCatalogItem> = listOf(
    // A. HEMATOLOGY REPORTS
    tmpl(
        code = "CBC",
        name = "Complete Blood Count (CBC)",
        nameHi = "संपूर्ण रक्त गणना (CBC)",
        category = TestCategory.HEMATOLOGY,
        price = 350.0,
        sampleType = "EDTA Whole Blood (2 mL)",
        method = "Automated 5-Part Hematology Analyzer",
        format = ReportFormat.CBC_DIFFERENTIAL,
        params = listOf(
            p("hb", "Hemoglobin (Hb)", "g/dL", "13.0 - 17.0", "12.0 - 15.0", "11.0 - 14.5", 12.0, 17.0, "SLS Hemoglobin", "RBC & Hemoglobin"),
            p("rbc", "Total RBC Count", "million/µL", "4.5 - 5.9", "3.8 - 5.2", "4.0 - 5.5", 3.8, 5.9, "Impedance / Hydrodynamic", "RBC & Hemoglobin"),
            p("pcv", "Hematocrit (PCV / HCT)", "%", "40.0 - 50.0", "36.0 - 46.0", "34.0 - 44.0", 36.0, 50.0, "Calculated / Pulse Height", "RBC & Hemoglobin"),
            p("mcv", "MCV (Mean Corpuscular Volume)", "fL", "80.0 - 100.0", "80.0 - 100.0", "75.0 - 95.0", 80.0, 100.0, "Calculated", "RBC Indices"),
            p("mch", "MCH (Mean Corpuscular Hb)", "pg", "27.0 - 32.0", "27.0 - 32.0", "25.0 - 31.0", 27.0, 32.0, "Calculated", "RBC Indices"),
            p("mchc", "MCHC", "g/dL", "31.5 - 35.5", "31.5 - 35.5", "31.0 - 35.0", 31.5, 35.5, "Calculated", "RBC Indices"),
            p("rdw_cv", "RDW-CV", "%", "11.5 - 14.5", "11.5 - 14.5", "11.5 - 14.5", 11.5, 14.5, "Calculated", "RBC Indices"),
            p("tlc", "Total Leukocyte Count (TLC)", "/µL", "4,000 - 11,000", "4,000 - 11,000", "5,000 - 14,000", 4000.0, 11000.0, "Flow Cytometry", "WBC & Differential Count (DLC)"),
            p("neutrophils", "Neutrophils", "%", "40 - 75", "40 - 75", "30 - 65", 40.0, 75.0, "Microscopy / Flow Cytometry", "WBC & Differential Count (DLC)"),
            p("lymphocytes", "Lymphocytes", "%", "20 - 45", "20 - 45", "25 - 60", 20.0, 45.0, "Microscopy / Flow Cytometry", "WBC & Differential Count (DLC)"),
            p("monocytes", "Monocytes", "%", "2 - 10", "2 - 10", "2 - 10", 2.0, 10.0, "Microscopy / Flow Cytometry", "WBC & Differential Count (DLC)"),
            p("eosinophils", "Eosinophils", "%", "1 - 6", "1 - 6", "1 - 6", 1.0, 6.0, "Microscopy / Flow Cytometry", "WBC & Differential Count (DLC)"),
            p("basophils", "Basophils", "%", "0 - 2", "0 - 2", "0 - 2", 0.0, 2.0, "Microscopy / Flow Cytometry", "WBC & Differential Count (DLC)"),
            p("anc", "Absolute Neutrophil Count", "/µL", "2,000 - 7,500", "2,000 - 7,500", "1,500 - 7,000", 2000.0, 7500.0, "Calculated", "Absolute Counts"),
            p("alc", "Absolute Lymphocyte Count", "/µL", "1,000 - 4,000", "1,000 - 4,000", "1,500 - 6,500", 1000.0, 4000.0, "Calculated", "Absolute Counts"),
            p("aec", "Absolute Eosinophil Count", "/µL", "40 - 440", "40 - 440", "40 - 440", 40.0, 440.0, "Calculated", "Absolute Counts"),
            p("platelets", "Platelet Count", "lakh/µL", "1.50 - 4.50", "1.50 - 4.50", "1.50 - 4.50", 1.5, 4.5, "Impedance / Optical", "Platelet Indices"),
            p("mpv", "MPV (Mean Platelet Volume)", "fL", "7.5 - 11.5", "7.5 - 11.5", "7.5 - 11.5", 7.5, 11.5, "Automated", "Platelet Indices")
        )
    ),
    tmpl("CBC_MINI", "Complete Blood Count (Basic)", "सामान्य सीबीसी जांच", TestCategory.HEMATOLOGY, 250.0, "EDTA Whole Blood", "Automated Analyzer", ReportFormat.CBC_DIFFERENTIAL, listOf(
        p("hb", "Hemoglobin (Hb)", "g/dL", "13.0 - 17.0", "12.0 - 15.0", "11.0 - 14.5", 12.0, 17.0, "SLS Hemoglobin", "Primary"),
        p("tlc", "Total Leukocyte Count (TLC)", "/µL", "4,000 - 11,000", "4,000 - 11,000", "5,000 - 14,000", 4000.0, 11000.0, "Flow Cytometry", "Primary"),
        p("neutrophils", "Neutrophils", "%", "40 - 75", "40 - 75", "30 - 65", 40.0, 75.0, "Microscopy", "DLC"),
        p("lymphocytes", "Lymphocytes", "%", "20 - 45", "20 - 45", "25 - 60", 20.0, 45.0, "Microscopy", "DLC"),
        p("eosinophils", "Eosinophils", "%", "1 - 6", "1 - 6", "1 - 6", 1.0, 6.0, "Microscopy", "DLC"),
        p("monocytes", "Monocytes", "%", "2 - 10", "2 - 10", "2 - 10", 2.0, 10.0, "Microscopy", "DLC"),
        p("platelets", "Platelet Count", "lakh/µL", "1.50 - 4.50", "1.50 - 4.50", "1.50 - 4.50", 1.5, 4.5, "Impedance", "Platelets")
    )),
    tmpl("HB", "Hemoglobin (HB)", "हीमोग्लोबिन (HB)", TestCategory.HEMATOLOGY, 100.0, "EDTA Whole Blood", "Cyanmethemoglobin / SLS", params = listOf(
        p("hb", "Hemoglobin (Hb)", "g/dL", "13.0 - 17.0", "12.0 - 15.0", "11.0 - 14.5", 12.0, 17.0)
    )),
    tmpl("TLC", "Total Leukocyte Count (TLC)", "टीएलसी (श्वेत रक्त कण)", TestCategory.HEMATOLOGY, 120.0, "EDTA Whole Blood", "Neubauer / Automated", params = listOf(
        p("tlc", "Total Leukocyte Count (TLC)", "/µL", "4,000 - 11,000", "4,000 - 11,000", "5,000 - 14,000", 4000.0, 11000.0)
    )),
    tmpl("DLC", "Differential Leukocyte Count (DLC)", "डीएलसी जांच", TestCategory.HEMATOLOGY, 150.0, "EDTA Whole Blood", "Leishman Stain Microscopy", params = listOf(
        p("neutrophils", "Neutrophils", "%", "40 - 75", "40 - 75", "30 - 65", 40.0, 75.0),
        p("lymphocytes", "Lymphocytes", "%", "20 - 45", "20 - 45", "25 - 60", 20.0, 45.0),
        p("eosinophils", "Eosinophils", "%", "1 - 6", "1 - 6", "1 - 6", 1.0, 6.0),
        p("monocytes", "Monocytes", "%", "2 - 10", "2 - 10", "2 - 10", 2.0, 10.0),
        p("basophils", "Basophils", "%", "0 - 2", "0 - 2", "0 - 2", 0.0, 2.0)
    )),
    tmpl("RBC", "Total RBC Count", "आरबीसी काउंट", TestCategory.HEMATOLOGY, 120.0, "EDTA Whole Blood", "Impedance Method", params = listOf(
        p("rbc", "Total RBC Count", "million/µL", "4.5 - 5.9", "3.8 - 5.2", "4.0 - 5.5", 3.8, 5.9)
    )),
    tmpl("PLATELET", "Platelet Count", "प्लेटलेट काउंट", TestCategory.HEMATOLOGY, 150.0, "EDTA Whole Blood", "Automated Impedance / Microscopy", params = listOf(
        p("platelets", "Platelet Count", "lakh/µL", "1.50 - 4.50", "1.50 - 4.50", "1.50 - 4.50", 1.5, 4.5)
    )),
    tmpl("ESR", "ESR (Erythrocyte Sedimentation Rate)", "ईएसआर (ESR)", TestCategory.HEMATOLOGY, 100.0, "EDTA / Citrate Blood", "Westergren Method", params = listOf(
        p("esr", "ESR (1st Hour)", "mm/hr", "0 - 15", "0 - 20", "0 - 10", 0.0, 20.0)
    )),
    tmpl("PCV", "PCV / Hematocrit", "पीसीवी / हेमेटोक्रिट", TestCategory.HEMATOLOGY, 120.0, "EDTA Whole Blood", "Automated / Microhematocrit", params = listOf(
        p("pcv", "Packed Cell Volume (PCV)", "%", "40.0 - 50.0", "36.0 - 46.0", "34.0 - 44.0", 36.0, 50.0)
    )),
    tmpl("RBC_INDICES", "MCV, MCH, MCHC (Red Cell Indices)", "रेड सेल इंडिसेस (MCV/MCH/MCHC)", TestCategory.HEMATOLOGY, 180.0, "EDTA Whole Blood", "Automated Hematology", params = listOf(
        p("mcv", "MCV", "fL", "80.0 - 100.0", "80.0 - 100.0", "75.0 - 95.0", 80.0, 100.0),
        p("mch", "MCH", "pg", "27.0 - 32.0", "27.0 - 32.0", "25.0 - 31.0", 27.0, 32.0),
        p("mchc", "MCHC", "g/dL", "31.5 - 35.5", "31.5 - 35.5", "31.0 - 35.0", 31.5, 35.5)
    )),
    tmpl("PBS", "Peripheral Blood Smear (PBS)", "पेरिफेरल ब्लड स्मीयर", TestCategory.HEMATOLOGY, 250.0, "EDTA Whole Blood Smear", "Leishman Stain Microscopy", ReportFormat.DESCRIPTIVE, listOf(
        p("rbc_morph", "RBC Morphology", "", "Normocytic Normochromic"),
        p("wbc_morph", "WBC Morphology", "", "Normal count and maturity"),
        p("plt_morph", "Platelets on Smear", "", "Adequate"),
        p("parasites", "Hemoparasites", "", "None seen"),
        p("impression", "Smear Impression", "", "Correlate clinically")
    )),
    tmpl("RETIC", "Reticulocyte Count", "रेटिकुलोसाइट काउंट", TestCategory.HEMATOLOGY, 220.0, "EDTA Whole Blood", "Supravital Brilliant Cresyl Blue Stain", params = listOf(
        p("retic_pct", "Reticulocyte Count", "%", "0.5 - 2.5", "0.5 - 2.5", "0.5 - 2.5", 0.5, 2.5)
    )),
    tmpl("AEC", "Absolute Eosinophil Count (AEC)", "एब्सोल्यूट इओसिनोफिल काउंट", TestCategory.HEMATOLOGY, 150.0, "EDTA Whole Blood", "Neubauer / Pilot's Solution", params = listOf(
        p("aec", "Absolute Eosinophil Count", "/µL", "40 - 440", "40 - 440", "40 - 440", 40.0, 440.0)
    )),
    tmpl("BLOOD_GROUP", "Blood Group & Rh Typing", "ब्लड ग्रुप व आरएच जांच", TestCategory.HEMATOLOGY, 100.0, "Whole Blood", "Slide / Tube Agglutination", ReportFormat.QUALITATIVE, listOf(
        p("abo", "ABO Blood Group", "", "A / B / AB / O"),
        p("rh", "Rh (D) Factor", "", "Positive / Negative")
    )),
    tmpl("COAG_PROFILE", "Coagulation Profile", "कोएगुलेशन प्रोफाइल", TestCategory.HEMATOLOGY, 650.0, "Citrated Plasma / Whole Blood", "Automated Coagulometer", params = listOf(
        p("bt", "Bleeding Time (BT)", "min", "2.0 - 7.0", "2.0 - 7.0", "2.0 - 7.0", 2.0, 7.0),
        p("ct", "Clotting Time (CT)", "min", "4.0 - 9.0", "4.0 - 9.0", "4.0 - 9.0", 4.0, 9.0),
        p("pt_test", "Prothrombin Time (Test)", "sec", "11.0 - 14.5", "11.0 - 14.5", "11.0 - 14.5", 11.0, 14.5),
        p("pt_ctrl", "Prothrombin Time (Control)", "sec", "12.0 - 13.5"),
        p("inr", "INR", "Ratio", "0.8 - 1.2", "0.8 - 1.2", "0.8 - 1.2", 0.8, 1.2),
        p("aptt", "APTT", "sec", "25.0 - 36.0", "25.0 - 36.0", "25.0 - 36.0", 25.0, 36.0)
    )),
    tmpl("PT_INR", "PT / INR (Prothrombin Time)", "पीटी / आईएनआर (PT/INR)", TestCategory.HEMATOLOGY, 300.0, "3.2% Sodium Citrate Plasma", "Optical Clot Detection", params = listOf(
        p("pt_test", "Prothrombin Time (Patient)", "sec", "11.0 - 14.5", "11.0 - 14.5", "11.0 - 14.5", 11.0, 14.5),
        p("pt_ctrl", "Prothrombin Time (Control)", "sec", "12.0 - 13.5"),
        p("inr", "INR", "Ratio", "0.8 - 1.2", "0.8 - 1.2", "0.8 - 1.2", 0.8, 1.2)
    )),
    tmpl("APTT", "APTT (Activated Partial Thromboplastin Time)", "एपीटीटी (APTT)", TestCategory.HEMATOLOGY, 350.0, "3.2% Sodium Citrate Plasma", "Photo-optical Clot Detection", params = listOf(
        p("aptt_patient", "APTT (Patient)", "sec", "25.0 - 36.0", "25.0 - 36.0", "25.0 - 36.0", 25.0, 36.0),
        p("aptt_ctrl", "APTT (Control)", "sec", "27.0 - 32.0")
    )),

    // B. DENGUE REPORTS
    tmpl("DENGUE_NS1", "Dengue NS1 Antigen", "डेंगू NS1 एंटीजन", TestCategory.DENGUE, 450.0, "Serum", "Immunochromatography / ELISA", ReportFormat.QUALITATIVE, listOf(
        p("ns1", "Dengue NS1 Antigen", "", "Negative / Non-Reactive")
    )),
    tmpl("DENGUE_IGG", "Dengue IgG Antibody", "डेंगू IgG एंटीबॉडी", TestCategory.DENGUE, 400.0, "Serum", "Rapid Card / ELISA", ReportFormat.QUALITATIVE, listOf(
        p("igg", "Dengue IgG Antibody", "", "Negative / Non-Reactive")
    )),
    tmpl("DENGUE_IGM", "Dengue IgM Antibody", "डेंगू IgM एंटीबॉडी", TestCategory.DENGUE, 400.0, "Serum", "Rapid Card / ELISA", ReportFormat.QUALITATIVE, listOf(
        p("igm", "Dengue IgM Antibody", "", "Negative / Non-Reactive")
    )),
    tmpl("DENGUE_PROFILE", "Dengue Profile (NS1 + IgG + IgM + Platelet)", "डेंगू संपूर्ण प्रोफाइल", TestCategory.DENGUE, 950.0, "Serum + EDTA Blood", "Rapid Combo + Hematology Analyzer", ReportFormat.TABULAR, listOf(
        p("ns1", "Dengue NS1 Antigen", "", "Negative"),
        p("igm", "Dengue IgM Antibody", "", "Negative"),
        p("igg", "Dengue IgG Antibody", "", "Negative"),
        p("platelets", "Platelet Count", "lakh/µL", "1.50 - 4.50", "1.50 - 4.50", "1.50 - 4.50", 1.5, 4.5)
    )),

    // C. WIDAL & TYPHOID REPORTS
    tmpl("WIDAL", "Widal Test (Slide / Tube)", "विडाल जांच (टाइफाइड)", TestCategory.WIDAL_TYPHOID, 150.0, "Serum", "Slide / Tube Agglutination", ReportFormat.WIDAL_GRID, listOf(
        p("typhi_o", "Salmonella Typhi 'O'", "Titre", "< 1:80 (Negative)"),
        p("typhi_h", "Salmonella Typhi 'H'", "Titre", "< 1:80 (Negative)"),
        p("para_ah", "Salmonella Paratyphi 'AH'", "Titre", "< 1:80 (Negative)"),
        p("para_bh", "Salmonella Paratyphi 'BH'", "Titre", "< 1:80 (Negative)"),
        p("widal_interp", "Clinical Interpretation", "", "Significant titre >= 1:160")
    )),
    tmpl("TYPHI_IGM", "Typhi Dot IgM", "टाइफी डॉट IgM", TestCategory.WIDAL_TYPHOID, 350.0, "Serum", "Dot EIA / Rapid Immunochromatography", ReportFormat.QUALITATIVE, listOf(
        p("typhi_igm", "Salmonella Typhi IgM", "", "Negative")
    )),
    tmpl("TYPHI_IGG", "Typhi Dot IgG", "टाइफी डॉट IgG", TestCategory.WIDAL_TYPHOID, 350.0, "Serum", "Dot EIA / Rapid Immunochromatography", ReportFormat.QUALITATIVE, listOf(
        p("typhi_igg", "Salmonella Typhi IgG", "", "Negative")
    ))
)
