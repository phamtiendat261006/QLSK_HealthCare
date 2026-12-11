package com.example.qlsk.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.qlsk.data.model.Doctor

/** DAO truy cập bảng doctors */
@Dao
interface DoctorDao {

    /** Lấy tất cả bác sĩ dưới dạng LiveData (dùng trong UI) */
    @Query("SELECT * FROM doctors ORDER BY createdAt DESC")
    fun getAllDoctors(): LiveData<List<Doctor>>

    /** Lấy tất cả bác sĩ dưới dạng List thường (dùng trong coroutine seed) */
    @Query("SELECT * FROM doctors ORDER BY createdAt DESC")
    suspend fun getAllDoctorsDirect(): List<Doctor>

    @Query("SELECT * FROM doctors WHERE id = :id")
    suspend fun getById(id: Long): Doctor?

    /** Lấy danh sách chuyên khoa không trùng — dùng cho bộ lọc */
    @Query("SELECT DISTINCT specialty FROM doctors ORDER BY specialty ASC")
    suspend fun getAllSpecialties(): List<String>

    @Query("SELECT COUNT(*) FROM doctors")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doctor: Doctor): Long

    @Update
    suspend fun update(doctor: Doctor)

    @Delete
    suspend fun delete(doctor: Doctor)
}
