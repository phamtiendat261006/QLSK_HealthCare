package com.example.qlsk.data.model

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Kết quả JOIN: MedicalRecord + Patient + Doctor.
 * doctor có thể null nếu bác sĩ đã bị xóa (SET_NULL).
 */
data class MedicalRecordWithDetails(
    @Embedded val record: MedicalRecord,
    @Relation(parentColumn = "patientId", entityColumn = "id")
    val patient: Patient,
    @Relation(parentColumn = "doctorId", entityColumn = "id")
    val doctor: Doctor?
)
