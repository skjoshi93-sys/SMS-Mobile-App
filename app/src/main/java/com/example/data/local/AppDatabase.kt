package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AppUserEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.StudentEntity
import com.example.data.model.StudentRegisterEntity

@Database(
    entities = [
        StudentEntity::class,
        StudentRegisterEntity::class,
        AppUserEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun registerDao(): RegisterDao
    abstract fun userDao(): UserDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val DEFAULT_REGISTERS: List<StudentRegisterEntity> = listOf(
            StudentRegisterEntity("reg-1", "Register 1", 1, 1, 266, "Scholar Nos. 001 - 266", "active", 1700000000000L),
            StudentRegisterEntity("reg-2", "Register 2", 2, 267, 550, "Scholar Nos. 267 - 550", "active", 1700000000001L),
            StudentRegisterEntity("reg-3", "Register 3", 3, 551, 1210, "Scholar Nos. 551 - 1210", "active", 1700000000002L),
            StudentRegisterEntity("reg-4", "Register 4", 4, 1211, 1871, "Scholar Nos. 1211 - 1871", "active", 1700000000003L),
            StudentRegisterEntity("reg-5", "Register 5", 5, 1872, 2528, "Scholar Nos. 1872 - 2528", "active", 1700000000004L),
            StudentRegisterEntity("reg-6", "Register 6", 6, 2529, 99999, "Scholar Nos. 2529 - Current Running", "active", 1700000000005L)
        )

        val DEFAULT_USERS: List<AppUserEntity> = listOf(
            AppUserEntity(
                id = "admin",
                username = "admin",
                fullName = "Developer (Admin)",
                passwordHash = "Mahera@786",
                role = "Admin",
                canAddStudent = true,
                canEditStudent = true,
                canDeleteStudent = true,
                canGenerateTc = true,
                canManageUsers = true,
                canBackupRestore = true,
                createdAt = 1700000000000L
            ),
            AppUserEntity(
                id = "operator",
                username = "CF8952",
                fullName = "स्कॉलर प्रभार (Operator)",
                passwordHash = "Mahera@786",
                role = "Operator",
                canAddStudent = true,
                canEditStudent = true,
                canDeleteStudent = false,
                canGenerateTc = true,
                canManageUsers = false,
                canBackupRestore = false,
                createdAt = 1700000000001L
            )
        )

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "model_school_sms.db"
                ).fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
