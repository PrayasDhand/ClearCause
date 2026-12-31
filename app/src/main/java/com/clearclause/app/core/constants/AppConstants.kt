package com.clearclause.app.core.constants

object EngineConstants {
    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"
    const val MODEL_FLASH_LITE = "gemini-3.5-flash-lite"
    const val MODEL_FLASH = "gemini-3.6-flash"

    const val PREFS_NAME = "clearclause_engine_prefs"
    const val KEY_ENGINE_MODE = "engine_mode"
    const val KEY_MODEL_ID = "gemini_model_id"
    const val KEY_API_KEY = "gemini_api_key"

    const val FLASH_LITE_INPUT_PER_M = 0.30
    const val FLASH_LITE_OUTPUT_PER_M = 2.50
    const val FLASH_INPUT_PER_M = 0.75
    const val FLASH_OUTPUT_PER_M = 3.75

    const val CONNECT_TIMEOUT_SEC = 20L
    const val READ_TIMEOUT_SEC = 35L
    const val MAX_RETRY_ATTEMPTS = 2
    const val RETRY_BACKOFF_MS = 350L
}

object AgentConstants {
    const val AGENT_SUPERVISOR = "SupervisorOrchestrator"
    const val AGENT_CLASSIFIER = "DocumentClassifierSubAgent"
    const val AGENT_EXTRACTOR = "MultimodalExtractionSubAgent"
    const val AGENT_MATH_TOOL = "DeterministicMathToolSubAgent"
    const val AGENT_ADVISORY = "AdvisorySynthesisSubAgent"

    const val ROLE_SUPERVISOR = "SUPERVISOR"
    const val ROLE_SUB_AGENT = "SUB_AGENT"
    const val ROLE_TOOL = "DETERMINISTIC_TOOL"

    const val TOOL_NO_COST_EMI = "calculate_no_cost_emi_true_cost"
    const val TOOL_LOAN_APR = "calculate_loan_effective_apr"
    const val TOOL_FX_DCC = "calculate_fx_dcc_markup"
    const val TOOL_UNSUPPORTED = "unsupported_document_filter"
}

object FinancialConstants {
    const val INDIA_GST_RATE_PCT = 18.0
    const val MONTHS_IN_YEAR = 12.0
    const val HIGH_APR_THRESHOLD_PCT = 18.0
    const val FAIR_HIDDEN_COST_MAX_INR = 250.0
    const val FX_WARN_MARKUP_PCT = 2.5
    const val FX_PREDATORY_MARKUP_PCT = 4.5
    const val DEFAULT_USD_MID_MARKET = 84.0
    const val IRR_TOLERANCE = 1e-7
    const val IRR_MAX_ITERATIONS = 80
}

object ParserConstants {
    val FINANCIAL_KEYWORDS = listOf(
        "emi", "loan", "price", "amount", "rate", "fee", "usd", "inr",
        "eur", "gbp", "receipt", "cost", "discount", "sanction", "dcc",
        "forex", "bank", "%", "₹", "$"
    )

    val FX_KEYWORDS = listOf("usd", "eur", "gbp", "dcc", "forex", "airport")
    val NO_COST_EMI_KEYWORDS = listOf("no-cost", "no cost", "discount", "product", "checkout")
    val LOAN_KEYWORDS = listOf("loan", "sanctioned", "disbursed", "borrowing")

    val AMOUNT_PREFIXES = listOf("sanctioned amount", "price", "principal", "amount", "sanctioned", "₹", "rs\\.?")
    val TENURE_PREFIXES = listOf("tenure", "months", "period")
    val TENURE_SUFFIXES = listOf("months", "month", "m ")

    val RATE_PREFIXES = listOf("stated rate", "rate", "interest")
    val RATE_SUFFIXES = listOf("% p.a", "%")

    val EMI_PREFIXES = listOf("emi", "monthly emi", "monthly payment")
    val FEE_PREFIXES = listOf("processing fee", "proc fee", "upfront fee")
    val DOC_FEE_PREFIXES = listOf("documentation fee", "doc fee", "insurance", "extra fee")
    val DISCOUNT_PREFIXES = listOf("discount", "upfront discount", "instant discount")

