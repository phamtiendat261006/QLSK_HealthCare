package com.example.qlsk.data.repository

import com.example.qlsk.data.dao.MedicalRecordDao
import com.example.qlsk.data.model.MedicalRecord

/** Repository trung gian giữa MedicalRecordDao và UI layer */
class MedicalRecordRepository(private val dao: MedicalRecordDao) {

    val allWithDetails = dao.getAllWithDetails()

    fun getByPatient(patientId: Long) = dao.getByPatientWithDetails(patientId)
    suspend fun getById(id: Long) = dao.getById(id)
    suspend fun getByIdWithDetails(id: Long) = dao.getByIdWithDetails(id)
    suspend fun insert(record: MedicalRecord) = dao.insert(record)
    suspend fun update(record: MedicalRecord) = dao.update(record)
    suspend fun delete(record: MedicalRecord) = dao.delete(record)
}
