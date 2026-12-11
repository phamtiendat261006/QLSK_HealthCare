package com.example.qlsk.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.qlsk.data.model.Patient

/** DAO truy cập bảng patients */
@Dao
interface PatientDao {

    /** Lấy tất cả bệnh nhân, mới nhất trước */
    @Query("SELECT * FROM patients ORDER BY createdAt DESC")
    fun getAllPatients(): LiveData<List<Patient>>

    @Query("SELECT * FROM patients ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<Patient>

    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun getById(id: Long): Patient?

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(patient: Patient): Long

    @Update
    suspend fun update(patient: Patient)

    @Delete
    suspend fun delete(patient: Patient)
}
