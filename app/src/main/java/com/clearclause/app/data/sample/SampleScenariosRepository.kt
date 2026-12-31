package com.clearclause.app.data.sample

import com.clearclause.app.core.constants.AgentConstants
import com.clearclause.app.domain.model.DocumentCategory
import com.clearclause.app.domain.model.GoldenEvalCase
import com.clearclause.app.domain.model.RiskVerdict
import com.clearclause.app.domain.model.SampleScenario
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SampleScenariosRepository @Inject constructor() {

    fun getSampleScenarios(): List<SampleScenario> = listOf(
        SampleScenario(
            id = "sample_no_cost_emi",
            title = "0% No-Cost EMI Laptop",
            subtitle = "₹64,990 • 9m @ 15% bank rate + ₹1,999 fee",
            badge = "EMI TRAP",
            category = DocumentCategory.NO_COST_EMI,
            rawDocumentText = """
                MegaMart Checkout — 0% No-Cost EMI Offer
                Product Price: ₹64,990 | Tenure: 9 Months
                Upfront Instant EMI Discount: ₹3,840
                Bank Interest Charged: 15.0% p.a. (reducing)
                Monthly EMI: ₹7,221
                Fine print: One-time Processing Fee ₹1,999 + 18% GST applicable.
                18% GST is levied monthly on the interest component as per tax rules.
            """.trimIndent()
        ),
        SampleScenario(
            id = "sample_loan_sms",
            title = "Instant Loan Offer SMS",
            subtitle = "₹1,00,000 • \"11.5%\" + ₹6,300 upfront fees",
            badge = "APR SPIKE",
            category = DocumentCategory.LOAN_OFFER,
            rawDocumentText = """
                QuickCash Pre-Approved Personal Loan!
                Sanctioned Amount: ₹1,00,000 | Tenure: 12 Months
                Stated Rate: 11.5% p.a. | EMI: ₹9,290/month
                Processing Fee: ₹4,500 + Documentation Fee: ₹1,800 (+18% GST) deducted upfront from disbursal.
            """.trimIndent()
        ),
        SampleScenario(
            id = "sample_fx_dcc",
            title = "Airport DCC Card Receipt",
            subtitle = "$180 USD billed as ₹16,150 in INR",
            badge = "FX MARKUP",
            category = DocumentCategory.FX_RECEIPT,
            rawDocumentText = """
                DutyFree Terminal POS Receipt (DCC Selected)
                Transaction Amount: 180.00 USD
                Merchant Dynamic Currency Conversion Rate: 1 USD = 89.72 INR
                Total Billed to Card: ₹16,150.00
                Reference Mid-Market Rate: 1 USD = 84.00 INR
            """.trimIndent()
        )
    )

    fun getGoldenEvalCases(): List<GoldenEvalCase> = listOf(
        GoldenEvalCase(
            id = "eval_01_emi",
            name = "0% No-Cost EMI GST & Fee Detection",
            inputText = getSampleScenarios()[0].rawDocumentText,
            expectedCategory = DocumentCategory.NO_COST_EMI,
            expectedToolName = AgentConstants.TOOL_NO_COST_EMI,
            expectedVerdict = RiskVerdict.PREDATORY_TRAP,
            expectedMinHiddenCostInr = 2500.0,
            baselineLatencyMs = 420L,
            baselineTokens = 480
        ),
        GoldenEvalCase(
            id = "eval_02_loan",
            name = "Upfront Fee Effective APR Calculation",
            inputText = getSampleScenarios()[1].rawDocumentText,
            expectedCategory = DocumentCategory.LOAN_OFFER,
            expectedToolName = AgentConstants.TOOL_LOAN_APR,
            expectedVerdict = RiskVerdict.PREDATORY_TRAP,
            expectedMinHiddenCostInr = 6000.0,
            baselineLatencyMs = 410L,
            baselineTokens = 460
        ),
        GoldenEvalCase(
            id = "eval_03_fx",
            name = "International DCC FX Markup Detection",
            inputText = getSampleScenarios()[2].rawDocumentText,
            expectedCategory = DocumentCategory.FX_RECEIPT,
            expectedToolName = AgentConstants.TOOL_FX_DCC,
            expectedVerdict = RiskVerdict.PREDATORY_TRAP,
            expectedMinHiddenCostInr = 900.0,
            baselineLatencyMs = 390L,
            baselineTokens = 410
        )
    )
}
