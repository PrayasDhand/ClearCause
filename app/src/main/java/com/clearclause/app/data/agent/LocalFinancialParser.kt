package com.clearclause.app.data.agent

import com.clearclause.app.core.constants.FinancialConstants
import com.clearclause.app.core.constants.ParserConstants
import com.clearclause.app.domain.model.DocumentCategory
import com.clearclause.app.domain.model.ExtractedFinancialTerms

object LocalFinancialParser {

    fun classifyText(text: String, hintTitle: String): DocumentCategory {
        val combined = "$hintTitle $text".lowercase()
        val hasFinancialKeywords = ParserConstants.FINANCIAL_KEYWORDS.any { combined.contains(it) }

        if (!hasFinancialKeywords) {
            return DocumentCategory.UNSUPPORTED
        }

        return when {
            ParserConstants.FX_KEYWORDS.any { combined.contains(it) } ->
                DocumentCategory.FX_RECEIPT

            ParserConstants.NO_COST_EMI_KEYWORDS.any { combined.contains(it) } ->
                DocumentCategory.NO_COST_EMI

            ParserConstants.LOAN_KEYWORDS.any { combined.contains(it) } ->
                DocumentCategory.LOAN_OFFER

            else -> DocumentCategory.UNSUPPORTED
        }
    }

    fun extractTerms(
        text: String,
        category: DocumentCategory,
        sampleId: String?
    ): ExtractedFinancialTerms {
        if (text.isBlank()) {
            return defaultTermsForCategory(category, sampleId)
        }

        val amount = findNumberAfter(text, ParserConstants.AMOUNT_PREFIXES) ?: 0.0
        val tenure = findNumberAfter(text, ParserConstants.TENURE_PREFIXES)?.toInt()
            ?: findNumberBefore(text, ParserConstants.TENURE_SUFFIXES)?.toInt()
            ?: 0
        val rate = findNumberAfter(text, ParserConstants.RATE_PREFIXES)
            ?: findNumberBefore(text, ParserConstants.RATE_SUFFIXES)
            ?: 0.0
        val emi = findNumberAfter(text, ParserConstants.EMI_PREFIXES) ?: 0.0
        val procFee = findNumberAfter(text, ParserConstants.FEE_PREFIXES) ?: 0.0
        val docFee = findNumberAfter(text, ParserConstants.DOC_FEE_PREFIXES) ?: 0.0
        val discount = findNumberAfter(text, ParserConstants.DISCOUNT_PREFIXES) ?: 0.0

        val fxAmt = findNumberBefore(text, ParserConstants.FX_AMT_SUFFIXES) ?: 0.0
        val midRate = findNumberAfter(text, ParserConstants.MID_MARKET_PREFIXES) ?: FinancialConstants.DEFAULT_USD_MID_MARKET
        val chargedInr = findNumberAfter(text, ParserConstants.BILLED_PREFIXES) ?: 0.0

        val clauses = text.lines()
            .map { it.trim() }
            .filter { it.length > 10 }
            .take(4)

        val merchant = text.lines().firstOrNull { it.isNotBlank() }?.take(38) ?: ParserConstants.DEFAULT_MERCHANT_NAME

        if (amount == 0.0 && fxAmt == 0.0 && procFee == 0.0 && emi == 0.0) {
            return defaultTermsForCategory(DocumentCategory.UNSUPPORTED, sampleId)
        }

        return when (category) {
            DocumentCategory.FX_RECEIPT -> ExtractedFinancialTerms(
                merchantOrLender = merchant,
                principalInr = fxAmt * midRate,
                tenureMonths = 1,
                advertisedInterestPct = 0.0,
                advertisedMonthlyEmiInr = 0.0,
                processingFeeInr = 0.0,
                extraFeesInr = 0.0,
                upfrontDiscountInr = 0.0,
                gstRatePct = FinancialConstants.INDIA_GST_RATE_PCT,
                foreignAmount = fxAmt,
                foreignCurrency = "USD",
                midMarketRate = midRate,
                chargedInr = chargedInr,
                extractedClauses = clauses
            )

            else -> ExtractedFinancialTerms(
                merchantOrLender = merchant,
                principalInr = amount,
                tenureMonths = tenure.coerceIn(0, 120),
                advertisedInterestPct = rate,
                advertisedMonthlyEmiInr = emi,
                processingFeeInr = procFee,
                extraFeesInr = docFee,
                upfrontDiscountInr = discount,
                gstRatePct = FinancialConstants.INDIA_GST_RATE_PCT,
                extractedClauses = clauses
            )
        }
    }

    private fun defaultTermsForCategory(category: DocumentCategory, sampleId: String?): ExtractedFinancialTerms {
        return ExtractedFinancialTerms(
            merchantOrLender = ParserConstants.DEFAULT_NON_FINANCIAL_MERCHANT,
            principalInr = 0.0,
            tenureMonths = 0,
            advertisedInterestPct = 0.0,
            advertisedMonthlyEmiInr = 0.0,
            processingFeeInr = 0.0,
            extraFeesInr = 0.0,
            upfrontDiscountInr = 0.0,
            gstRatePct = 0.0,
            extractedClauses = listOf(ParserConstants.CLAUSE_NON_FINANCIAL_1, ParserConstants.CLAUSE_NON_FINANCIAL_2)
        )
    }

    private fun findNumberAfter(text: String, prefixes: List<String>): Double? {
        for (prefix in prefixes) {
            val regex = Regex("""$prefix\s*[:\-=]?\s*[₹$]?\s*([0-9][0-9,]*\.?[0-9]*)""", RegexOption.IGNORE_CASE)
            val match = regex.find(text)
            val num = match?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            if (num != null) return num
        }
        return null
    }

    private fun findNumberBefore(text: String, suffixes: List<String>): Double? {
        for (suffix in suffixes) {
            val regex = Regex("""([0-9][0-9,]*\.?[0-9]*)\s*$suffix""", RegexOption.IGNORE_CASE)
            val match = regex.find(text)
            val num = match?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            if (num != null) return num
        }
        return null
    }
}