    val FX_AMT_PREFIXES = listOf("transaction amount", "spend", "amount")
    val FX_AMT_SUFFIXES = listOf("usd", "eur", "gbp")
    val MID_MARKET_PREFIXES = listOf("mid-market rate: 1 usd =", "mid-market rate", "benchmark rate", "mid-market")
    val BILLED_PREFIXES = listOf("total billed to card:", "billed to card", "billed", "charged")

    const val DEFAULT_MERCHANT_NAME = "Financial Offer"
    const val DEFAULT_NON_FINANCIAL_MERCHANT = "Uploaded Non-Financial File"
    const val DEFAULT_SCANNED_RECEIPT = "Scanned International Receipt"
    const val DEFAULT_SCANNED_LOAN = "Scanned Loan Offer"
    const val DEFAULT_SCANNED_EMI = "Scanned Checkout / EMI Offer"

    const val CLAUSE_NON_FINANCIAL_1 = "Non-financial document detected"
    const val CLAUSE_NON_FINANCIAL_2 = "No loan, EMI, or FX terms found"
    const val CLAUSE_FX_DCC_1 = "DCC applied at merchant POS"
    const val CLAUSE_FX_DCC_2 = "Mid-market spread exceeded 6%"
    const val CLAUSE_LOAN_FEE_DEDUCTION = "Upfront processing + documentation fee deducted before disbursal"
    const val CLAUSE_EMI_GST = "18% GST charged monthly on interest component"
    const val CLAUSE_EMI_FEE = "Processing fee + GST applicable"
}

object PromptConstants {
    const val GEMINI_EXTRACTION_PROMPT = """
        You are ClearClause's financial term extraction sub-agent.
        Extract exact numeric terms from the attached document/text for the given category
        and invoke the appropriate financial audit tool declaration.
    """

    const val TOOL_DESC_NO_COST_EMI = "Audit 0% No-Cost EMI offer for GST on interest, processing fees, and effective APR."
    const val TOOL_DESC_LOAN_APR = "Calculate true effective APR on loans with upfront processing/documentation deductions."
    const val TOOL_DESC_FX_DCC = "Audit international card / Dynamic Currency Conversion FX markup."
}

object MessageConstants {
    const val STEP_1_STATUS = "Routing document to specialized financial pipeline…"
    const val STEP_2_LIVE_STATUS_PREFIX = "Extracting clauses via "
    const val STEP_2_LIVE_STATUS_SUFFIX = " with tool schema…"
    const val STEP_2_DEMO_STATUS = "Extracting structured terms & fine print…"
    const val STEP_3_STATUS = "Executing deterministic Kotlin financial calculators…"
    const val STEP_4_STATUS = "Synthesizing red flags & RBI KFS verdict…"

    const val DETAIL_CLASSIFIED_PREFIX = "Classified as "
    const val DETAIL_LOCAL_EXTRACTION = "Structured terms extracted via local parser"
    const val DETAIL_LIVE_EXTRACTION_PREFIX = "Gemini multimodal + tool-call extraction (attempt "
    const val DETAIL_LIVE_FAILED_PREFIX = "Live call failed ("
    const val DETAIL_LIVE_FAILED_SUFFIX = "); fell back to deterministic parser"
    const val DETAIL_KEY_MISSING = "API key missing; routed safely to Demo Simulator"
    const val DETAIL_MATH_EXEC_PREFIX = "Executed "
    const val DETAIL_MATH_EXEC_MIDDLE = " -> Hidden ₹"
    const val DETAIL_VERDICT_PREFIX = "Verdict="
    const val DETAIL_VERDICT_MIDDLE = ", Flags="
    const val DETAIL_SUPERVISOR_PREFIX = "Coordinated 4 sub-steps; fallback="

