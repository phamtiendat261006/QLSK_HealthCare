package com.example.qlsk.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.qlsk.data.dao.*
import com.example.qlsk.data.model.*

/**
 * Singleton Room Database chứa 5 entity.
 * Dùng Double-checked locking để đảm bảo chỉ tạo 1 instance duy nhất.
 */
@Database(
    entities = [Admin::class, Patient::class, Doctor::class, Appointment::class, MedicalRecord::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun adminDao(): AdminDao
    abstract fun patientDao(): PatientDao
    abstract fun doctorDao(): DoctorDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun medicalRecordDao(): MedicalRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "qlsk_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
