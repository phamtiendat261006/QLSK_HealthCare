package com.example.qlsk.data.database

import androidx.room.TypeConverter
import com.example.qlsk.data.model.AppointmentStatus

/** TypeConverter cho Room — chuyển đổi AppointmentStatus ↔ String khi đọc/ghi DB */
class Converters {

    @TypeConverter
    fun fromAppointmentStatus(status: AppointmentStatus): String = status.name

    @TypeConverter
    fun toAppointmentStatus(value: String): AppointmentStatus = AppointmentStatus.valueOf(value)
}
