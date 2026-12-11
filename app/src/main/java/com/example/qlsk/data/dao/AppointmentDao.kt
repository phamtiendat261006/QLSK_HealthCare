package com.example.qlsk.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.qlsk.data.model.Appointment
import com.example.qlsk.data.model.AppointmentStatus
import com.example.qlsk.data.model.AppointmentWithDetails

/** DAO truy cập bảng appointments */
@Dao
interface AppointmentDao {

    /** Lấy tất cả lịch khám kèm thông tin bệnh nhân + bác sĩ, mới nhất trước */
    @Transaction
    @Query("SELECT * FROM appointments ORDER BY appointmentDate DESC, appointmentTime DESC")
    fun getAllWithDetails(): LiveData<List<AppointmentWithDetails>>

    /** Lấy lịch khám của 1 bệnh nhân cụ thể */
    @Transaction
    @Query("SELECT * FROM appointments WHERE patientId = :patientId ORDER BY appointmentDate DESC")
    fun getByPatientWithDetails(patientId: Long): LiveData<List<AppointmentWithDetails>>

    /** Lấy lịch khám của 1 bác sĩ cụ thể */
    @Transaction
    @Query("SELECT * FROM appointments WHERE doctorId = :doctorId ORDER BY appointmentDate DESC, appointmentTime DESC")
    fun getByDoctorWithDetails(doctorId: Long): LiveData<List<AppointmentWithDetails>>

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getById(id: Long): Appointment?

    /**
     * Kiểm tra xung đột lịch: đếm số lịch có cùng bác sĩ + ngày + giờ + phòng,
     * loại trừ record đang sửa (excludeId).
     */
    @Query("""
        SELECT COUNT(*) FROM appointments
        WHERE doctorId = :doctorId
          AND appointmentDate = :date
          AND appointmentTime = :time
          AND room = :room
          AND id != :excludeId
    """)
    suspend fun countConflicts(doctorId: Long, date: String, time: String, room: String, excludeId: Long): Int

    /** Đếm lịch khám hôm nay — hiển thị trên stat card */
    @Query("SELECT COUNT(*) FROM appointments WHERE appointmentDate = :today")
    suspend fun countToday(today: String): Int

    @Query("SELECT COUNT(*) FROM appointments")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: Appointment): Long

    @Update
    suspend fun update(appointment: Appointment)

    @Delete
    suspend fun delete(appointment: Appointment)

    /** Cập nhật chỉ trường status — không cần load toàn bộ object */
    @Query("UPDATE appointments SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: AppointmentStatus)
}
