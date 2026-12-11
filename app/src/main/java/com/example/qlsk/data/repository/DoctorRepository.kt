package com.example.qlsk.data.repository

import com.example.qlsk.data.dao.DoctorDao
import com.example.qlsk.data.model.Doctor

/** Repository trung gian giữa DoctorDao và UI layer */
class DoctorRepository(private val dao: DoctorDao) {

    val allDoctors = dao.getAllDoctors()

    suspend fun getAllSpecialties() = dao.getAllSpecialties()
    suspend fun getById(id: Long) = dao.getById(id)
    suspend fun count() = dao.count()
    suspend fun insert(doctor: Doctor) = dao.insert(doctor)
    suspend fun update(doctor: Doctor) = dao.update(doctor)
    suspend fun delete(doctor: Doctor) = dao.delete(doctor)
}
