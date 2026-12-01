package com.example.data.model

internal fun biochemistryThyroidUrineStoolTemplates(): List<TestCatalogItem> = listOf(
    // D. BIOCHEMISTRY REPORTS
    tmpl("FBS", "Blood Sugar Fasting (FBS)", "फास्टिंग ब्लड शुगर (FBS)", TestCategory.BIOCHEMISTRY, 80.0, "Fluoride Plasma (Fasting)", "GOD-POD Enzymatic", params = listOf(
        p("fbs", "Fasting Blood Glucose", "mg/dL", "70 - 100", "70 - 100", "70 - 100", 70.0, 100.0)
    )),
    tmpl("PPBS", "Blood Sugar PP (Post Prandial)", "पोस्ट प्रैंडियल ब्लड शुगर (PP)", TestCategory.BIOCHEMISTRY, 80.0, "Fluoride Plasma (2 hr Post Meal)", "GOD-POD Enzymatic", params = listOf(
        p("ppbs", "Post Prandial Blood Glucose", "mg/dL", "70 - 140", "70 - 140", "70 - 140", 70.0, 140.0)
    )),
    tmpl("RBS", "Random Blood Sugar (RBS)", "रैंडम ब्लड शुगर (RBS)", TestCategory.BIOCHEMISTRY, 80.0, "Fluoride Plasma", "GOD-POD Enzymatic", params = listOf(
        p("rbs", "Random Blood Glucose", "mg/dL", "70 - 140", "70 - 140", "70 - 140", 70.0, 140.0)
    )),
    tmpl("HBA1C", "HbA1c (Glycosylated Hemoglobin)", "एचबीए1सी (HbA1c)", TestCategory.BIOCHEMISTRY, 450.0, "EDTA Whole Blood", "HPLC / Immunoturbidimetry", params = listOf(
        p("hba1c", "HbA1c", "%", "4.0 - 5.6 (Non-Diabetic)", "4.0 - 5.6 (Non-Diabetic)", "4.0 - 5.6", 4.0, 5.6),
        p("eag", "Estimated Average Glucose (eAG)", "mg/dL", "70 - 114", "70 - 114", "70 - 114", 70.0, 114.0)
    )),
    tmpl("LFT", "Liver Function Test (LFT)", "लिवर फंक्शन टेस्ट (LFT)", TestCategory.BIOCHEMISTRY, 550.0, "Serum", "Fully Automated Biochemistry Analyzer", params = listOf(
        p("bili_total", "Bilirubin Total", "mg/dL", "0.2 - 1.2", "0.2 - 1.2", "0.2 - 1.2", 0.2, 1.2, "Diazo / DPD", "Bilirubin"),
        p("bili_direct", "Bilirubin Direct (Conjugated)", "mg/dL", "0.0 - 0.3", "0.0 - 0.3", "0.0 - 0.3", 0.0, 0.3, "Diazo / DPD", "Bilirubin"),
        p("bili_indirect", "Bilirubin Indirect (Unconjugated)", "mg/dL", "0.1 - 0.9", "0.1 - 0.9", "0.1 - 0.9", 0.1, 0.9, "Calculated", "Bilirubin"),
        p("sgot", "SGOT (AST)", "U/L", "5 - 40", "5 - 35", "10 - 50", 5.0, 40.0, "IFCC Kinetic", "Liver Enzymes"),
        p("sgpt", "SGPT (ALT)", "U/L", "5 - 45", "5 - 35", "5 - 40", 5.0, 45.0, "IFCC Kinetic", "Liver Enzymes"),
        p("alp", "Alkaline Phosphatase (ALP)", "U/L", "40 - 130", "35 - 105", "100 - 350", 35.0, 130.0, "pNPP Kinetic", "Liver Enzymes"),
        p("total_protein", "Total Protein", "g/dL", "6.4 - 8.3", "6.4 - 8.3", "6.0 - 8.0", 6.4, 8.3, "Biuret", "Proteins"),
        p("albumin", "Serum Albumin", "g/dL", "3.5 - 5.2", "3.5 - 5.2", "3.5 - 5.0", 3.5, 5.2, "BCG Dye Binding", "Proteins"),
        p("globulin", "Serum Globulin", "g/dL", "2.0 - 3.5", "2.0 - 3.5", "2.0 - 3.5", 2.0, 3.5, "Calculated", "Proteins"),
        p("ag_ratio", "A : G Ratio", "Ratio", "1.1 - 2.2", "1.1 - 2.2", "1.1 - 2.2", 1.1, 2.2, "Calculated", "Proteins")
    )),
    tmpl("KFT", "Kidney Function Test (KFT / RFT)", "किडनी फंक्शन टेस्ट (KFT)", TestCategory.BIOCHEMISTRY, 550.0, "Serum", "Automated Biochemistry & ISE", params = listOf(
        p("urea", "Blood Urea", "mg/dL", "15 - 45", "15 - 45", "10 - 40", 15.0, 45.0, "Urease GLDH", "Renal Markers"),
        p("bun", "Blood Urea Nitrogen (BUN)", "mg/dL", "7 - 20", "7 - 20", "5 - 18", 7.0, 20.0, "Calculated", "Renal Markers"),
        p("creatinine", "Serum Creatinine", "mg/dL", "0.7 - 1.3", "0.5 - 1.1", "0.3 - 0.8", 0.5, 1.3, "Modified Jaffe", "Renal Markers"),
        p("uric_acid", "Serum Uric Acid", "mg/dL", "3.5 - 7.2", "2.6 - 6.0", "2.0 - 5.5", 2.6, 7.2, "Uricase PAP", "Renal Markers"),
        p("sodium", "Serum Sodium (Na+)", "mmol/L", "135 - 145", "135 - 145", "135 - 145", 135.0, 145.0, "ISE", "Electrolytes"),
        p("potassium", "Serum Potassium (K+)", "mmol/L", "3.5 - 5.1", "3.5 - 5.1", "3.5 - 5.1", 3.5, 5.1, "ISE", "Electrolytes"),
        p("chloride", "Serum Chloride (Cl-)", "mmol/L", "98 - 107", "98 - 107", "98 - 107", 98.0, 107.0, "ISE", "Electrolytes"),
        p("calcium", "Serum Calcium", "mg/dL", "8.5 - 10.2", "8.5 - 10.2", "8.8 - 10.8", 8.5, 10.2, "Arsenazo III", "Minerals")
    )),
    tmpl("LIPID", "Lipid Profile", "लिपिड प्रोफाइल", TestCategory.BIOCHEMISTRY, 550.0, "Serum (12 hr Fasting)", "Automated Enzymatic Colorimetry", params = listOf(
        p("chol_total", "Total Cholesterol", "mg/dL", "< 200", "< 200", "< 170", 0.0, 200.0),
        p("triglycerides", "Triglycerides", "mg/dL", "< 150", "< 150", "< 130", 0.0, 150.0),
        p("hdl", "HDL Cholesterol (Good)", "mg/dL", "> 40", "> 50", "> 45", 40.0, 100.0),
        p("ldl", "LDL Cholesterol (Direct/Calc)", "mg/dL", "< 100", "< 100", "< 110", 0.0, 100.0),
        p("vldl", "VLDL Cholesterol", "mg/dL", "5 - 30", "5 - 30", "5 - 30", 5.0, 30.0),
        p("chol_hdl", "Total Cholesterol / HDL Ratio", "Ratio", "< 4.5", "< 4.0", "< 4.0", 0.0, 4.5)
    )),
    tmpl("UREA", "Blood Urea", "ब्लड यूरिया", TestCategory.BIOCHEMISTRY, 120.0, "Serum", "Urease GLDH", params = listOf(
        p("urea", "Blood Urea", "mg/dL", "15 - 45", "15 - 45", "10 - 40", 15.0, 45.0)
    )),
    tmpl("CREATININE", "Serum Creatinine", "सीरम क्रिएटिनिन", TestCategory.BIOCHEMISTRY, 150.0, "Serum", "Modified Jaffe / Enzymatic", params = listOf(
        p("creatinine", "Serum Creatinine", "mg/dL", "0.7 - 1.3", "0.5 - 1.1", "0.3 - 0.8", 0.5, 1.3)
    )),
    tmpl("URIC_ACID", "Serum Uric Acid", "सीरम यूरिक एसिड", TestCategory.BIOCHEMISTRY, 150.0, "Serum", "Uricase PAP", params = listOf(
        p("uric_acid", "Serum Uric Acid", "mg/dL", "3.5 - 7.2", "2.6 - 6.0", "2.0 - 5.5", 2.6, 7.2)
    )),
    tmpl("BILIRUBIN", "Bilirubin (Total / Direct / Indirect)", "बिलीरुबिन (T/D/I)", TestCategory.BIOCHEMISTRY, 200.0, "Serum", "Diazo / DPD", params = listOf(
        p("bili_total", "Bilirubin Total", "mg/dL", "0.2 - 1.2", "0.2 - 1.2", "0.2 - 1.2", 0.2, 1.2),
        p("bili_direct", "Bilirubin Direct", "mg/dL", "0.0 - 0.3", "0.0 - 0.3", "0.0 - 0.3", 0.0, 0.3),
        p("bili_indirect", "Bilirubin Indirect", "mg/dL", "0.1 - 0.9", "0.1 - 0.9", "0.1 - 0.9", 0.1, 0.9)
    )),
    tmpl("SGOT_SGPT", "SGOT / SGPT (AST / ALT)", "SGOT / SGPT लिवर एंजाइम", TestCategory.BIOCHEMISTRY, 250.0, "Serum", "IFCC Kinetic UV", params = listOf(
        p("sgot", "SGOT (AST)", "U/L", "5 - 40", "5 - 35", "10 - 50", 5.0, 40.0),
        p("sgpt", "SGPT (ALT)", "U/L", "5 - 45", "5 - 35", "5 - 40", 5.0, 45.0)
    )),
    tmpl("ALP", "Alkaline Phosphatase (ALP)", "अल्कलाइन फॉस्फेटेज (ALP)", TestCategory.BIOCHEMISTRY, 180.0, "Serum", "pNPP Kinetic", params = listOf(
        p("alp", "Alkaline Phosphatase", "U/L", "40 - 130", "35 - 105", "100 - 350", 35.0, 130.0)
    )),
    tmpl("TOTAL_PROTEIN", "Total Protein", "टोटल प्रोटीन", TestCategory.BIOCHEMISTRY, 150.0, "Serum", "Biuret", params = listOf(
        p("total_protein", "Total Protein", "g/dL", "6.4 - 8.3", "6.4 - 8.3", "6.0 - 8.0", 6.4, 8.3)
    )),
    tmpl("ALBUMIN", "Serum Albumin", "सीरम एल्ब्यूमिन", TestCategory.BIOCHEMISTRY, 150.0, "Serum", "BCG Dye Binding", params = listOf(
        p("albumin", "Serum Albumin", "g/dL", "3.5 - 5.2", "3.5 - 5.2", "3.5 - 5.0", 3.5, 5.2)
    )),
    tmpl("GLOBULIN", "Serum Globulin", "सीरम ग्लोबुलिन", TestCategory.BIOCHEMISTRY, 150.0, "Serum", "Calculated (Total Protein - Albumin)", params = listOf(
        p("globulin", "Serum Globulin", "g/dL", "2.0 - 3.5", "2.0 - 3.5", "2.0 - 3.5", 2.0, 3.5)
    )),
    tmpl("CALCIUM", "Serum Calcium", "सीरम कैल्शियम", TestCategory.BIOCHEMISTRY, 180.0, "Serum", "Arsenazo III", params = listOf(
        p("calcium", "Serum Calcium", "mg/dL", "8.5 - 10.2", "8.5 - 10.2", "8.8 - 10.8", 8.5, 10.2)
    )),
    tmpl("PHOSPHORUS", "Serum Phosphorus", "सीरम फॉस्फोरस", TestCategory.BIOCHEMISTRY, 200.0, "Serum", "Phosphomolybdate UV", params = listOf(
        p("phosphorus", "Inorganic Phosphorus", "mg/dL", "2.5 - 4.5", "2.5 - 4.5", "4.0 - 7.0", 2.5, 4.5)
    )),
    tmpl("SODIUM", "Serum Sodium (Na+)", "सीरम सोडियम (Na+)", TestCategory.BIOCHEMISTRY, 180.0, "Serum", "Ion Selective Electrode (ISE)", params = listOf(
        p("sodium", "Serum Sodium (Na+)", "mmol/L", "135 - 145", "135 - 145", "135 - 145", 135.0, 145.0)
    )),
    tmpl("POTASSIUM", "Serum Potassium (K+)", "सीरम पोटैशियम (K+)", TestCategory.BIOCHEMISTRY, 180.0, "Serum", "Ion Selective Electrode (ISE)", params = listOf(
        p("potassium", "Serum Potassium (K+)", "mmol/L", "3.5 - 5.1", "3.5 - 5.1", "3.5 - 5.1", 3.5, 5.1)
    )),
    tmpl("CHLORIDE", "Serum Chloride (Cl-)", "सीरम क्लोराइड (Cl-)", TestCategory.BIOCHEMISTRY, 180.0, "Serum", "Ion Selective Electrode (ISE)", params = listOf(
        p("chloride", "Serum Chloride (Cl-)", "mmol/L", "98 - 107", "98 - 107", "98 - 107", 98.0, 107.0)
    )),
    tmpl("AMYLASE", "Serum Amylase", "सीरम एमाइलेज", TestCategory.BIOCHEMISTRY, 350.0, "Serum", "CNPG3 Kinetic", params = listOf(
        p("amylase", "Serum Amylase", "U/L", "28 - 100", "28 - 100", "28 - 100", 28.0, 100.0)
    )),
    tmpl("LIPASE", "Serum Lipase", "सीरम लाइपेज", TestCategory.BIOCHEMISTRY, 450.0, "Serum", "Enzymatic Colorimetric", params = listOf(
        p("lipase", "Serum Lipase", "U/L", "13 - 60", "13 - 60", "13 - 60", 13.0, 60.0)
    )),

    // E. THYROID REPORTS
    tmpl("T3", "T3 (Total Triiodothyronine)", "टी3 (T3) जांच", TestCategory.THYROID, 200.0, "Serum", "CLIA / ELISA", params = listOf(
        p("t3", "Total T3", "ng/dL", "80 - 200", "80 - 200", "90 - 240", 80.0, 200.0)
    )),
    tmpl("T4", "T4 (Total Thyroxine)", "टी4 (T4) जांच", TestCategory.THYROID, 200.0, "Serum", "CLIA / ELISA", params = listOf(
        p("t4", "Total T4", "µg/dL", "5.1 - 14.1", "5.1 - 14.1", "6.0 - 15.0", 5.1, 14.1)
    )),
    tmpl("TSH", "TSH (Thyroid Stimulating Hormone)", "टीएसएच (TSH) जांच", TestCategory.THYROID, 250.0, "Serum", "Chemiluminescence (CLIA)", params = listOf(
        p("tsh", "TSH (Ultrasensitive)", "µIU/mL", "0.35 - 4.94", "0.35 - 4.94", "0.50 - 6.00", 0.35, 4.94)
    )),
    tmpl("FT3", "FT3 (Free Triiodothyronine)", "फ्री टी3 (FT3)", TestCategory.THYROID, 350.0, "Serum", "Chemiluminescence (CLIA)", params = listOf(
        p("ft3", "Free T3 (FT3)", "pg/mL", "2.0 - 4.4", "2.0 - 4.4", "2.3 - 5.0", 2.0, 4.4)
    )),
    tmpl("FT4", "FT4 (Free Thyroxine)", "फ्री टी4 (FT4)", TestCategory.THYROID, 350.0, "Serum", "Chemiluminescence (CLIA)", params = listOf(
        p("ft4", "Free T4 (FT4)", "ng/dL", "0.89 - 1.76", "0.89 - 1.76", "0.90 - 1.90", 0.89, 1.76)
    )),
    tmpl("THYROID_PROFILE", "Thyroid Profile (T3, T4, TSH)", "थायराइड प्रोफाइल (T3, T4, TSH)", TestCategory.THYROID, 500.0, "Serum", "Chemiluminescence (CLIA)", params = listOf(
        p("t3", "Total T3 (Triiodothyronine)", "ng/dL", "80 - 200", "80 - 200", "90 - 240", 80.0, 200.0),
        p("t4", "Total T4 (Thyroxine)", "µg/dL", "5.1 - 14.1", "5.1 - 14.1", "6.0 - 15.0", 5.1, 14.1),
        p("tsh", "TSH (Thyroid Stimulating Hormone)", "µIU/mL", "0.35 - 4.94", "0.35 - 4.94", "0.50 - 6.00", 0.35, 4.94)
    )),

    // F. URINE REPORTS
    tmpl("URINE_RM", "Urine Routine & Microscopy (R/M)", "यूरिन रूटीन व माइक्रोस्कोपी", TestCategory.URINE, 120.0, "Midstream Urine (20 mL)", "Strip Chemistry & Microscopy", params = listOf(
        p("u_color", "Color", "", "Pale Yellow", section = "Physical Examination"),
        p("u_app", "Appearance", "", "Clear", section = "Physical Examination"),
        p("u_sg", "Specific Gravity", "", "1.005 - 1.030", "1.005 - 1.030", "1.005 - 1.030", 1.005, 1.030, section = "Physical Examination"),
        p("u_ph", "Reaction (pH)", "", "5.0 - 8.0", "5.0 - 8.0", "5.0 - 8.0", 5.0, 8.0, section = "Physical Examination"),
        p("u_prot", "Urine Protein (Albumin)", "", "Absent / Nil", section = "Chemical Examination"),
        p("u_sugar", "Urine Sugar (Glucose)", "", "Absent / Nil", section = "Chemical Examination"),
        p("u_ketone", "Ketone Bodies", "", "Absent / Negative", section = "Chemical Examination"),
        p("u_bili", "Bile Salts / Pigments", "", "Absent", section = "Chemical Examination"),
        p("u_urobili", "Urobilinogen", "", "Normal", section = "Chemical Examination"),
        p("u_pus", "Pus Cells (Leukocytes)", "/hpf", "0 - 5", "0 - 5", "0 - 5", 0.0, 5.0, section = "Microscopic Examination"),
        p("u_rbc", "Red Blood Cells (RBCs)", "/hpf", "0 - 2", "0 - 2", "0 - 2", 0.0, 2.0, section = "Microscopic Examination"),
        p("u_epi", "Epithelial Cells", "/hpf", "0 - 5", "0 - 8", "0 - 5", 0.0, 8.0, section = "Microscopic Examination"),
        p("u_casts", "Casts & Crystals", "", "Absent", section = "Microscopic Examination"),
        p("u_bact", "Bacteria / Yeast", "", "Absent", section = "Microscopic Examination")
    )),
    tmpl("UPT", "Urine Pregnancy Test (UPT)", "यूरिन प्रेग्नेंसी टेस्ट", TestCategory.URINE, 150.0, "First Morning Urine", "Rapid Immunochromatography (hCG)", ReportFormat.QUALITATIVE, listOf(
        p("upt", "Urine hCG (Pregnancy Test)", "", "Negative / Positive")
    )),
    tmpl("URINE_PROTEIN", "Urine Protein", "यूरिन प्रोटीन", TestCategory.URINE, 100.0, "Urine", "Sulfosalicylic Acid / Dipstick", ReportFormat.QUALITATIVE, listOf(
        p("u_protein", "Urine Protein", "", "Absent / Nil")
    )),
    tmpl("URINE_SUGAR", "Urine Sugar", "यूरिन शुगर", TestCategory.URINE, 80.0, "Urine", "Benedict's / GOD-POD Strip", ReportFormat.QUALITATIVE, listOf(
        p("u_sugar", "Urine Sugar", "", "Absent / Nil")
    )),
    tmpl("URINE_CULTURE", "Urine Culture & Sensitivity", "यूरिन कल्चर व सेंसिटिविटी", TestCategory.URINE, 600.0, "Sterile Midstream Urine", "CLED / MacConkey Agar Culture", ReportFormat.DESCRIPTIVE, listOf(
        p("organism", "Organism Isolated", "", "No significant growth after 48 hrs"),
        p("colony_count", "Colony Count", "CFU/mL", "< 10,000 CFU/mL (Insignificant)"),
        p("sensitive", "Sensitive Antibiotics", "", "As per Kirby-Bauer disc diffusion"),
        p("resistant", "Resistant Antibiotics", "", "Specify if growth present")
    )),
    tmpl("URINE_ALBUMIN", "Urine Microalbumin", "यूरिन माइक्रोएल्ब्यूमिन", TestCategory.URINE, 450.0, "Random / 24hr Urine", "Immunoturbidimetry", params = listOf(
        p("u_microalb", "Urine Microalbumin", "mg/L", "< 20", "< 20", "< 20", 0.0, 20.0)
    )),

    // G. STOOL REPORTS
    tmpl("STOOL_RE", "Stool Routine Examination", "मल रूटीन जांच (Stool R/E)", TestCategory.STOOL, 120.0, "Fresh Stool Sample", "Macroscopic & Chemical", params = listOf(
        p("s_color", "Color", "", "Brown / Yellowish Brown"),
        p("s_cons", "Consistency", "", "Formed / Semi-formed"),
        p("s_mucus", "Mucus", "", "Absent"),
        p("s_blood", "Visible Blood", "", "Absent"),
        p("s_ph", "pH", "", "6.5 - 7.5"),
        p("s_red", "Reducing Substances", "", "Negative")
    )),
    tmpl("STOOL_MICRO", "Stool Microscopy", "मल माइक्रोस्कोपी", TestCategory.STOOL, 150.0, "Fresh Stool Sample", "Saline & Iodine Wet Mount", params = listOf(
        p("s_ova", "Ova / Helminth Eggs", "", "None seen"),
        p("s_cysts", "Protozoan Cysts / Trophozoites", "", "None seen"),
        p("s_pus", "Pus Cells", "/hpf", "0 - 3", "0 - 3", "0 - 3", 0.0, 3.0),
        p("s_rbc", "RBCs", "/hpf", "Absent"),
        p("s_undigested", "Undigested Food Particles", "", "Few")
    )),
    tmpl("STOOL_OCCULT", "Stool Occult Blood", "मल ऑकल्ट ब्लड", TestCategory.STOOL, 200.0, "Fresh Stool Sample", "Fecal Immunochemical / Guaiac", ReportFormat.QUALITATIVE, listOf(
        p("occult", "Occult Blood", "", "Negative")
    )),
    tmpl("STOOL_CULTURE", "Stool Culture & Sensitivity", "मल कल्चर जांच", TestCategory.STOOL, 650.0, "Fresh Stool in Sterile Container", "MacConkey / XLD / TCBS Culture", ReportFormat.DESCRIPTIVE, listOf(
        p("s_org", "Enteric Pathogen Isolated", "", "No Salmonella / Shigella / Vibrio isolated"),
        p("s_sens", "Antibiotic Sensitivity", "", "Not applicable if normal flora")
    ))
)
