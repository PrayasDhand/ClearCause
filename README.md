# 🔍 ClearClause — Multimodal Agentic Fine-Print & Hidden-Fee Auditor

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-blue.svg?style=flat&logo=kotlin)
![Android](https://img.shields.io/badge/Android-SDK%2035%2B-green.svg?style=flat&logo=android)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material3-violet.svg?style=flat&logo=jetpackcompose)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM%20%2B%20Agentic-orange.svg)
![AI Engine](https://img.shields.io/badge/AI%20Engine-Gemini%20Multimodal%20%2B%20Tools-cyan.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

> **ClearClause** is an agentic, multimodal Android application designed to expose hidden financial costs, predatory fine print, un-waived GST taxes, and inflated APRs in e-commerce No-Cost EMI checkout screens, personal loan SMS offers, and international airport DCC card receipts.

---

## 💡 The Real-World Problem ClearClause Solves

Consumers lose millions annually to deceptive marketing and hidden fine-print clauses:

1. **"0% No-Cost EMI" E-Commerce Traps:**
   E-commerce platforms advertise *"0% Interest EMI"*, but under tax law, **18% GST on the bank interest component is legally non-waivable**. Combined with one-time processing fees, a advertised "0% offer" actually adds **19%+ p.a. effective interest** and thousands of rupees in extra outflow.
2. **Deceptive Loan SMS & Upfront Fee Deductions:**
   Lenders market *"Pre-approved loans at 11.5% p.a."*, but deduct heavy processing, documentation, and insurance fees *upfront* from the disbursed amount. Borrower gets ₹92,500 in hand while paying EMI on ₹1,00,000—pushing the **True RBI Key Fact Statement (KFS) Effective APR to 22.4%+ p.a.**
3. **International Airport / POS Receipt DCC Markups:**
   Merchant terminals prompt travelers to bill international card purchases in home currency (INR). This **Dynamic Currency Conversion (DCC)** conceals a **6.8%+ hidden FX markup** over mid-market exchange rates.

---

## 🤖 Why Generative AI Alone Fails & How ClearClause Fixes It

Standard LLMs frequently **hallucinate financial arithmetic**, mess up compound interest calculations, and fail at Internal Rate of Return (IRR) math.

### The Hybrid Agentic Architecture:
ClearClause uses LLMs **strictly for multimodal document intake, classification, and function calling**, delegating all mathematical computations to **deterministic pure-Kotlin financial tools**.

```mermaid
graph TD
    UserDoc[📱 Document Intake: Image / PDF / Text / 1-Tap Demo] --> Supervisor[🧠 Supervisor Orchestrator Agent]
    
    Supervisor --> Step1[1️⃣ DocumentClassifierSubAgent]
    Step1 -->|Routes Category| Step2[2️⃣ MultimodalExtractionSubAgent]
    
    Step2 -->|Gemini Function Calling / Local Parser| Terms[📄 Extracted Financial Terms]
    
    Terms --> Step3[3️⃣ DeterministicMathToolSubAgent]
    
    subgraph Deterministic Pure Kotlin Math Engine
        Step3 --> Tool1[calculate_no_cost_emi_true_cost]
        Step3 --> Tool2[calculate_loan_effective_apr - Newton Raphson IRR]
        Step3 --> Tool3[calculate_fx_dcc_markup]
    end
    
    Tool1 & Tool2 & Tool3 --> Step4[4️⃣ AdvisorySynthesisSubAgent]
    Step4 --> AuditResult[📊 Risk Verdict + Red Flags + Math Proof]
```

---

## 🎨 UI & Features Highlights

- **Dark Glassmorphism UI:** Built with custom translucent obsidian glass surfaces (`#090D16`), cyber indigo/cyan neon glows, and dark frosted containers.
- **1-Tap FinTech Trap Demos:** 3 pre-configured real-world scenario cards (`0% No-Cost EMI Laptop`, `Instant Loan Offer SMS`, `Airport DCC Card Receipt`) that run 100% offline out of the box.
- **Multimodal Intake Studio:** Analyze text SMS/fine print, launch live camera scans, select screenshots/images, or attach PDF statements.
- **Agent X-Ray & Observability Sheet:** Live telemetry displaying agent execution trajectories, sub-agent latency (ms), token usage, and real-time API cost calculation ($0.00012).
- **Golden Eval Suite & Drift Gate:** Built-in regression testing lab that validates supervisor routing, tool-call accuracy, math grounding tolerances, and latency/token drift against baseline metrics.
- **Hybrid Execution Engine:** Switch seamlessly between offline **Demo Simulator** and **Live Gemini Multimodal Function Calling** (`gemini-3.5-flash-lite` / `gemini-3.6-flash`) with automatic graceful fallback.

---

## 📊 Deterministic Math Tool Breakdown

```kotlin
// Example: RBI Key Fact Statement (KFS) True Effective APR Solver
private fun solveAnnualNominalApr(
    netDisbursed: Double,
    monthlyPayment: Double,
    tenureMonths: Int
): Double {
    if (monthlyPayment * tenureMonths <= netDisbursed) return 0.0
    var low = 0.0
    var high = 0.25
    repeat(FinancialConstants.IRR_MAX_ITERATIONS) {
        val mid = (low + high) / 2.0
        val pv = presentValue(monthlyPayment, mid, tenureMonths)
        if (abs(pv - netDisbursed) < FinancialConstants.IRR_TOLERANCE) {
            return mid * FinancialConstants.MONTHS_IN_YEAR * 100.0
        }
        if (pv > netDisbursed) low = mid else high = mid
    }
    return ((low + high) / 2.0) * FinancialConstants.MONTHS_IN_YEAR * 100.0
}
```

---

## 🛠 Tech Stack & Architecture

| Layer | Technology Used |
| :--- | :--- |
| **Language** | 100% Idiomatic Kotlin (`2.2.10`) |
| **UI Framework** | Jetpack Compose + Material 3 (Dark Glassmorphism) |
| **Architecture** | Clean Architecture + MVVM + Repository Pattern |
| **Concurrency & Reactive** | Kotlin Coroutines + `StateFlow` + `SharedFlow` |
| **Dependency Injection** | Hilt (`2.61`) |
| **Local Database** | Room (`2.8.5`) |
| **Networking & Serialization** | Retrofit (`3.0.0`) + OkHttp (`4.12.0`) + `kotlinx.serialization` |
| **Generative AI** | Google Gemini REST API (`v1beta`) with Function Calling |

---

## 📁 Repository Project Structure

```
com.clearclause.app/
├── ClearClauseApplication.kt       # Hilt Application Entry Point
├── MainActivity.kt                 # Single Top Activity with Intent Share Receiver
├── core/
│   └── constants/                  # App, Financial, Agent & Storage Constants
├── domain/                          # Pure Kotlin Layer (Zero Android Dependencies)
│   ├── model/                      # AuditResult, Terms, Traces, Eval Models
│   ├── repository/                 # Audit & Attachment Reader Interfaces
│   ├── tools/                      # Deterministic Financial Math Engine
│   └── usecase/                    # RunAudit, ObserveHistory, RunGoldenEval Use Cases
├── data/                           # Data Layer
│   ├── local/                      # Room Entity, DAO & ClearClauseDatabase
│   ├── preferences/                # Engine & API Key SharedPreferences
│   ├── remote/                     # Gemini DTOs & Retrofit API Service
│   ├── media/                      # Android Image Scaler & Base64 Encoder
│   ├── sample/                     # 1-Tap Offline Scenarios & Golden Evals
│   ├── agent/                      # Local Parser, Supervisor Agent, Eval Engine
│   └── repository/                 # AuditRepositoryImpl
├── di/                             # Hilt Provides & Binds Modules
└── presentation/                   # MVVM UI Layer
    ├── theme/                      # Glassmorphism Color Palette & Dark Theme
    ├── viewmodel/                  # ClearClauseViewModel & UI State
    ├── components/                 # AgentPipelineCard, VerdictResultCard, XRaySheet, Settings
    ├── screens/                    # AuditStudioScreen & HistoryScreen
    └── ClearClauseApp.kt           # Top Bar, Navigation & Scaffold Container
```

---

## 🚀 Getting Started & Setup

### Prerequisites
- Android Studio Ladybug (2024.2+) or newer
- Android SDK 35+
- Kotlin 2.2+

### Installation Steps

1. **Clone the Repository:**
   ```bash
   git clone https://github.com/PrayasDhand/ClearCause.git
   cd ClearCause
   ```

2. **Open in Android Studio:**
   - Open Android Studio $\rightarrow$ Select `Open an Existing Project` $\rightarrow$ Select `ClearCause` root directory.

3. **Build & Sync:**
   - Allow Gradle to sync dependencies automatically.
   - Run build target `app:assembleDebug` or click **Run (`Shift+F10`)**.

4. **Running the App:**
   - Test offline immediately using the **1-Tap FinTech Trap Demos** at the top of the Audit Studio screen.
   - (Optional) Add your Gemini API key in **Settings** (`⚙`) to test live function calling.

---

## 📜 License

```
MIT License

Copyright (c) 2026 Prayas Dhand

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction privileges...
```
