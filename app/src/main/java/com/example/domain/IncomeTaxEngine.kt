package com.example.domain

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

enum class TaxRegime(val labelHi: String, val labelEn: String) {
    NEW("नई कर व्यवस्था (New Regime)", "New Regime"),
    OLD("पुरानी कर व्यवस्था (Old Regime)", "Old Regime")
}

data class TaxSlabRule(
    val labelHi: String,
    val rateLabel: String,
    val minIncome: Long,
    val maxIncome: Long?,
    val ratePercent: Int
)

data class ComputedSlabLine(
    val labelHi: String,
    val rateLabel: String,
    val taxableAmount: Long,
    val taxAmount: Long
)

data class TaxRegimeRules(
    val financialYear: String,
    val assessmentYear: String,
    val standardDeduction: Long,
    val section87aMaxIncome: Long,
    val section87aMaxRebate: Long,
    val marginalReliefEnabled: Boolean,
    val slabs: List<TaxSlabRule>,
    val cessPercent: Double = 4.0,
    val allow80C: Boolean = false,
    val max80C: Long = 150000L,
    val allowProTax: Boolean = false,
    val allowHra: Boolean = false,
    val allow80D: Boolean = false
)

data class IncomeTaxInput(
    val employeeName: String = "",
    val designation: String = "उच्च माध्यमिक शिक्षक",
    val panNo: String = "",
    val treasuryCode: String = "11",
    val financialYear: String = "2025-26",
    val regime: TaxRegime = TaxRegime.NEW,
    val monthlyBasicPay: Long = 52000L,
    val daPercent: Int = 50,
    val monthlyHra: Long = 4160L,
    val annualArrears: Long = 0L,
    val otherIncome: Long = 0L,
    val annualProTax: Long = 2500L,
    val deduction80C: Long = 150000L,
    val deduction80D: Long = 0L,
    val hraExemption: Long = 0L,
    val tdsAlreadyPaid: Long = 0L
)

data class IncomeTaxResult(
    val financialYear: String,
    val assessmentYear: String,
    val regime: TaxRegime,
    val annualBasic: Long,
    val annualDa: Long,
    val annualHra: Long,
    val annualGrossSalary: Long,
    val grossTotalIncome: Long,
    val standardDeduction: Long,
    val chapter6ADeductions: Long,
    val taxableIncome: Long,
    val slabLines: List<ComputedSlabLine>,
    val slabTaxBeforeRebate: Long,
    val rebate87A: Long,
    val marginalRelief: Long,
    val taxAfterRebate: Long,
    val healthEducationCess: Long,
    val totalTaxLiability: Long,
    val tdsPaid: Long,
    val balancePayableOrRefund: Long
)

object IncomeTaxEngine {
    val SUPPORTED_FINANCIAL_YEARS = listOf("2024-25", "2025-26", "2026-27")

    fun getRules(financialYear: String, regime: TaxRegime): TaxRegimeRules {
        val ay = when (financialYear) {
            "2024-25" -> "2025-26"
            "2025-26" -> "2026-27"
            else -> "2027-28"
        }

        if (regime == TaxRegime.OLD) {
            return TaxRegimeRules(
                financialYear = financialYear,
                assessmentYear = ay,
                standardDeduction = 50_000L,
                section87aMaxIncome = 500_000L,
                section87aMaxRebate = 12_500L,
                marginalReliefEnabled = false,
                slabs = listOf(
                    TaxSlabRule("रू. 0 से रू. 2.50 लाख तक", "Nil", 0, 250_000, 0),
                    TaxSlabRule("रू. 2.50 लाख से 5.00 लाख तक", "5%", 250_000, 500_000, 5),
                    TaxSlabRule("रू. 5.00 लाख से 10.00 लाख तक", "20%", 500_000, 1_000_000, 20),
                    TaxSlabRule("रू. 10.00 लाख से अधिक", "30%", 1_000_000, null, 30)
                ),
                allow80C = true,
                max80C = 150_000L,
                allowProTax = true,
                allowHra = true,
                allow80D = true
            )
        }

        return if (financialYear == "2024-25") {
            TaxRegimeRules(
                financialYear = financialYear,
                assessmentYear = ay,
                standardDeduction = 75_000L,
                section87aMaxIncome = 700_000L,
                section87aMaxRebate = 25_000L,
                marginalReliefEnabled = true,
                slabs = listOf(
                    TaxSlabRule("रू. 0 से रू. 3.00 लाख तक", "Nil", 0, 300_000, 0),
                    TaxSlabRule("रू. 3.00 लाख से 7.00 लाख तक", "5%", 300_000, 700_000, 5),
                    TaxSlabRule("रू. 7.00 लाख से 10.00 लाख तक", "10%", 700_000, 1_000_000, 10),
                    TaxSlabRule("रू. 10.00 लाख से 12.00 लाख तक", "15%", 1_000_000, 1_200_000, 15),
                    TaxSlabRule("रू. 12.00 लाख से 15.00 लाख तक", "20%", 1_200_000, 1_500_000, 20),
                    TaxSlabRule("रू. 15.00 लाख से अधिक", "30%", 1_500_000, null, 30)
                )
            )
        } else {
            TaxRegimeRules(
                financialYear = financialYear,
                assessmentYear = ay,
                standardDeduction = 75_000L,
                section87aMaxIncome = 1_200_000L,
                section87aMaxRebate = 60_000L,
                marginalReliefEnabled = true,
                slabs = listOf(
                    TaxSlabRule("रू. 0 से रू. 4.00 लाख तक", "Nil", 0, 400_000, 0),
                    TaxSlabRule("रू. 4.00 लाख से 8.00 लाख तक", "5%", 400_000, 800_000, 5),
                    TaxSlabRule("रू. 8.00 लाख से 12.00 लाख तक", "10%", 800_000, 1_200_000, 10),
                    TaxSlabRule("रू. 12.00 लाख से 16.00 लाख तक", "15%", 1_200_000, 1_600_000, 15),
                    TaxSlabRule("रू. 16.00 लाख से 20.00 लाख तक", "20%", 1_600_000, 2_000_000, 20),
                    TaxSlabRule("रू. 20.00 लाख से 24.00 लाख तक", "25%", 2_000_000, 2_400_000, 25),
                    TaxSlabRule("रू. 24.00 लाख से अधिक", "30%", 2_400_000, null, 30)
                )
            )
        }
    }

