package com.example.qlsk.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity bảng medical_records — lưu hồ sơ bệnh án.
 * Xóa bệnh nhân → xóa cascade hồ sơ.
 * Xóa bác sĩ → set null doctorId (giữ lại hồ sơ).
 */
@Entity(
    tableName = "medical_records",
    foreignKeys = [
        ForeignKey(entity = Patient::class, parentColumns = ["id"], childColumns = ["patientId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Doctor::class,  parentColumns = ["id"], childColumns = ["doctorId"],  onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("patientId"), Index("doctorId")]
)
data class MedicalRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long,
    val doctorId: Long?,            // Nullable — bác sĩ có thể bị xóa
    val visitDate: String,          // "dd/MM/yyyy"
    val symptoms: String = "",      // Triệu chứng
    val diagnosis: String = "",     // Chẩn đoán
    val prescription: String = "",  // Đơn thuốc
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
