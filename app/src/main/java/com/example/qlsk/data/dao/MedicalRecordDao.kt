package com.example.qlsk.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.qlsk.data.model.MedicalRecord
import com.example.qlsk.data.model.MedicalRecordWithDetails

/** DAO truy cập bảng medical_records */
@Dao
interface MedicalRecordDao {

    /** Lấy tất cả hồ sơ kèm thông tin bệnh nhân + bác sĩ */
    @Transaction
    @Query("SELECT * FROM medical_records ORDER BY createdAt DESC")
    fun getAllWithDetails(): LiveData<List<MedicalRecordWithDetails>>

    /** Lấy hồ sơ của 1 bệnh nhân, sắp xếp theo ngày khám mới nhất */
    @Transaction
    @Query("SELECT * FROM medical_records WHERE patientId = :patientId ORDER BY visitDate DESC")
    fun getByPatientWithDetails(patientId: Long): LiveData<List<MedicalRecordWithDetails>>

    @Query("SELECT * FROM medical_records WHERE id = :id")
    suspend fun getById(id: Long): MedicalRecord?

    @Transaction
    @Query("SELECT * FROM medical_records WHERE id = :id")
    suspend fun getByIdWithDetails(id: Long): MedicalRecordWithDetails?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: MedicalRecord): Long

    @Update
    suspend fun update(record: MedicalRecord)

    @Delete
    suspend fun delete(record: MedicalRecord)
}