    fun calculate(input: IncomeTaxInput): IncomeTaxResult {
        val rules = getRules(input.financialYear, input.regime)

        val annualBasic = input.monthlyBasicPay * 12L
        val annualDa = ((input.monthlyBasicPay * input.daPercent) / 100.0).roundToLong() * 12L
        val annualHra = input.monthlyHra * 12L
        val annualGrossSalary = annualBasic + annualDa + annualHra + input.annualArrears
        val grossTotalIncome = annualGrossSalary + input.otherIncome

        val stdDed = min(rules.standardDeduction, annualGrossSalary)
        val proTaxDed = if (rules.allowProTax) min(input.annualProTax, 2500L) else 0L
        val hraDed = if (rules.allowHra) input.hraExemption else 0L
        val sec80C = if (rules.allow80C) min(input.deduction80C, rules.max80C) else 0L
        val sec80D = if (rules.allow80D) input.deduction80D else 0L
        val chapter6A = proTaxDed + hraDed + sec80C + sec80D

        val rawTaxable = max(0L, grossTotalIncome - stdDed - chapter6A)
        val taxableIncome = ((rawTaxable + 5L) / 10L) * 10L

        val slabLines = rules.slabs.map { slab ->
            val upper = slab.maxIncome ?: Long.MAX_VALUE
            val inSlab = if (taxableIncome > slab.minIncome) {
                min(taxableIncome, upper) - slab.minIncome
            } else {
                0L
            }
            val tax = ((inSlab * slab.ratePercent) / 100.0).roundToLong()
            ComputedSlabLine(
                labelHi = slab.labelHi,
                rateLabel = slab.rateLabel,
                taxableAmount = inSlab,
                taxAmount = tax
            )
        }

        val slabTax = slabLines.sumOf { it.taxAmount }
        val rebate87A = if (taxableIncome <= rules.section87aMaxIncome) {
            min(slabTax, rules.section87aMaxRebate)
        } else {
            0L
        }

        var taxAfterRebate = max(0L, slabTax - rebate87A)
        var marginalRelief = 0L
        if (rules.marginalReliefEnabled && taxableIncome > rules.section87aMaxIncome) {
            val excessIncome = taxableIncome - rules.section87aMaxIncome
            if (taxAfterRebate > excessIncome) {
                marginalRelief = taxAfterRebate - excessIncome
                taxAfterRebate = excessIncome
            }
        }

        val cess = ((taxAfterRebate * rules.cessPercent) / 100.0).roundToLong()
        val totalTax = ((taxAfterRebate + cess + 5L) / 10L) * 10L
        val balance = totalTax - input.tdsAlreadyPaid

        return IncomeTaxResult(
            financialYear = rules.financialYear,
            assessmentYear = rules.assessmentYear,
            regime = input.regime,
            annualBasic = annualBasic,
            annualDa = annualDa,
            annualHra = annualHra,
            annualGrossSalary = annualGrossSalary,
            grossTotalIncome = grossTotalIncome,
            standardDeduction = stdDed,
            chapter6ADeductions = chapter6A,
            taxableIncome = taxableIncome,
            slabLines = slabLines,
            slabTaxBeforeRebate = slabTax,
            rebate87A = rebate87A,
            marginalRelief = marginalRelief,
            taxAfterRebate = taxAfterRebate,
            healthEducationCess = cess,
            totalTaxLiability = totalTax,
            tdsPaid = input.tdsAlreadyPaid,
            balancePayableOrRefund = balance
        )
    }
}
