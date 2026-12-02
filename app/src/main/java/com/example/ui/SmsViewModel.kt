package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AppUserEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.StudentEntity
import com.example.data.model.StudentRegisterEntity
import com.example.data.repository.SmsRepository
import com.example.domain.CategoryStandardizer
import com.example.domain.IdFormatters
import com.example.domain.IncomeTaxEngine
import com.example.domain.IncomeTaxInput
import com.example.domain.IncomeTaxResult
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DirectoryFilterState(
    val query: String = "",
    val selectedRegisterId: String? = null,
    val selectedClass: String = "",
    val selectedGender: String = "",
    val selectedCategory: String = "",
    val sortAscending: Boolean = true
)

data class DashboardStats(
    val totalStudents: Int = 0,
    val boysCount: Int = 0,
    val girlsCount: Int = 0,
    val tcIssuedCount: Int = 0,
    val categoryCounts: Map<String, Int> = emptyMap(),
    val classCounts: Map<String, Int> = emptyMap(),
    val registerCounts: Map<String, Int> = emptyMap()
)

class SmsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SmsRepository(AppDatabase.getInstance(application))

    private val _currentUser = MutableStateFlow<AppUserEntity?>(null)
    val currentUser: StateFlow<AppUserEntity?> = _currentUser.asStateFlow()

    private val _themePreference = MutableStateFlow(ThemePreference.SYSTEM)
    val themePreference: StateFlow<ThemePreference> = _themePreference.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _filters = MutableStateFlow(DirectoryFilterState())
    val filters: StateFlow<DirectoryFilterState> = _filters.asStateFlow()

    private val _taxInput = MutableStateFlow(IncomeTaxInput())
    val taxInput: StateFlow<IncomeTaxInput> = _taxInput.asStateFlow()

    val taxResult: StateFlow<IncomeTaxResult> = _taxInput
        .combine(MutableStateFlow(Unit)) { input, _ -> IncomeTaxEngine.calculate(input) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = IncomeTaxEngine.calculate(IncomeTaxInput())
        )

    val allStudents: StateFlow<List<StudentEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRegisters: StateFlow<List<StudentRegisterEntity>> = repository.allRegisters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppDatabase.DEFAULT_REGISTERS)

    val allUsers: StateFlow<List<AppUserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppDatabase.DEFAULT_USERS)

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.recentAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardStats: StateFlow<DashboardStats> = combine(allStudents, allRegisters) { students, registers ->
        val boys = students.count { IdFormatters.canonicalizeGender(it.gender) == "Male" }
        val girls = students.count { IdFormatters.canonicalizeGender(it.gender) == "Female" }
        val tcIssued = students.count { it.isTcGenerated }

        val catCounts = CategoryStandardizer.ALL_CATEGORIES.associateWith { cat ->
            students.count { CategoryStandardizer.formatCategoryHindi(it.caste) == cat }
        }
        val classCounts = CategoryStandardizer.CLASS_OPTIONS.associateWith { cls ->
            students.count { it.className.equals(cls, ignoreCase = true) }
        }
        val regCounts = registers.associate { reg ->
            reg.id to students.count { s ->
                val num = IdFormatters.extractNumericScholarNo(s.scholarNo)
                num in reg.scholarFrom..reg.scholarTo
            }
        }
        DashboardStats(
            totalStudents = students.size,
            boysCount = boys,
            girlsCount = girls,
            tcIssuedCount = tcIssued,
            categoryCounts = catCounts,
            classCounts = classCounts,
            registerCounts = regCounts
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    val filteredStudents: StateFlow<List<StudentEntity>> = combine(
        allStudents,
        allRegisters,
        _filters
    ) { students, registers, f ->
        val selectedReg = registers.firstOrNull { it.id == f.selectedRegisterId }
        val query = f.query.trim().lowercase()

        val matching = students.filter { s ->
            val regMatch = if (selectedReg != null) {
                val num = IdFormatters.extractNumericScholarNo(s.scholarNo)
                num in selectedReg.scholarFrom..selectedReg.scholarTo
            } else true

            val classMatch = f.selectedClass.isEmpty() || s.className.equals(f.selectedClass, ignoreCase = true)
            val genderMatch = f.selectedGender.isEmpty() || IdFormatters.canonicalizeGender(s.gender) == f.selectedGender
            val catMatch = f.selectedCategory.isEmpty() || CategoryStandardizer.formatCategoryHindi(s.caste) == f.selectedCategory

            val queryMatch = if (query.isEmpty()) true else {
                s.studentName.lowercase().contains(query) ||
                    s.fatherName.lowercase().contains(query) ||
                    s.motherName.lowercase().contains(query) ||
                    s.scholarNo.lowercase().contains(query) ||
                    s.samagraId.lowercase().contains(query) ||
                    s.apaarId.lowercase().contains(query) ||
                    s.penNumber.lowercase().contains(query) ||
                    s.mobile.lowercase().contains(query)
            }
            regMatch && classMatch && genderMatch && catMatch && queryMatch
        }

        if (f.sortAscending) {
            matching.sortedBy { IdFormatters.extractNumericScholarNo(it.scholarNo) }
        } else {
            matching.sortedByDescending { IdFormatters.extractNumericScholarNo(it.scholarNo) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeededDefaults()
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginError.value = null
            val user = repository.authenticate(username, password)
            if (user != null) {
                _currentUser.value = user
            } else {
                _loginError.value = "अमान्य यूज़र आईडी या पासवर्ड (Invalid credentials)"
            }
        }
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun logout() {
        _currentUser.value = null
    }

    fun setThemePreference(pref: ThemePreference) {
        _themePreference.value = pref
    }

    fun updateFilters(transform: (DirectoryFilterState) -> DirectoryFilterState) {
        _filters.value = transform(_filters.value)
    }

    fun selectRegisterAndFilter(registerId: String?) {
        _filters.value = _filters.value.copy(selectedRegisterId = registerId)
    }

    fun clearFilters() {
        _filters.value = DirectoryFilterState()
    }

    fun updateTaxInput(transform: (IncomeTaxInput) -> IncomeTaxInput) {
        _taxInput.value = transform(_taxInput.value)
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun saveStudent(student: StudentEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val actor = _currentUser.value?.fullName ?: "System"
            val id = repository.saveStudent(student, actor)
            _statusMessage.value = "छात्र रिकॉर्ड सुरक्षित किया गया (${student.studentName})"
            onSaved(id)
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            val actor = _currentUser.value?.fullName ?: "System"
            repository.deleteStudent(student, actor)
            _statusMessage.value = "रिकॉर्ड हटाया गया (${student.studentName})"
        }
    }

    fun issueTransferCertificate(
        student: StudentEntity,
        tcIssueDate: String,
        leavingReason: String,
        conduct: String
    ) {
        viewModelScope.launch {
            val actor = _currentUser.value?.fullName ?: "System"
            repository.markTcIssued(student, tcIssueDate, leavingReason, conduct, actor)
            _statusMessage.value = "टी.सी. (Transfer Certificate) जारी किया गया"
        }
    }

    fun upsertRegister(register: StudentRegisterEntity) {
        viewModelScope.launch {
            val actor = _currentUser.value?.fullName ?: "System"
            repository.upsertRegister(register, actor)
            _statusMessage.value = "${register.name} अपडेट किया गया"
        }
    }

    fun clearAuditLogs() {
        viewModelScope.launch {
            repository.clearAuditLogs()
            _statusMessage.value = "ऑडिट लॉग साफ़ किए गए"
        }
    }

    suspend fun buildBackupJson(): String {
        val actor = _currentUser.value?.fullName ?: "System"
        return repository.exportBackupJson(actor)
    }

    suspend fun buildCsvExport(): String {
        val actor = _currentUser.value?.fullName ?: "System"
        return repository.exportStudentsCsv(actor)
    }

    fun restoreBackupFromJson(rawJson: String) {
        viewModelScope.launch {
            try {
                val actor = _currentUser.value?.fullName ?: "System"
                val count = repository.restoreBackupJson(rawJson, actor)
                _statusMessage.value = "$count छात्र रिकॉर्ड बैकअप से पुनर्स्थापित किए गए"
            } catch (e: Exception) {
                _statusMessage.value = "बैकअप फ़ाइल अमान्य है: ${e.localizedMessage ?: "Parse error"}"
            }
        }
    }
}
