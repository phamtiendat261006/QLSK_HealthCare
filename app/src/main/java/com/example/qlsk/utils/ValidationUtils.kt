package com.example.qlsk.utils

import java.util.regex.Pattern

/** Tiện ích validate email và số điện thoại */
object ValidationUtils {

    // Regex email chuẩn
    private val EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
    )

    // SĐT bắt đầu bằng 0, ít nhất 7 chữ số tiếp theo
    private val PHONE_PATTERN = Pattern.compile("^0\\d{6,}$")

    fun isValidEmail(email: String): Boolean =
        EMAIL_PATTERN.matcher(email.trim()).matches()

    /** Làm sạch khoảng trắng, dấu gạch trước khi validate */
    fun isValidPhone(phone: String): Boolean {
        val cleaned = phone.trim().replace(" ", "").replace("-", "").replace(".", "")
        return PHONE_PATTERN.matcher(cleaned).matches()
    }
}
