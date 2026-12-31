package com.clearclause.app.domain.tools

import com.clearclause.app.core.constants.AgentConstants
import com.clearclause.app.core.constants.FinancialConstants
import com.clearclause.app.domain.model.DeterministicAuditMath
import com.clearclause.app.domain.model.ExtractedFinancialTerms
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

object FinancialAuditTools {

    fun calculateNoCostEmiTrueCost(terms: ExtractedFinancialTerms): DeterministicAuditMath {
        val principal = terms.principalInr.coerceAtLeast(1.0)
        val tenure = terms.tenureMonths.coerceAtLeast(1)
        val netLoanPrincipal = (principal - terms.upfrontDiscountInr).coerceAtLeast(1.0)

        val monthlyRate = terms.advertisedInterestPct / (FinancialConstants.MONTHS_IN_YEAR * 100.0)
        val computedEmi = if (terms.advertisedMonthlyEmiInr > 0.0) {
            terms.advertisedMonthlyEmiInr
        } else if (monthlyRate > 0.0) {
            val factor = (1.0 + monthlyRate).pow(tenure)
            (netLoanPrincipal * monthlyRate * factor) / (factor - 1.0)
        } else {
            netLoanPrincipal / tenure
        }

        val totalEmiOutflow = computedEmi * tenure
        val bankInterestComponent = if (monthlyRate > 0.0) {
            val factor = (1.0 + monthlyRate).pow(tenure)
            val reducingEmi = (netLoanPrincipal * monthlyRate * factor) / (factor - 1.0)
            ((reducingEmi * tenure) - netLoanPrincipal).coerceAtLeast(0.0)
        } else {
            (totalEmiOutflow - netLoanPrincipal).coerceAtLeast(0.0)
        }

        val gstRate = terms.gstRatePct.takeIf { it > 0 } ?: FinancialConstants.INDIA_GST_RATE_PCT
        val gstOnInterest = bankInterestComponent * (gstRate / 100.0)
        val feeWithGst = (terms.processingFeeInr + terms.extraFeesInr) * (1.0 + gstRate / 100.0)

        val trueTotalOutflow = totalEmiOutflow + gstOnInterest + feeWithGst
        val hiddenCost = (trueTotalOutflow - principal).coerceAtLeast(0.0)

        val monthlyOutflowWithGst = computedEmi + (gstOnInterest / tenure)
        val netCashValue = (principal - feeWithGst).coerceAtLeast(1.0)
        val effectiveApr = solveAnnualNominalApr(
            netDisbursed = netCashValue,
            monthlyPayment = monthlyOutflowWithGst,
            tenureMonths = tenure
        )

        val breakdown = buildString {
            appendLine("1. Product Price: ₹${round2(principal)} | Tenure: ${tenure}m")
            appendLine("2. Bank Interest Base (${round2(terms.advertisedInterestPct)}%): ₹${round2(bankInterestComponent)}")
            appendLine("3. ${round2(gstRate)}% GST on Interest (Non-waivable): ₹${round2(gstOnInterest)}")
            appendLine("4. Processing/Extra Fees + GST: ₹${round2(feeWithGst)}")
            appendLine("5. True Total Outflow: ₹${round2(trueTotalOutflow)} -> Hidden Cost: ₹${round2(hiddenCost)}")
            append("6. RBI KFS True Effective APR (IRR): ${round2(effectiveApr)}% p.a.")
        }

        return DeterministicAuditMath(
            toolExecuted = AgentConstants.TOOL_NO_COST_EMI,
            trueTotalOutflowInr = round2(trueTotalOutflow),
            hiddenCostInr = round2(hiddenCost),
            effectiveAprPct = round2(effectiveApr),
            gstOrMarkupComponentInr = round2(gstOnInterest + (feeWithGst - terms.processingFeeInr - terms.extraFeesInr)),
            formulaBreakdown = breakdown
        )
    }

