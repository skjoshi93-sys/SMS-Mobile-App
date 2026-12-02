package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.IncomeTaxEngine
import com.example.domain.IncomeTaxInput
import com.example.domain.IncomeTaxResult
import com.example.domain.TaxRegime
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalBlue
import java.text.NumberFormat
import java.util.Locale

private fun formatInr(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
    return "₹${nf.format(amount)}"
}

@Composable
fun IncomeTaxScreen(
    input: IncomeTaxInput,
    result: IncomeTaxResult,
    onUpdateInput: ((IncomeTaxInput) -> IncomeTaxInput) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalBlue)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFFFDE68A))
                        Text(
                            text = "आयकर गणना पत्रक (Income Tax APA)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "वित्तीय वर्ष ${result.financialYear} • कर निर्धारण वर्ष ${result.assessmentYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDBEAFE)
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("कुल कर देयता (Total Tax)", style = MaterialTheme.typography.labelMedium, color = Color(0xFFBFDBFE))
                            Text(
                                text = formatInr(result.totalTaxLiability),
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (result.balancePayableOrRefund >= 0) "शेष देय (Payable)" else "वापसी (Refund)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFDE68A)
                            )
                            Text(
                                text = formatInr(kotlin.math.abs(result.balancePayableOrRefund)),
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = if (result.balancePayableOrRefund <= 0) Color(0xFF6EE7B7) else Color(0xFFFDE68A)
                            )
                        }
                    }
                }
            }
        }

        // Financial Year & Regime Selection
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("वित्तीय वर्ष (Financial Year)", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(IncomeTaxEngine.SUPPORTED_FINANCIAL_YEARS) { fy ->
                            FilterChip(
                                selected = input.financialYear == fy,
                                onClick = { onUpdateInput { it.copy(financialYear = fy) } },
                                label = { Text("FY $fy") },
                                modifier = Modifier.testTag("tax_fy_$fy")
                            )
                        }
                    }

                    Text("कर व्यवस्था (Tax Regime)", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TaxRegime.entries.forEach { regime ->
                            FilterChip(
                                selected = input.regime == regime,
                                onClick = { onUpdateInput { it.copy(regime = regime) } },
                                label = { Text(regime.labelEn) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tax_regime_${regime.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Sheet A: Employee & Salary Inputs
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sheet A: वेतन एवं कर्मचारी विवरण (12 माह)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = input.employeeName,
                        onValueChange = { v -> onUpdateInput { it.copy(employeeName = v) } },
                        label = { Text("कर्मचारी का नाम (Employee Name)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = input.designation,
                            onValueChange = { v -> onUpdateInput { it.copy(designation = v) } },
                            label = { Text("पदनाम") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = input.panNo,
                            onValueChange = { v -> onUpdateInput { it.copy(panNo = v.uppercase().take(10)) } },
                            label = { Text("PAN No.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumericField(
                            label = "मासिक मूल वेतन (Basic)",
                            value = input.monthlyBasicPay,
                            onValueChange = { v -> onUpdateInput { it.copy(monthlyBasicPay = v) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tax_basic_input")
                        )
                        NumericField(
                            label = "महंगाई भत्ता (DA %)",
                            value = input.daPercent.toLong(),
                            onValueChange = { v -> onUpdateInput { it.copy(daPercent = v.toInt().coerceIn(0, 150)) } },
                            modifier = Modifier.weight(0.75f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumericField(
                            label = "मासिक HRA",
                            value = input.monthlyHra,
                            onValueChange = { v -> onUpdateInput { it.copy(monthlyHra = v) } },
                            modifier = Modifier.weight(1f)
                        )
                        NumericField(
                            label = "वार्षिक एरियर (Arrears)",
                            value = input.annualArrears,
                            onValueChange = { v -> onUpdateInput { it.copy(annualArrears = v) } },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumericField(
                            label = "अन्य आय (Other Income)",
                            value = input.otherIncome,
                            onValueChange = { v -> onUpdateInput { it.copy(otherIncome = v) } },
                            modifier = Modifier.weight(1f)
                        )
                        NumericField(
                            label = "पूर्व कटौती (TDS Paid)",
                            value = input.tdsAlreadyPaid,
                            onValueChange = { v -> onUpdateInput { it.copy(tdsAlreadyPaid = v) } },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (input.regime == TaxRegime.OLD) {
                        HorizontalDivider()
                        Text(
                            text = "पुरानी व्यवस्था कटौतियाँ (Old Regime Deductions)",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericField(
                                label = "धारा 80C (अधिकतम 1.5L)",
                                value = input.deduction80C,
                                onValueChange = { v -> onUpdateInput { it.copy(deduction80C = v) } },
                                modifier = Modifier.weight(1f)
                            )
                            NumericField(
                                label = "धारा 80D (मेडिकल)",
                                value = input.deduction80D,
                                onValueChange = { v -> onUpdateInput { it.copy(deduction80D = v) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericField(
                                label = "व्यवसाय कर (Pro Tax)",
                                value = input.annualProTax,
                                onValueChange = { v -> onUpdateInput { it.copy(annualProTax = v) } },
                                modifier = Modifier.weight(1f)
                            )
                            NumericField(
                                label = "HRA छूट",
                                value = input.hraExemption,
                                onValueChange = { v -> onUpdateInput { it.copy(hraExemption = v) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Sheet B: Computation & Slabs Breakdown
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Sheet B: आयकर संगणना विवरण (Tax Computation)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    TaxLineRow("वार्षिक मूल वेतन (Basic x 12)", result.annualBasic)
                    TaxLineRow("वार्षिक महंगाई भत्ता (DA)", result.annualDa)
                    TaxLineRow("वार्षिक HRA", result.annualHra)
                    TaxLineRow("सकल वेतन आय (Gross Salary)", result.annualGrossSalary, bold = true)
                    TaxLineRow("सकल कुल आय (Gross Total Income)", result.grossTotalIncome)
                    TaxLineRow("मानक कटौती (Standard Deduction)", -result.standardDeduction, highlight = EmeraldAccent)
                    if (result.chapter6ADeductions > 0) {
                        TaxLineRow("अध्याय VI-A एवं अन्य कटौतियाँ", -result.chapter6ADeductions, highlight = EmeraldAccent)
                    }
                    HorizontalDivider()
                    TaxLineRow("करयोग्य आय (Taxable Income)", result.taxableIncome, bold = true)

                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("स्लैबवार कर गणना (Slab Breakdown)", style = MaterialTheme.typography.labelLarge)
                            result.slabLines.forEach { slab ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${slab.labelHi} (${slab.rateLabel})",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatInr(slab.taxAmount),
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    TaxLineRow("कुल स्लैब कर (Slab Tax)", result.slabTaxBeforeRebate)
                    if (result.rebate87A > 0) {
                        TaxLineRow("धारा 87A छूट (Rebate)", -result.rebate87A, highlight = EmeraldAccent)
                    }
                    if (result.marginalRelief > 0) {
                        TaxLineRow("सीमांत राहत (Marginal Relief)", -result.marginalRelief, highlight = EmeraldAccent)
                    }
                    TaxLineRow("स्वास्थ्य एवं शिक्षा उपकर (4% Cess)", result.healthEducationCess)
                    HorizontalDivider()
                    TaxLineRow("कुल देय आयकर (Total Tax Liability)", result.totalTaxLiability, bold = true)
                    TaxLineRow("पूर्व जमा TDS", -result.tdsPaid)
                    TaxLineRow(
                        label = if (result.balancePayableOrRefund >= 0) "शेष देय कर (Balance Payable)" else "कर वापसी (Refund Due)",
                        amount = kotlin.math.abs(result.balancePayableOrRefund),
                        bold = true,
                        highlight = if (result.balancePayableOrRefund <= 0) EmeraldAccent else MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val summary = buildString {
                                appendLine("आयकर गणना पत्रक (Income Tax APA)")
                                appendLine("शासकीय मॉडल उ.मा.वि., धार (म.प्र.)")
                                appendLine("FY ${result.financialYear} | AY ${result.assessmentYear} | ${result.regime.labelEn}")
                                if (input.employeeName.isNotBlank()) appendLine("कर्मचारी: ${input.employeeName} (${input.designation})")
                                if (input.panNo.isNotBlank()) appendLine("PAN: ${input.panNo}")
                                appendLine("सकल कुल आय: ${formatInr(result.grossTotalIncome)}")
                                appendLine("मानक कटौती: ${formatInr(result.standardDeduction)}")
                                appendLine("करयोग्य आय: ${formatInr(result.taxableIncome)}")
                                appendLine("कुल कर देयता (4% उपकर सहित): ${formatInr(result.totalTaxLiability)}")
                                appendLine("शेष देय / वापसी: ${formatInr(result.balancePayableOrRefund)}")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Income Tax Summary"))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tax_share_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text("गणना सारांश साझा करें (Share Sheet B)")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun NumericField(
    label: String,
    value: Long,
    onValueChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = if (value == 0L) "" else value.toString(),
        onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }
            onValueChange(digits.toLongOrNull() ?: 0L)
        },
        label = { Text(label, maxLines = 1) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun TaxLineRow(
    label: String,
    amount: Long,
    bold: Boolean = false,
    highlight: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (amount < 0) "- ${formatInr(-amount)}" else formatInr(amount),
            fontFamily = MonoFontFamily,
            style = if (bold) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = highlight ?: MaterialTheme.colorScheme.onSurface
        )
    }
}