    const val HEADLINE_UNSUPPORTED = "Non-Financial / Unsupported Document"
    const val HEADLINE_FAIR_PREFIX = "Transparent Terms — Effective APR "
    const val HEADLINE_FAIR_SUFFIX = "%"
    const val HEADLINE_HIDDEN_FEE_MIDDLE = " Hidden Cost • "
    const val HEADLINE_HIDDEN_FEE_SUFFIX = "% True APR"
    const val HEADLINE_PREDATORY_PREFIX = "High-Cost Trap: ₹"
    const val HEADLINE_PREDATORY_MIDDLE = " Extra ("
    const val HEADLINE_PREDATORY_SUFFIX = "% APR)"
    const val HEADLINE_FX_PREFIX = "% FX Markup Exposed (₹"
    const val HEADLINE_FX_SUFFIX = " extra)"

    const val FLAG_UNSUPPORTED = "No loan terms, EMI plans, processing fees, or FX rates detected in this upload."
    const val FLAG_FX_DCC_PREFIX = "Dynamic Currency Conversion (DCC) adds a "
    const val FLAG_FX_DCC_SUFFIX = "% hidden spread over mid-market rates."
    const val FLAG_FX_LOSS_PREFIX = "You lose ₹"
    const val FLAG_FX_LOSS_MIDDLE = " instantly compared to paying in "
    const val FLAG_FX_CLEAN = "FX conversion close to benchmark rate."
    const val FLAG_UPFRONT_FEES_PREFIX = "Upfront processing/extra fees (₹"
    const val FLAG_UPFRONT_FEES_SUFFIX = " + 18% GST) reduce net value."
    const val FLAG_EMI_GST = "18% GST on the underlying interest component is never waived in '0% No-Cost EMI' plans."
    const val FLAG_HIGH_APR_PREFIX = "True effective APR ("
    const val FLAG_HIGH_APR_MIDDLE = "% p.a.) is substantially higher than advertised ("
    const val FLAG_HIGH_APR_SUFFIX = "%)."
    const val FLAG_CLEAN = "No major hidden clauses flagged."

    const val REC_UNSUPPORTED = "Please upload or scan a valid financial offer, loan SMS, EMI breakdown, or POS transaction receipt."
    const val REC_FX_FAIR = "FX spread is minimal; safe to proceed."
    const val REC_FX_WARN_PREFIX = "Always decline INR DCC at international terminals and choose billing in "
    const val REC_FX_WARN_SUFFIX = " using a zero-markup card."
    const val REC_EMI_WARN_PREFIX = "Avoid "
    const val REC_EMI_WARN_MIDDLE = "-Month No-Cost EMI. Non-refundable 18% GST on the interest component + processing fees add ₹"
    const val REC_EMI_WARN_SUFFIX = " in hidden costs. Compare against full-swipe card discounts to avoid losing money to non-waivable taxes."
    const val REC_FAIR = "Fees and effective APR are within fair limits. Safe to proceed."
    const val REC_HIDDEN_FEE_PREFIX = "Compare actual total outflow (₹"
    const val REC_HIDDEN_FEE_SUFFIX = ") against paying via UPI or full-swipe instant card cashback."
    const val REC_PREDATORY_PREFIX = "Avoid this plan if possible—upfront deductions + GST push effective borrowing cost to "
    const val REC_PREDATORY_SUFFIX = "% p.a. Request an RBI KFS breakdown before accepting."
}

object EvalConstants {
    const val DRIFT_LATENCY_THRESHOLD_PCT = 35.0
    const val DRIFT_TOKEN_THRESHOLD_PCT = 30.0
    const val MATH_GROUNDING_TOLERANCE_INR = 5.0
}

object StorageConstants {
    const val DATABASE_NAME = "clearclause_audits.db"
    const val TABLE_AUDITS = "audit_records"
    const val MIME_IMAGE_JPEG = "image/jpeg"
    const val MIME_PDF = "application/pdf"
    const val MIME_TEXT_PLAIN = "text/plain"
    const val MAX_IMAGE_DIM_PX = 1280
    const val JPEG_QUALITY = 85
}
