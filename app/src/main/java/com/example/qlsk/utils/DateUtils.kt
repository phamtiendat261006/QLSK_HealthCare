package com.example.qlsk.utils

import java.text.SimpleDateFormat
import java.util.*

/** Tiện ích xử lý ngày tháng định dạng dd/MM/yyyy */
object DateUtils {
    private const val FORMAT = "dd/MM/yyyy"

    // Tạo mới mỗi lần dùng để tránh thread-safety issue
    private val sdf get() = SimpleDateFormat(FORMAT, Locale.getDefault())

    /** Trả về ngày hôm nay dạng "dd/MM/yyyy" */
    fun today(): String = sdf.format(Date())

    /** Parse chuỗi ngày, trả null nếu sai định dạng */
    private fun parse(dateStr: String): Date? = try {
        sdf.parse(dateStr)
    } catch (e: Exception) {
        null
    }

    /** Kiểm tra chuỗi có đúng định dạng ngày không */
    fun isValidDate(dateStr: String): Boolean = parse(dateStr) != null
}
