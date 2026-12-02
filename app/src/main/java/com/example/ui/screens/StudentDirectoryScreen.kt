package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppUserEntity
import com.example.data.model.StudentEntity
import com.example.data.model.StudentRegisterEntity
import com.example.domain.CategoryStandardizer
import com.example.domain.IdFormatters
import com.example.ui.DirectoryFilterState
import com.example.ui.theme.BoysAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GirlsAccent
import com.example.ui.theme.MonoFontFamily

@Composable
fun StudentDirectoryScreen(
    user: AppUserEntity,
    students: List<StudentEntity>,
    registers: List<StudentRegisterEntity>,
    filters: DirectoryFilterState,
    onUpdateFilters: ((DirectoryFilterState) -> DirectoryFilterState) -> Unit,
    onClearFilters: () -> Unit,
    onAddStudent: () -> Unit,
    onEditStudent: (StudentEntity) -> Unit,
    onOpenStudentDetail: (StudentEntity, Boolean) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<StudentEntity?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search + Sort Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filters.query,
                    onValueChange = { q -> onUpdateFilters { it.copy(query = q) } },
                    placeholder = { Text("नाम, पिता, स्कॉलर नं., समग्र / APAAR खोजें...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.cd_search_students)
                        )
                    },
                    trailingIcon = {
                        if (filters.query.isNotEmpty()) {
                            IconButton(onClick = { onUpdateFilters { it.copy(query = "") } }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("directory_search_input")
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = { onUpdateFilters { it.copy(sortAscending = !it.sortAscending) } },
                        modifier = Modifier.testTag("directory_sort_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Sort scholar order",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Register Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filters.selectedRegisterId == null,
                        onClick = { onUpdateFilters { it.copy(selectedRegisterId = null) } },
                        label = { Text("सभी रजिस्टर") }
                    )
                }
                items(registers, key = { it.id }) { reg ->
                    FilterChip(
                        selected = filters.selectedRegisterId == reg.id,
                        onClick = {
                            onUpdateFilters {
                                it.copy(selectedRegisterId = if (it.selectedRegisterId == reg.id) null else reg.id)
                            }
                        },
                        label = { Text(reg.name) }
                    )
                }
            }

            // Class & Category Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CategoryStandardizer.CLASS_OPTIONS) { cls ->
                    FilterChip(
                        selected = filters.selectedClass == cls,
                        onClick = {
                            onUpdateFilters { it.copy(selectedClass = if (it.selectedClass == cls) "" else cls) }
                        },
                        label = { Text("कक्षा $cls") }
                    )
                }
                items(CategoryStandardizer.ALL_CATEGORIES) { cat ->
                    FilterChip(
                        selected = filters.selectedCategory == cat,
                        onClick = {
                            onUpdateFilters { it.copy(selectedCategory = if (it.selectedCategory == cat) "" else cat) }
                        },
                        label = { Text(cat) }
                    )
                }
            }

            // Result Count Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "परिणाम: ${students.size} छात्र",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (filters.query.isNotEmpty() || filters.selectedRegisterId != null ||
                    filters.selectedClass.isNotEmpty() || filters.selectedCategory.isNotEmpty() ||
                    filters.selectedGender.isNotEmpty()
                ) {
                    TextButton(onClick = onClearFilters) {
                        Text("फ़िल्टर साफ़ करें")
                    }
                }
            }

            if (students.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonSearch,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "कोई छात्र रिकॉर्ड नहीं मिला",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "नया छात्र पंजीकृत करने के लिए नीचे '+' बटन दबाएं या खोज फ़िल्टर बदलें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(students, key = { it.id }) { student ->
                        StudentListCard(
                            student = student,
                            canEdit = user.canEditStudent,
                            canDelete = user.canDeleteStudent,
                            onOpenScholarPage = { onOpenStudentDetail(student, false) },
                            onOpenTc = { onOpenStudentDetail(student, true) },
                            onEdit = { onEditStudent(student) },
                            onRequestDelete = { pendingDelete = student }
                        )
                    }
                }
            }
        }

        if (user.canAddStudent) {
            FloatingActionButton(
                onClick = onAddStudent,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("fab_add_student")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.action_add_student)
                )
            }
        }
    }

    pendingDelete?.let { student ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("छात्र रिकॉर्ड हटाएं?") },
            text = {
                Text("क्या आप वाकई ${student.studentName} (Scholar #${student.scholarNo}) का रिकॉर्ड स्थायी रूप से हटाना चाहते हैं?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteStudent(student)
                        pendingDelete = null
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun StudentListCard(
    student: StudentEntity,
    canEdit: Boolean,
    canDelete: Boolean,
    onOpenScholarPage: () -> Unit,
    onOpenTc: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val isFemale = IdFormatters.canonicalizeGender(student.gender) == "Female"
    val genderColor = if (isFemale) GirlsAccent else BoysAccent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenScholarPage)
            .testTag("student_card_${student.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(genderColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFemale) Icons.Default.Female else Icons.Default.Male,
                        contentDescription = null,
                        tint = genderColor
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = student.studentName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (student.isTcGenerated) {
                            Surface(
                                color = EmeraldAccent.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "TC ISSUED",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "पिता: ${student.fatherName.ifBlank { "—" }} • कक्षा ${student.className}-${student.section}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "#${student.scholarNo.ifBlank { "—" }}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            // Badges Row: Category, Samagra, DOB
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = CategoryStandardizer.formatCategoryHindi(student.caste).ifBlank { "सामान्य" },
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (student.samagraId.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Samagra: ${IdFormatters.formatSamagraId(student.samagraId)}",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (student.dob.isNotBlank()) {
                    Text(
                        text = "DOB: ${IdFormatters.formatDateDDMMYYYY(student.dob)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onOpenScholarPage) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("पंजी पृष्ठ")
                }
                TextButton(onClick = onOpenTc) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("टी.सी.")
                }
                if (canEdit) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (canDelete) {
                    IconButton(onClick = onRequestDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
