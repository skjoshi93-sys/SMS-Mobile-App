package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StudentEntity
import com.example.domain.CategoryStandardizer
import com.example.domain.IdFormatters
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OfficialCertificateFontFamily
import com.example.ui.theme.RoyalBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailTcScreen(
    student: StudentEntity,
    initialTabTc: Boolean,
    canEdit: Boolean,
    canGenerateTc: Boolean,
    onBack: () -> Unit,
    onEditStudent: () -> Unit,
    onIssueTc: (tcDate: String, reason: String, conduct: String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember(initialTabTc) { mutableIntStateOf(if (initialTabTc) 1 else 0) }
    var showIssueDialog by remember { mutableStateOf(false) }

    val todayStr = remember { SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date()) }
    var tcDateInput by remember(student) { mutableStateOf(student.tcIssueDate.ifBlank { todayStr }) }
    var leavingReasonInput by remember(student) { mutableStateOf(student.leavingReason.ifBlank { "उच्च अध्ययन हेतु" }) }
    var conductInput by remember(student) { mutableStateOf(student.conduct.ifBlank { "उत्तम (Excellent)" }) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(student.studentName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Scholar #${student.scholarNo} • कक्षा ${student.className}-${student.section}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (canEdit) {
                        IconButton(onClick = onEditStudent) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.action_edit)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            val shareText = buildOfficialShareText(student)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Transfer Certificate - ${student.studentName}")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Certificate / Record"))
                        },
                        modifier = Modifier.testTag("detail_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.action_share)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("स्कॉलर पंजी पृष्ठ") },
                    modifier = Modifier.testTag("tab_scholar_page")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("स्थानांतरण प्रमाण-पत्र (TC)") },
                    modifier = Modifier.testTag("tab_transfer_certificate")
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedTab == 0) {
                    ScholarRegisterPageCard(student = student)
                } else {
                    TransferCertificatePreviewCard(student = student)

                    if (canGenerateTc) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showIssueDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("btn_issue_tc"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                Text(if (student.isTcGenerated) "टी.सी. अपडेट करें" else "टी.सी. जारी करें")
                            }
                            OutlinedButton(
                                onClick = {
                                    val shareText = buildOfficialShareText(student)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Transfer Certificate"))
                                },
                                modifier = Modifier.height(50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                Text("साझा करें")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showIssueDialog) {
        AlertDialog(
            onDismissRequest = { showIssueDialog = false },
            title = { Text("स्थानांतरण प्रमाण-पत्र (TC) जारी करें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tcDateInput,
                        onValueChange = { tcDateInput = it },
                        label = { Text("टी.सी. दिनांक (DD-MM-YYYY)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = leavingReasonInput,
                        onValueChange = { leavingReasonInput = it },
                        label = { Text("शाला छोड़ने का कारण") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = conductInput,
                        onValueChange = { conductInput = it },
                        label = { Text("आचरण एवं चरित्र (Conduct)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onIssueTc(tcDateInput.trim(), leavingReasonInput.trim(), conductInput.trim())
                        showIssueDialog = false
                    }
                ) {
                    Text("जारी करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showIssueDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun ScholarRegisterPageCard(student: StudentEntity) {
    val dobWords = remember(student.dob) { IdFormatters.convertDobToHindiWords(student.dob) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, RoyalBlue.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "शासकीय मॉडल उच्चतर माध्यमिक विद्यालय, धार (म.प्र.)",
                fontFamily = OfficialCertificateFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = RoyalBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "दाखिल-खारिज पंजी (Scholar Register Individual Folio)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider()

            OfficialDetailRow("स्कॉलर क्रमांक (Scholar No.)", student.scholarNo, isMono = true)
            OfficialDetailRow("प्रवेश दिनांक (Admission Date)", IdFormatters.formatDateDDMMYYYY(student.admissionDate))
            OfficialDetailRow("विद्यार्थी का नाम", student.studentName)
            OfficialDetailRow("पिता का नाम", student.fatherName)
            OfficialDetailRow("माता का नाम", student.motherName)
            OfficialDetailRow("कक्षा एवं वर्ग", "${student.className} (${student.section})")
            OfficialDetailRow("लिंग (Gender)", if (student.gender == "Female") "बालिका (Female)" else "बालक (Male)")
            OfficialDetailRow("जन्म दिनांक (अंकों में)", IdFormatters.formatDateDDMMYYYY(student.dob))
            if (dobWords.isNotEmpty()) {
                OfficialDetailRow("जन्म दिनांक (शब्दों में)", dobWords)
            }
            OfficialDetailRow("धर्म एवं श्रेणी", "${student.religion} • ${CategoryStandardizer.formatCategoryHindi(student.caste)}")
            if (student.subCaste.isNotBlank()) {
                OfficialDetailRow("उप-जाति", student.subCaste)
            }
            HorizontalDivider()
            OfficialDetailRow("समग्र आईडी (Samagra ID)", IdFormatters.formatSamagraId(student.samagraId), isMono = true)
            OfficialDetailRow("पेन नंबर (PEN)", IdFormatters.formatPenNumber(student.penNumber), isMono = true)
            OfficialDetailRow("अपार आईडी (APAAR ID)", IdFormatters.formatApaarId(student.apaarId), isMono = true)
            OfficialDetailRow("मोबाइल नंबर", student.mobile, isMono = true)
            OfficialDetailRow("पता", student.address)
            OfficialDetailRow("पूर्व विद्यालय", student.previousSchool)
            OfficialDetailRow("गत कक्षा / परिणाम", "${student.lastClassStudy} (${student.lastClassYear}) — ${student.lastClassResult}")
        }
    }
}

@Composable
private fun TransferCertificatePreviewCard(student: StudentEntity) {
    val dobWords = remember(student.dob) { IdFormatters.convertDobToHindiWords(student.dob) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, RoyalBlue),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "स्कॉलर नं.: ${student.scholarNo}",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelLarge
                )
                Surface(
                    color = if (student.isTcGenerated) EmeraldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (student.isTcGenerated) "जारी (ISSUED)" else "प्रारूप (DRAFT)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (student.isTcGenerated) EmeraldAccent else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "शासकीय मॉडल उच्चतर माध्यमिक विद्यालय, धार (म.प्र.)",
                fontFamily = OfficialCertificateFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = RoyalBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "स्कूल शिक्षा विभाग, मध्य प्रदेश शासन",
                fontFamily = OfficialCertificateFontFamily,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Surface(
                color = RoyalBlue,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "स्थानांतरण प्रमाण-पत्र (Transfer Certificate)",
                    fontFamily = OfficialCertificateFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }

            HorizontalDivider()

            Text(
                text = "प्रमाणित किया जाता है कि विद्यार्थी ${student.studentName}, पिता श्री ${student.fatherName}, माता श्रीमती ${student.motherName.ifBlank { "—" }}, इस विद्यालय में कक्षा ${student.className} का नियमित विद्यार्थी रहा/रही है।",
                fontFamily = OfficialCertificateFontFamily,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )

            OfficialDetailRow("जन्म दिनांक", "${IdFormatters.formatDateDDMMYYYY(student.dob)} ${if (dobWords.isNotEmpty()) "($dobWords)" else ""}")
            OfficialDetailRow("प्रवेश दिनांक", IdFormatters.formatDateDDMMYYYY(student.admissionDate))
            OfficialDetailRow("श्रेणी / जाति", "${CategoryStandardizer.formatCategoryHindi(student.caste)} ${student.subCaste}".trim())
            OfficialDetailRow("समग्र आईडी", IdFormatters.formatSamagraId(student.samagraId), isMono = true)
            OfficialDetailRow("पेन नंबर (PEN)", IdFormatters.formatPenNumber(student.penNumber), isMono = true)
            OfficialDetailRow("अपार आईडी (APAAR)", IdFormatters.formatApaarId(student.apaarId), isMono = true)
            OfficialDetailRow("परीक्षा परिणाम", student.lastClassResult)
            OfficialDetailRow("शाला छोड़ने का कारण", student.leavingReason)
            OfficialDetailRow("आचरण एवं चरित्र", student.conduct)
            OfficialDetailRow("टी.सी. दिनांक", IdFormatters.formatDateDDMMYYYY(student.tcIssueDate).ifBlank { "अभी जारी नहीं" })

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("प्रभारी हस्ताक्षर", fontFamily = OfficialCertificateFontFamily, fontWeight = FontWeight.Bold)
                Text("प्राचार्य (हस्ताक्षर एवं सील)", fontFamily = OfficialCertificateFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OfficialDetailRow(label: String, value: String, isMono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.44f)
        )
        Text(
            text = value.ifBlank { "—" },
            fontFamily = if (isMono) MonoFontFamily else OfficialCertificateFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.56f)
        )
    }
}

private fun buildOfficialShareText(s: StudentEntity): String = buildString {
    appendLine("शासकीय मॉडल उच्चतर माध्यमिक विद्यालय, धार (म.प्र.)")
    appendLine("स्थानांतरण प्रमाण-पत्र / स्कॉलर रिकॉर्ड")
    appendLine("--------------------------------------")
    appendLine("स्कॉलर क्रमांक: ${s.scholarNo}")
    appendLine("विद्यार्थी का नाम: ${s.studentName}")
    appendLine("पिता का नाम: ${s.fatherName}")
    appendLine("माता का नाम: ${s.motherName.ifBlank { "-" }}")
    appendLine("कक्षा: ${s.className}-${s.section}")
    appendLine("जन्म दिनांक: ${IdFormatters.formatDateDDMMYYYY(s.dob)}")
    val dobWords = IdFormatters.convertDobToHindiWords(s.dob)
    if (dobWords.isNotEmpty()) appendLine("शब्दों में: $dobWords")
    appendLine("श्रेणी: ${CategoryStandardizer.formatCategoryHindi(s.caste)}")
    if (s.samagraId.isNotBlank()) appendLine("समग्र आईडी: ${IdFormatters.formatSamagraId(s.samagraId)}")
    if (s.penNumber.isNotBlank()) appendLine("पेन नंबर: ${IdFormatters.formatPenNumber(s.penNumber)}")
    if (s.apaarId.isNotBlank()) appendLine("अपार आईडी: ${IdFormatters.formatApaarId(s.apaarId)}")
    appendLine("आचरण: ${s.conduct}")
    appendLine("टी.सी. स्थिति: ${if (s.isTcGenerated) "जारी (${IdFormatters.formatDateDDMMYYYY(s.tcIssueDate)})" else "प्रारूप"}")
}