    fun calculateLoanEffectiveApr(terms: ExtractedFinancialTerms): DeterministicAuditMath {
        val principal = terms.principalInr.coerceAtLeast(1.0)
        val tenure = terms.tenureMonths.coerceAtLeast(1)
        val gstRate = terms.gstRatePct.takeIf { it > 0 } ?: FinancialConstants.INDIA_GST_RATE_PCT

        val upfrontFeeBase = terms.processingFeeInr + terms.extraFeesInr
        val upfrontFeeWithGst = upfrontFeeBase * (1.0 + gstRate / 100.0)
        val netDisbursed = (principal - upfrontFeeWithGst).coerceAtLeast(1.0)

        val monthlyEmi = if (terms.advertisedMonthlyEmiInr > 0.0) {
            terms.advertisedMonthlyEmiInr
        } else {
            val r = terms.advertisedInterestPct / (FinancialConstants.MONTHS_IN_YEAR * 100.0)
            if (r > 0.0) {
                val factor = (1.0 + r).pow(tenure)
                (principal * r * factor) / (factor - 1.0)
            } else {
                principal / tenure
            }
        }

        val totalRepayment = monthlyEmi * tenure
        val trueTotalOutflow = totalRepayment + upfrontFeeWithGst
        val totalInterestAndFees = (trueTotalOutflow - principal).coerceAtLeast(0.0)

        val advertisedRateMonthly = terms.advertisedInterestPct / (FinancialConstants.MONTHS_IN_YEAR * 100.0)
        val cleanInterest = if (advertisedRateMonthly > 0.0) {
            val factor = (1.0 + advertisedRateMonthly).pow(tenure)
            val cleanEmi = (principal * advertisedRateMonthly * factor) / (factor - 1.0)
            (cleanEmi * tenure - principal).coerceAtLeast(0.0)
        } else 0.0

        val hiddenCost = (totalInterestAndFees - cleanInterest).coerceAtLeast(upfrontFeeWithGst)
        val effectiveApr = solveAnnualNominalApr(
            netDisbursed = netDisbursed,
            monthlyPayment = monthlyEmi,
            tenureMonths = tenure
        )

        val breakdown = buildString {
            appendLine("1. Sanctioned Principal: ₹${round2(principal)} | Tenure: ${tenure}m")
            appendLine("2. Upfront Deductions + ${round2(gstRate)}% GST: ₹${round2(upfrontFeeWithGst)}")
            appendLine("3. Net Cash in Hand: ₹${round2(netDisbursed)} | EMI: ₹${round2(monthlyEmi)}/mo")
            appendLine("4. Total Paid: ₹${round2(trueTotalOutflow)} | Hidden Cost vs Clean Rate: ₹${round2(hiddenCost)}")
            append("5. Effective APR (IRR on Net Disbursed): ${round2(effectiveApr)}% p.a. (vs ${round2(terms.advertisedInterestPct)}% advertised)")
        }

        return DeterministicAuditMath(
            toolExecuted = AgentConstants.TOOL_LOAN_APR,
            trueTotalOutflowInr = round2(trueTotalOutflow),
            hiddenCostInr = round2(hiddenCost),
            effectiveAprPct = round2(effectiveApr),
            gstOrMarkupComponentInr = round2(upfrontFeeWithGst - upfrontFeeBase),
            formulaBreakdown = breakdown
        )
    }

    fun calculateFxDccMarkup(terms: ExtractedFinancialTerms): DeterministicAuditMath {
        val foreignAmt = terms.foreignAmount.coerceAtLeast(1.0)
        val midMarket = terms.midMarketRate.takeIf { it > 0.0 } ?: FinancialConstants.DEFAULT_USD_MID_MARKET
        val fairInr = foreignAmt * midMarket
        val chargedInr = terms.chargedInr.takeIf { it > 0.0 } ?: (fairInr + terms.extraFeesInr)

        val hiddenLoss = (chargedInr - fairInr).coerceAtLeast(0.0)
        val markupPct = if (fairInr > 0.0) (hiddenLoss / fairInr) * 100.0 else 0.0

        val breakdown = buildString {
            appendLine("1. Foreign Spend: ${round2(foreignAmt)} ${terms.foreignCurrency}")
            appendLine("2. Mid-Market Benchmark (1 ${terms.foreignCurrency} = ₹${round2(midMarket)}): ₹${round2(fairInr)}")
            appendLine("3. Billed / DCC Amount: ₹${round2(chargedInr)}")
            append("4. Hidden FX/DCC Markup: ₹${round2(hiddenLoss)} (${round2(markupPct)}% spread)")
        }

        return DeterministicAuditMath(
            toolExecuted = AgentConstants.TOOL_FX_DCC,
            trueTotalOutflowInr = round2(chargedInr),
            hiddenCostInr = round2(hiddenLoss),
            effectiveAprPct = 0.0,
            gstOrMarkupComponentInr = round2(hiddenLoss),
            fxMarkupPct = round2(markupPct),
            formulaBreakdown = breakdown
        )
    }

    fun handleUnsupportedDocument(): DeterministicAuditMath {
        return DeterministicAuditMath(
            toolExecuted = "unsupported_document_filter",
            trueTotalOutflowInr = 0.0,
            hiddenCostInr = 0.0,
            effectiveAprPct = 0.0,
            gstOrMarkupComponentInr = 0.0,
            formulaBreakdown = "No financial calculations performed. The uploaded image or text contains no recognized loan, EMI, or FX rate terms."
        )
    }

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

    private fun presentValue(payment: Double, monthlyRate: Double, months: Int): Double {
        if (monthlyRate <= 1e-9) return payment * months
        var sum = 0.0
        for (k in 1..months) {
            sum += payment / (1.0 + monthlyRate).pow(k)
        }
        return sum
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
