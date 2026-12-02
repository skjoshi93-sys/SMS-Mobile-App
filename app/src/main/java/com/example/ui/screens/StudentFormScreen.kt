package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StudentEntity
import com.example.domain.CategoryStandardizer
import com.example.domain.IdFormatters
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormScreen(
    existingStudent: StudentEntity?,
    onBack: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    val todayFormatted = remember {
        SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
    }

    var scholarNo by remember(existingStudent) { mutableStateOf(existingStudent?.scholarNo ?: "") }
    var admissionDate by remember(existingStudent) { mutableStateOf(existingStudent?.admissionDate?.ifBlank { todayFormatted } ?: todayFormatted) }
    var studentName by remember(existingStudent) { mutableStateOf(existingStudent?.studentName ?: "") }
    var fatherName by remember(existingStudent) { mutableStateOf(existingStudent?.fatherName ?: "") }
    var motherName by remember(existingStudent) { mutableStateOf(existingStudent?.motherName ?: "") }
    var className by remember(existingStudent) { mutableStateOf(existingStudent?.className ?: "9th") }
    var section by remember(existingStudent) { mutableStateOf(existingStudent?.section ?: "A") }
    var dob by remember(existingStudent) { mutableStateOf(existingStudent?.dob ?: "") }
    var gender by remember(existingStudent) { mutableStateOf(existingStudent?.gender ?: "Male") }
    var religion by remember(existingStudent) { mutableStateOf(existingStudent?.religion ?: "हिन्दू") }
    var caste by remember(existingStudent) { mutableStateOf(existingStudent?.caste ?: CategoryStandardizer.HINDI_GENERAL) }
    var subCaste by remember(existingStudent) { mutableStateOf(existingStudent?.subCaste ?: "") }
    var mobile by remember(existingStudent) { mutableStateOf(existingStudent?.mobile ?: "") }
    var address by remember(existingStudent) { mutableStateOf(existingStudent?.address ?: "") }
    var samagraId by remember(existingStudent) { mutableStateOf(IdFormatters.formatSamagraId(existingStudent?.samagraId)) }
    var penNumber by remember(existingStudent) { mutableStateOf(IdFormatters.formatPenNumber(existingStudent?.penNumber)) }
    var apaarId by remember(existingStudent) { mutableStateOf(IdFormatters.formatApaarId(existingStudent?.apaarId)) }
    var previousSchool by remember(existingStudent) { mutableStateOf(existingStudent?.previousSchool ?: "") }
    var lastClassStudy by remember(existingStudent) { mutableStateOf(existingStudent?.lastClassStudy ?: "") }
    var lastClassYear by remember(existingStudent) { mutableStateOf(existingStudent?.lastClassYear ?: "") }
    var lastClassResult by remember(existingStudent) { mutableStateOf(existingStudent?.lastClassResult ?: CategoryStandardizer.RESULT_OPTIONS.first()) }
    var remarks by remember(existingStudent) { mutableStateOf(existingStudent?.remarks ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val dobHindiWords = remember(dob) { IdFormatters.convertDobToHindiWords(dob) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingStudent == null) "नया छात्र प्रवेश (Register Student)" else "छात्र विवरण संपादन",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle("1. प्रवेश एवं पहचान विवरण (Admission & Identity)")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = scholarNo,
                    onValueChange = { scholarNo = it; validationError = null },
                    label = { Text("स्कॉलर नं. *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("form_scholar_no")
                )
                OutlinedTextField(
                    value = admissionDate,
                    onValueChange = { admissionDate = it },
                    label = { Text("प्रवेश दिनांक (DD-MM-YYYY)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = studentName,
                onValueChange = { studentName = it; validationError = null },
                label = { Text("छात्र / छात्रा का नाम (Student Name) *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("form_student_name")
            )

            OutlinedTextField(
                value = fatherName,
                onValueChange = { fatherName = it; validationError = null },
                label = { Text("पिता का नाम (Father's Name) *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("form_father_name")
            )

            OutlinedTextField(
                value = motherName,
                onValueChange = { motherName = it },
                label = { Text("माता का नाम (Mother's Name)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Class & Section Selectors
            Text("कक्षा (Class)", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CategoryStandardizer.CLASS_OPTIONS) { cls ->
                    FilterChip(
                        selected = className == cls,
                        onClick = { className = cls },
                        label = { Text(cls) }
                    )
                }
            }

            Text("वर्ग (Section) एवं लिंग (Gender)", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryStandardizer.SECTION_OPTIONS.forEach { sec ->
                    FilterChip(
                        selected = section == sec,
                        onClick = { section = sec },
                        label = { Text(sec) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = gender == "Male",
                    onClick = { gender = "Male" },
                    label = { Text("बालक (Male)") }
                )
                FilterChip(
                    selected = gender == "Female",
                    onClick = { gender = "Female" },
                    label = { Text("बालिका (Female)") }
                )
            }

            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("जन्म दिनांक (DD-MM-YYYY)") },
                supportingText = if (dobHindiWords.isNotEmpty()) {
                    { Text("शब्दों में: $dobHindiWords", color = MaterialTheme.colorScheme.primary) }
                } else null,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("form_dob")
            )

            SectionTitle("2. श्रेणी एवं धर्म (Category & Religion)")

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CategoryStandardizer.ALL_CATEGORIES) { cat ->
                    FilterChip(
                        selected = caste == cat,
                        onClick = { caste = cat },
                        label = { Text(cat) }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CategoryStandardizer.RELIGION_OPTIONS) { rel ->
                    FilterChip(
                        selected = religion == rel,
                        onClick = { religion = rel },
                        label = { Text(rel) }
                    )
                }
            }

            OutlinedTextField(
                value = subCaste,
                onValueChange = { subCaste = it },
                label = { Text("उप-जाति (Sub-Caste)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SectionTitle("3. शासकीय आईडी (Samagra / PEN / APAAR)")

            OutlinedTextField(
                value = samagraId,
                onValueChange = { samagraId = IdFormatters.formatSamagraId(it) },
                label = { Text("समग्र आईडी (Samagra ID - 9 Digits)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("form_samagra")
            )

            OutlinedTextField(
                value = penNumber,
                onValueChange = { penNumber = IdFormatters.formatPenNumber(it) },
                label = { Text("पेन नंबर (UDISE PEN - 11 Digits)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = apaarId,
                onValueChange = { apaarId = IdFormatters.formatApaarId(it) },
                label = { Text("अपार आईडी (APAAR ID - 12 Digits)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SectionTitle("4. संपर्क एवं पूर्व विद्यालय विवरण")

            OutlinedTextField(
                value = mobile,
                onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
                label = { Text("मोबाइल नंबर (10 Digits)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("निवास का पता (Address)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = previousSchool,
                onValueChange = { previousSchool = it },
                label = { Text("पूर्व विद्यालय का नाम (Previous School)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = lastClassStudy,
                    onValueChange = { lastClassStudy = it },
                    label = { Text("पिछली कक्षा") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lastClassYear,
                    onValueChange = { lastClassYear = it },
                    label = { Text("परीक्षा वर्ष") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CategoryStandardizer.RESULT_OPTIONS) { res ->
                    FilterChip(
                        selected = lastClassResult == res,
                        onClick = { lastClassResult = res },
                        label = { Text(res) }
                    )
                }
            }

            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                label = { Text("विशेष टिप्पणी (Remarks)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            validationError?.let { err ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    when {
                        scholarNo.isBlank() -> validationError = "कृपया स्कॉलर नंबर दर्ज करें"
                        studentName.isBlank() -> validationError = "कृपया छात्र का नाम दर्ज करें"
                        fatherName.isBlank() -> validationError = "कृपया पिता का नाम दर्ज करें"
                        else -> {
                            val entity = (existingStudent ?: StudentEntity()).copy(
                                scholarNo = scholarNo.trim(),
                                admissionDate = admissionDate.trim(),
                                studentName = studentName.trim(),
                                fatherName = fatherName.trim(),
                                motherName = motherName.trim(),
                                className = className,
                                section = section,
                                dob = dob.trim(),
                                gender = gender,
                                religion = religion,
                                caste = caste,
                                subCaste = subCaste.trim(),
                                mobile = mobile.trim(),
                                address = address.trim(),
                                samagraId = IdFormatters.cleanIdValue(samagraId),
                                penNumber = IdFormatters.cleanIdValue(penNumber),
                                apaarId = IdFormatters.cleanIdValue(apaarId),
                                previousSchool = previousSchool.trim(),
                                lastClassStudy = lastClassStudy.trim(),
                                lastClassYear = lastClassYear.trim(),
                                lastClassResult = lastClassResult,
                                remarks = remarks.trim()
                            )
                            onSave(entity)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("form_save_student_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = if (existingStudent == null) "छात्र पंजीकृत करें (Save)" else "परिवर्तन सहेजें (Update)",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 6.dp)
    )
}
