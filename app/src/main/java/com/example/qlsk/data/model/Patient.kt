package com.example.qlsk.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Entity bảng patients — lưu thông tin bệnh nhân */
@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val dateOfBirth: String,    // Định dạng "dd/MM/yyyy"
    val gender: String,         // "Nam" / "Nữ" / "Khác"
    val phone: String,
    val address: String = "",
    val email: String = "",
    val avatarPath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
