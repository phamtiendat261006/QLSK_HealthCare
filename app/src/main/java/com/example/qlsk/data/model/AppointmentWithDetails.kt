package com.example.qlsk.data.model

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Kết quả JOIN: Appointment + Patient + Doctor.
 * Room tự động resolve quan hệ qua @Relation, dùng trong DAO với @Transaction.
 */
data class AppointmentWithDetails(
    @Embedded val appointment: Appointment,
    @Relation(parentColumn = "patientId", entityColumn = "id")
    val patient: Patient,
    @Relation(parentColumn = "doctorId", entityColumn = "id")
    val doctor: Doctor
)
