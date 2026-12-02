package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AppUserEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.BackupPayload
import com.example.data.model.StudentEntity
import com.example.data.model.StudentRegisterEntity
import com.example.domain.CategoryStandardizer
import com.example.domain.IdFormatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SmsRepository(private val database: AppDatabase) {
    private val studentDao = database.studentDao()
    private val registerDao = database.registerDao()
    private val userDao = database.userDao()
    private val auditLogDao = database.auditLogDao()

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val allStudents: Flow<List<StudentEntity>> = studentDao.getAllStudents()
    val allRegisters: Flow<List<StudentRegisterEntity>> = registerDao.getAllRegisters()
    val allUsers: Flow<List<AppUserEntity>> = userDao.getAllUsers()
    val recentAuditLogs: Flow<List<AuditLogEntity>> = auditLogDao.getRecentLogs()

    suspend fun ensureSeededDefaults() {
        if (registerDao.getCount() == 0) {
            registerDao.insertAll(AppDatabase.DEFAULT_REGISTERS)
        }
        if (userDao.getCount() == 0) {
            userDao.insertAll(AppDatabase.DEFAULT_USERS)
        }
    }

    suspend fun authenticate(username: String, password: String): AppUserEntity? {
        ensureSeededDefaults()
        val user = userDao.findByUsername(username.trim()) ?: return null
        return if (user.passwordHash == password) user else null
    }

    suspend fun saveStudent(student: StudentEntity, actorName: String): Long {
        val now = System.currentTimeMillis()
        val normalized = student.copy(
            studentName = student.studentName.trim(),
            fatherName = student.fatherName.trim(),
            motherName = student.motherName.trim(),
            scholarNo = student.scholarNo.trim(),
            gender = IdFormatters.canonicalizeGender(student.gender),
            caste = CategoryStandardizer.formatCategoryHindi(student.caste).ifBlank { CategoryStandardizer.HINDI_GENERAL },
            samagraId = IdFormatters.cleanIdValue(student.samagraId),
            penNumber = IdFormatters.cleanIdValue(student.penNumber),
            apaarId = IdFormatters.cleanIdValue(student.apaarId),
            updatedAt = now,
            createdAt = if (student.id == 0L) now else student.createdAt
        )
        val isNew = normalized.id == 0L
        val savedId = studentDao.insertStudent(normalized)
        auditLogDao.insertLog(
            AuditLogEntity(
                timestamp = now,
                userName = actorName,
                module = "Student Registry",
                action = if (isNew) "Create" else "Edit",
                studentName = normalized.studentName,
                scholarNo = normalized.scholarNo,
                details = if (isNew) "Registered in ${normalized.className}-${normalized.section}" else "Updated student record"
            )
        )
        return savedId
    }

    suspend fun deleteStudent(student: StudentEntity, actorName: String) {
        studentDao.deleteById(student.id)
        auditLogDao.insertLog(
            AuditLogEntity(
                userName = actorName,
                module = "Student Registry",
                action = "Delete",
                studentName = student.studentName,
                scholarNo = student.scholarNo,
                details = "Removed student record (Scholar #${student.scholarNo})"
            )
        )
    }

    suspend fun markTcIssued(
        student: StudentEntity,
        tcIssueDate: String,
        leavingReason: String,
        conduct: String,
        actorName: String
    ) {
        val now = System.currentTimeMillis()
        val updated = student.copy(
            isTcGenerated = true,
            tcIssueDate = tcIssueDate,
            tcGeneratedAt = now,
            leavingReason = leavingReason,
            conduct = conduct,
            updatedAt = now
        )
        studentDao.updateStudent(updated)
        auditLogDao.insertLog(
            AuditLogEntity(
                timestamp = now,
                userName = actorName,
                module = "Transfer Certificate",
                action = "TC",
                studentName = updated.studentName,
                scholarNo = updated.scholarNo,
                details = "Issued TC dated $tcIssueDate ($leavingReason)"
            )
        )
    }

    suspend fun upsertRegister(register: StudentRegisterEntity, actorName: String) {
        registerDao.upsertRegister(register)
        auditLogDao.insertLog(
            AuditLogEntity(
                userName = actorName,
                module = "Scholar Registers",
                action = "Register",
                details = "Saved ${register.name} (${register.scholarFrom} - ${register.scholarTo})"
            )
        )
    }

    suspend fun clearAuditLogs() {
        auditLogDao.clearAll()
    }

    suspend fun exportBackupJson(actorName: String): String {
        val students = allStudents.first()
        val registers = allRegisters.first()
        val payload = BackupPayload(
            version = 1,
            timestamp = System.currentTimeMillis(),
            students = students,
            registers = registers
        )
        auditLogDao.insertLog(
            AuditLogEntity(
                userName = actorName,
                module = "Backup & Restore",
                action = "Backup",
                details = "Exported JSON backup (${students.size} students, ${registers.size} registers)"
            )
        )
        return json.encodeToString(payload)
    }

    suspend fun restoreBackupJson(rawJson: String, actorName: String): Int {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        if (payload.registers.isNotEmpty()) {
            registerDao.insertAll(payload.registers)
        }
        val normalizedStudents = payload.students.map { s ->
            s.copy(
                id = 0L,
                gender = IdFormatters.canonicalizeGender(s.gender),
                caste = CategoryStandardizer.formatCategoryHindi(s.caste).ifBlank { CategoryStandardizer.HINDI_GENERAL },
                samagraId = IdFormatters.cleanIdValue(s.samagraId),
                penNumber = IdFormatters.cleanIdValue(s.penNumber),
                apaarId = IdFormatters.cleanIdValue(s.apaarId)
            )
        }
        studentDao.insertAll(normalizedStudents)
        auditLogDao.insertLog(
            AuditLogEntity(
                userName = actorName,
                module = "Backup & Restore",
                action = "Restore",
                details = "Restored ${normalizedStudents.size} students from backup"
            )
        )
        return normalizedStudents.size
    }

    suspend fun exportStudentsCsv(actorName: String): String {
        val students = allStudents.first().sortedBy { IdFormatters.extractNumericScholarNo(it.scholarNo) }
        val header = listOf(
            "Scholar No", "Student Name", "Father Name", "Mother Name",
            "Class", "Section", "Gender", "DOB", "Admission Date",
            "Category", "Sub-Caste", "Religion", "Samagra ID",
            "PEN Number", "APAAR ID", "Mobile", "Address", "TC Issued", "TC Date"
        ).joinToString(",")

        val rows = students.map { s ->
            listOf(
                s.scholarNo, s.studentName, s.fatherName, s.motherName,
                s.className, s.section, s.gender, IdFormatters.formatDateDDMMYYYY(s.dob),
                IdFormatters.formatDateDDMMYYYY(s.admissionDate), s.caste, s.subCaste,
                s.religion, s.samagraId, s.penNumber, s.apaarId, s.mobile, s.address,
                if (s.isTcGenerated) "Yes" else "No", IdFormatters.formatDateDDMMYYYY(s.tcIssueDate)
            ).joinToString(",") { value ->
                val escaped = value.replace("\"", "\"\"")
                "\"$escaped\""
            }
        }
        auditLogDao.insertLog(
            AuditLogEntity(
                userName = actorName,
                module = "Excel / CSV Hub",
                action = "Backup",
                details = "Exported ${students.size} students to CSV"
            )
        )
        return (listOf(header) + rows).joinToString("\n")
    }
}
