package com.example.data.model

internal fun serologyCardiacHormoneOtherTemplates(): List<TestCatalogItem> = listOf(
    // H. SEROLOGY / IMMUNOLOGY
    tmpl("CRP", "CRP (C-Reactive Protein Quantitative)", "सीआरपी (CRP) जांच", TestCategory.SEROLOGY, 350.0, "Serum", "Immunoturbidimetry", params = listOf(
        p("crp", "C-Reactive Protein (CRP)", "mg/L", "< 6.0", "< 6.0", "< 6.0", 0.0, 6.0)
    )),
    tmpl("RA_FACTOR", "RA Factor (Rheumatoid Factor)", "आरए फैक्टर (गठिया जांच)", TestCategory.SEROLOGY, 300.0, "Serum", "Latex Agglutination / Turbidimetry", params = listOf(
        p("ra", "Rheumatoid Factor (RF)", "IU/mL", "< 14.0 (Negative)", "< 14.0 (Negative)", "< 14.0", 0.0, 14.0)
    )),
    tmpl("ASO", "ASO Titre (Anti-Streptolysin O)", "एएसओ टाइटर (ASO)", TestCategory.SEROLOGY, 350.0, "Serum", "Latex Agglutination / Nephelometry", params = listOf(
        p("aso", "ASO Titre", "IU/mL", "< 200", "< 200", "< 150", 0.0, 200.0)
    )),
    tmpl("VDRL", "VDRL (Syphilis Screening)", "वीडीआरएल (VDRL) जांच", TestCategory.SEROLOGY, 200.0, "Serum", "RPR Flocculation", ReportFormat.QUALITATIVE, listOf(
        p("vdrl", "VDRL / RPR", "", "Non-Reactive")
    )),
    tmpl("HIV", "HIV I & II Screening", "एचआईवी I व II जांच", TestCategory.SEROLOGY, 350.0, "Serum", "Tri-Dot / Rapid ELISA", ReportFormat.QUALITATIVE, listOf(
        p("hiv", "HIV 1 & 2 Antibodies", "", "Non-Reactive")
    )),
    tmpl("HBSAG", "HBsAg (Hepatitis B)", "हेपेटाइटिस बी (HBsAg)", TestCategory.SEROLOGY, 250.0, "Serum", "Rapid Card / ELISA", ReportFormat.QUALITATIVE, listOf(
        p("hbsag", "HBsAg", "", "Non-Reactive")
    )),
    tmpl("ANTI_HCV", "Anti-HCV (Hepatitis C)", "हेपेटाइटिस सी (Anti-HCV)", TestCategory.SEROLOGY, 400.0, "Serum", "Rapid Immunochromatography / CLIA", ReportFormat.QUALITATIVE, listOf(
        p("hcv", "Anti-HCV Antibody", "", "Non-Reactive")
    )),
    tmpl("H_PYLORI", "H. Pylori Antigen / Antibody", "एच. पाइलोरी जांच", TestCategory.SEROLOGY, 500.0, "Serum / Stool", "Rapid Lateral Flow Assay", ReportFormat.QUALITATIVE, listOf(
        p("h_pylori", "Helicobacter pylori", "", "Negative")
    )),
    tmpl("VIT_D", "Vitamin D (25-OH Total)", "विटामिन डी (25-OH)", TestCategory.SEROLOGY, 950.0, "Serum", "Chemiluminescence (CLIA)", params = listOf(
        p("vit_d", "25-Hydroxy Vitamin D", "ng/mL", "30.0 - 100.0 (Sufficient)", "30.0 - 100.0 (Sufficient)", "30.0 - 100.0", 30.0, 100.0)
    )),
    tmpl("VIT_B12", "Vitamin B12", "विटामिन बी12 (B12)", TestCategory.SEROLOGY, 750.0, "Serum", "Chemiluminescence (CLIA)", params = listOf(
        p("vit_b12", "Vitamin B12 (Cyanocobalamin)", "pg/mL", "187 - 883", "187 - 883", "200 - 900", 187.0, 883.0)
    )),
    tmpl("FERRITIN", "Serum Ferritin", "सीरम फेरिटिन", TestCategory.SEROLOGY, 550.0, "Serum", "CLIA", params = listOf(
        p("ferritin", "Serum Ferritin", "ng/mL", "22 - 322", "10 - 291", "10 - 140", 10.0, 322.0)
    )),
    tmpl("IGE", "Total IgE", "टोटल आईजीई (एलर्जी जांच)", TestCategory.SEROLOGY, 600.0, "Serum", "Chemiluminescence (CLIA)", params = listOf(
        p("ige", "Total Serum IgE", "IU/mL", "< 100", "< 100", "< 60", 0.0, 100.0)
    )),

    // I. CARDIAC PROFILE
    tmpl("TROP_I", "Troponin I (Quantitative)", "ट्रोपोनिन I (हार्ट अटैक जांच)", TestCategory.CARDIAC, 800.0, "Serum / Heparin Plasma", "FIA / CLIA", params = listOf(
        p("trop_i", "Cardiac Troponin I", "ng/mL", "< 0.04", "< 0.04", "< 0.04", 0.0, 0.04)
    )),
    tmpl("TROP_T", "Troponin T", "ट्रोपोनिन T जांच", TestCategory.CARDIAC, 850.0, "Whole Blood / Serum", "ECLIA / Quantitative Rapid", params = listOf(
        p("trop_t", "Cardiac Troponin T", "ng/mL", "< 0.014", "< 0.014", "< 0.014", 0.0, 0.014)
    )),
    tmpl("CPK", "CPK (Total Creatine Phosphokinase)", "सीपीके (CPK Total)", TestCategory.CARDIAC, 350.0, "Serum", "IFCC Kinetic UV", params = listOf(
        p("cpk", "CPK Total", "U/L", "39 - 308", "26 - 192", "30 - 250", 26.0, 308.0)
    )),
    tmpl("CKMB", "CK-MB", "सीके-एमबी (CK-MB)", TestCategory.CARDIAC, 450.0, "Serum", "Immunoinhibition / CLIA", params = listOf(
        p("ckmb", "CK-MB Activity / Mass", "U/L", "< 25", "< 25", "< 25", 0.0, 25.0)
    )),
    tmpl("LDH", "LDH (Lactate Dehydrogenase)", "एलडीएच (LDH)", TestCategory.CARDIAC, 350.0, "Non-Hemolysed Serum", "IFCC Pyruvate-to-Lactate", params = listOf(
        p("ldh", "Serum LDH", "U/L", "135 - 225", "135 - 214", "150 - 300", 135.0, 225.0)
    )),

    // J. INFECTION & OTHER TESTS
    tmpl("MP_SMEAR", "Malaria Parasite (MP Smear)", "मलेरिया पैरासाइट (स्मीयर)", TestCategory.INFECTION, 120.0, "EDTA Whole Blood (Thick & Thin Smear)", "Giemsa / Jaswant Singh Stain", ReportFormat.QUALITATIVE, listOf(
        p("mp_smear", "Malaria Parasite Microscopy", "", "No Malarial Parasite Seen")
    )),
    tmpl("MP_ANTIGEN", "MP Antigen (Pf / Pv Card)", "मलेरिया एंटीजन कार्ड", TestCategory.INFECTION, 250.0, "EDTA Whole Blood", "Rapid HRP-II / pLDH Card", ReportFormat.QUALITATIVE, listOf(
        p("mp_pf", "Plasmodium falciparum (Pf)", "", "Negative"),
        p("mp_pv", "Plasmodium vivax (Pv)", "", "Negative")
    )),
    tmpl("CHIKUNGUNYA", "Chikungunya IgM", "चिकनगुनिया IgM", TestCategory.INFECTION, 500.0, "Serum", "Rapid IgM / MAC-ELISA", ReportFormat.QUALITATIVE, listOf(
        p("chik_igm", "Chikungunya IgM Antibody", "", "Negative")
    )),
    tmpl("LEPTOSPIRA", "Leptospira IgM / IgG", "लेप्टोस्पायरा जांच", TestCategory.INFECTION, 650.0, "Serum", "Rapid Card / ELISA", ReportFormat.QUALITATIVE, listOf(
        p("lepto_igm", "Leptospira IgM", "", "Negative"),
        p("lepto_igg", "Leptospira IgG", "", "Negative")
    )),
    tmpl("COVID19", "COVID-19 (SARS-CoV-2)", "कोविड-19 जांच", TestCategory.INFECTION, 500.0, "Nasopharyngeal Swab", "RT-PCR / Rapid Antigen", ReportFormat.QUALITATIVE, listOf(
        p("covid", "SARS-CoV-2 Result", "", "Negative / Not Detected")
    )),
    tmpl("BETA_HCG", "Beta HCG (Serum Pregnancy Quantitative)", "बीटा एचसीजी (Beta HCG)", TestCategory.INFECTION, 550.0, "Serum", "Chemiluminescence (CLIA)", params = listOf(
        p("beta_hcg", "Serum Beta-hCG", "mIU/mL", "< 5.0 (Non-Pregnant)", "< 5.0 (Non-Pregnant)", "< 5.0", 0.0, 5.0)
    )),

    // K. HORMONE REPORTS
    tmpl("FSH", "FSH (Follicle Stimulating Hormone)", "एफएसएच (FSH) हार्मोन", TestCategory.HORMONE, 450.0, "Serum", "CLIA", params = listOf(
        p("fsh", "Serum FSH", "mIU/mL", "1.5 - 12.4", "Follicular: 3.5-12.5 | Luteal: 1.7-7.7", "0.3 - 5.0", 1.5, 12.5)
    )),
    tmpl("LH", "LH (Luteinizing Hormone)", "एलएच (LH) हार्मोन", TestCategory.HORMONE, 450.0, "Serum", "CLIA", params = listOf(
        p("lh", "Serum LH", "mIU/mL", "1.7 - 8.6", "Follicular: 2.4-12.6 | Midcycle: 14-96", "0.1 - 4.0", 1.7, 12.6)
    )),
    tmpl("PROLACTIN", "Serum Prolactin", "प्रोलैक्टिन हार्मोन", TestCategory.HORMONE, 450.0, "Morning Resting Serum", "CLIA", params = listOf(
        p("prolactin", "Serum Prolactin", "ng/mL", "4.0 - 15.2", "4.8 - 23.3", "3.0 - 18.0", 4.0, 23.3)
    )),
    tmpl("TESTOSTERONE", "Total Testosterone", "टेस्टोस्टेरोन हार्मोन", TestCategory.HORMONE, 600.0, "Morning Serum (8-10 AM)", "CLIA", params = listOf(
        p("testosterone", "Total Testosterone", "ng/dL", "249 - 836", "8 - 48", "5 - 50", 249.0, 836.0)
    )),
    tmpl("ESTRADIOL", "Estradiol (E2)", "एस्ट्राडियोल (E2)", TestCategory.HORMONE, 550.0, "Serum", "CLIA", params = listOf(
        p("estradiol", "Estradiol (E2)", "pg/mL", "11 - 43", "Follicular: 12-233 | Luteal: 22-341", "< 20", 11.0, 233.0)
    )),
    tmpl("PROGESTERONE", "Serum Progesterone", "प्रोजेस्टेरोन हार्मोन", TestCategory.HORMONE, 550.0, "Serum", "CLIA", params = listOf(
        p("progesterone", "Progesterone", "ng/mL", "0.1 - 0.8", "Follicular: 0.2-1.5 | Luteal: 1.7-27.0", "< 0.5", 0.2, 27.0)
    )),
    tmpl("CORTISOL", "Serum Cortisol", "सीरम कोर्टिसोल", TestCategory.HORMONE, 600.0, "Serum (8 AM Fasting)", "CLIA", params = listOf(
        p("cortisol", "Serum Cortisol (Morning)", "µg/dL", "6.2 - 19.4", "6.2 - 19.4", "5.0 - 20.0", 6.2, 19.4)
    )),

    // L. OTHER TESTS / MICROBIOLOGY / CYTOLOGY
    tmpl("SEMEN", "Semen Analysis", "सीमेन (वीर्य) जांच", TestCategory.OTHER, 350.0, "Fresh Ejaculate (3-5 Days Abstinence)", "WHO 6th Edition Manual Microscopy", ReportFormat.SEMEN_PANEL, listOf(
        p("sem_vol", "Volume", "mL", ">= 1.4", min = 1.4, max = 6.0, section = "Physical Examination"),
        p("sem_liq", "Liquefaction Time", "min", "<= 60 min", section = "Physical Examination"),
        p("sem_color", "Color & Appearance", "", "Greyish White Opalescent", section = "Physical Examination"),
        p("sem_ph", "pH", "", "7.2 - 8.0", min = 7.2, max = 8.0, section = "Physical Examination"),
        p("sem_conc", "Sperm Concentration", "million/mL", ">= 16.0", min = 16.0, max = 200.0, section = "Microscopic Examination"),
        p("sem_mot", "Total Motility", "%", ">= 42", min = 42.0, max = 100.0, section = "Microscopic Examination"),
        p("sem_prog", "Progressive Motility", "%", ">= 30", min = 30.0, max = 100.0, section = "Microscopic Examination"),
        p("sem_morph", "Normal Morphology", "%", ">= 4", min = 4.0, max = 100.0, section = "Microscopic Examination"),
        p("sem_pus", "Pus Cells", "/hpf", "< 5", section = "Microscopic Examination"),
        p("sem_fruct", "Fructose (Qualitative)", "", "Present", section = "Chemical")
    )),
    tmpl("SPUTUM", "Sputum Examination (AFB / Routine)", "बलगम जांच (Sputum AFB)", TestCategory.OTHER, 200.0, "Early Morning Deep Cough Sputum", "Ziehl-Neelsen (ZN) Acid Fast Stain", ReportFormat.QUALITATIVE, listOf(
        p("sp_app", "Appearance", "", "Mucoid / Mucopurulent"),
        p("sp_afb", "Acid Fast Bacilli (AFB)", "", "No AFB Seen"),
        p("sp_pus", "Pus Cells / Epithelial Cells", "", "Specify per LPF")
    )),
    tmpl("BLOOD_CULTURE", "Blood Culture & Sensitivity", "ब्लड कल्चर व सेंसिटिविटी", TestCategory.OTHER, 900.0, "Venous Blood in BHI/Automated Bottle", "Automated BacT/ALERT & Subculture", ReportFormat.DESCRIPTIVE, listOf(
        p("bc_org", "Organism Isolated", "", "Sterile / No growth after 5 days incubation"),
        p("bc_sens", "Sensitive Drugs", "", "Not applicable if sterile"),
        p("bc_res", "Resistant Drugs", "", "Not applicable if sterile")
    )),
    tmpl("GRAM_STAIN", "Gram Stain Examination", "ग्राम स्टेन जांच", TestCategory.OTHER, 200.0, "Swab / Pus / Fluid Smear", "Gram Staining Microscopy", ReportFormat.DESCRIPTIVE, listOf(
        p("gs_pus", "Pus Cells", "", "Few / Moderate / Plenty"),
        p("gs_org", "Microorganisms Seen", "", "Gram Positive Cocci / Gram Negative Bacilli")
    )),
    tmpl("PAP_SMEAR", "Pap Smear (Cervical Cytology)", "पैप स्मीयर (सर्वाइकल साइटोलॉजी)", TestCategory.OTHER, 700.0, "Cervical Smear / LBC Vial", "Papanicolaou Stain (Bethesda System)", ReportFormat.DESCRIPTIVE, listOf(
        p("pap_adeq", "Specimen Adequacy", "", "Satisfactory for evaluation"),
        p("pap_micro", "Microscopic Findings", "", "Squamous & endocervical cells seen"),
        p("pap_interp", "Bethesda Interpretation", "", "NILM (Negative for Intraepithelial Lesion)")
    )),
    tmpl("FNAC", "FNAC (Fine Needle Aspiration Cytology)", "एफएनएसी (FNAC) जांच", TestCategory.OTHER, 900.0, "FNA Smears (Air Dried & Alcohol Fixed)", "Giemsa & PAP Stain Cytology", ReportFormat.DESCRIPTIVE, listOf(
        p("fnac_site", "Site of Aspiration", "", "Specify anatomical site"),
        p("fnac_micro", "Cytomorphology", "", "Cellular smear description"),
        p("fnac_imp", "Cytological Impression", "", "Pathologist diagnostic impression")
    )),
    tmpl("HISTOPATH", "Histopathology (Biopsy Examination)", "हिस्टोपैथोलॉजी (बायोप्सी जांच)", TestCategory.OTHER, 1400.0, "10% Formalin Fixed Tissue Biopsy", "Paraffin Sectioning & H&E Stain", ReportFormat.DESCRIPTIVE, listOf(
        p("hp_gross", "Gross Examination", "", "Specimen size, color & pieces"),
        p("hp_micro", "Microscopic Description", "", "Histological architecture & cellularity"),
        p("hp_diag", "Final Histopathological Diagnosis", "", "Pathologist signed diagnosis")
    ))
)
