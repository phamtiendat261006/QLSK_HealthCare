package com.example.qlsk.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity bảng appointments — lưu lịch khám.
 * Xóa bệnh nhân → xóa cascade toàn bộ lịch khám liên quan.
 * Xóa bác sĩ → xóa cascade lịch khám liên quan.
 */
@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(entity = Patient::class, parentColumns = ["id"], childColumns = ["patientId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Doctor::class,  parentColumns = ["id"], childColumns = ["doctorId"],  onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("patientId"), Index("doctorId")]
)
data class Appointment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long,
    val doctorId: Long,
    val appointmentDate: String,    // "dd/MM/yyyy"
    val appointmentTime: String,    // "HH:mm"
    val room: String = "",
    val note: String = "",
    val status: AppointmentStatus = AppointmentStatus.WAITING,
    val createdAt: Long = System.currentTimeMillis()
)

/** Trạng thái lịch khám */
enum class AppointmentStatus(val label: String) {
    WAITING("Chờ khám"),
    IN_PROGRESS("Đang khám"),
    DONE("Đã khám")
}
