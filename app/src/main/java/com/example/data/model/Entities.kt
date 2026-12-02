package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val scholarNo: String = "",
    val studentName: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val admissionDate: String = "",
    val className: String = "9th",
    val section: String = "A",
    val dob: String = "",
    val gender: String = "Male",
    val mobile: String = "",
    val address: String = "",
    val tcIssueDate: String = "",
    val samagraId: String = "",
    val penNumber: String = "",
    val apaarId: String = "",
    val religion: String = "हिन्दू",
    val caste: String = "सामान्य",
    val subCaste: String = "",
    val lastClassStudy: String = "",
    val lastClassYear: String = "",
    val lastClassResult: String = "उत्तीर्ण (Passed)",
    val isTcGenerated: Boolean = false,
    val tcGeneratedAt: Long = 0L,
    val previousSchool: String = "",
    val aadharNo: String = "",
    val leavingReason: String = "उच्च अध्ययन हेतु",
    val conduct: String = "उत्तम (Excellent)",
    val remarks: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "student_registers")
data class StudentRegisterEntity(
    @PrimaryKey val id: String,
    val name: String,
    val registerNumber: Int,
    val scholarFrom: Int,
    val scholarTo: Int,
    val description: String = "",
    val status: String = "active",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "app_users")
data class AppUserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val fullName: String,
    val passwordHash: String,
    val role: String,
    val canAddStudent: Boolean = true,
    val canEditStudent: Boolean = true,
    val canDeleteStudent: Boolean = false,
    val canGenerateTc: Boolean = true,
    val canManageUsers: Boolean = false,
    val canBackupRestore: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val userName: String = "",
    val module: String = "Student Registry",
    val action: String = "Create",
    val studentName: String = "",
    val scholarNo: String = "",
    val details: String = ""
)

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
    val students: List<StudentEntity> = emptyList(),
    val registers: List<StudentRegisterEntity> = emptyList()
)
