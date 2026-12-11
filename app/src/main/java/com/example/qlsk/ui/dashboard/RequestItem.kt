package com.example.qlsk.ui.dashboard

/** Data class lưu 1 yêu cầu hỗ trợ từ người dùng (chỉ lưu trong bộ nhớ, mất khi restart app) */
data class RequestItem(
    val name: String,       // Họ tên người gửi
    val contact: String,    // Email hoặc SĐT liên hệ
    val content: String     // Nội dung yêu cầu
)
