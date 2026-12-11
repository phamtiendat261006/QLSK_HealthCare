package com.example.qlsk.data.repository

import com.example.qlsk.data.dao.PatientDao
import com.example.qlsk.data.model.Patient

/** Repository trung gian giữa PatientDao và UI layer */
class PatientRepository(private val dao: PatientDao) {

    val allPatients = dao.getAllPatients()

    suspend fun getById(id: Long) = dao.getById(id)
    suspend fun count() = dao.count()
    suspend fun insert(patient: Patient) = dao.insert(patient)
    suspend fun update(patient: Patient) = dao.update(patient)
    suspend fun delete(patient: Patient) = dao.delete(patient)
}
