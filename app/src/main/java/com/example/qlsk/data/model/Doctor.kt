package com.example.qlsk.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Entity bảng doctors — lưu thông tin bác sĩ */
@Entity(tableName = "doctors")
data class Doctor(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val specialty: String,      // Chuyên khoa
    val gender: String,
    val dateOfBirth: String,    // "dd/MM/yyyy"
    val startDate: String,      // Ngày bắt đầu làm việc
    val phone: String,
    val email: String = "",
    val experience: Int = 0,    // Số năm kinh nghiệm
    val avatarPath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
