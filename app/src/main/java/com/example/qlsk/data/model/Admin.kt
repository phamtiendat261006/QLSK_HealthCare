package com.example.qlsk.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Entity bảng admins — lưu tài khoản quản trị viên */
@Entity(tableName = "admins")
data class Admin(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,       // Tên đăng nhập (unique)
    val password: String,       // Mật khẩu (plain text)
    val fullName: String,       // Họ tên đầy đủ
    val email: String = "",
    val avatarPath: String = "", // Đường dẫn ảnh local hoặc "drawable://tên"
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
