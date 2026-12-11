package com.example.qlsk.data.repository

import com.example.qlsk.data.dao.AppointmentDao
import com.example.qlsk.data.model.Appointment
import com.example.qlsk.data.model.AppointmentStatus

/** Repository trung gian giữa AppointmentDao và UI layer */
class AppointmentRepository(private val dao: AppointmentDao) {

    val allWithDetails = dao.getAllWithDetails()

    fun getByPatient(patientId: Long) = dao.getByPatientWithDetails(patientId)
    fun getByDoctor(doctorId: Long)  = dao.getByDoctorWithDetails(doctorId)
    suspend fun getById(id: Long) = dao.getById(id)

    /** excludeId = -1L khi thêm mới (không cần loại trừ record nào) */
    suspend fun countConflicts(doctorId: Long, date: String, time: String, room: String, excludeId: Long = -1L) =
        dao.countConflicts(doctorId, date, time, room, excludeId)

    suspend fun countToday(today: String) = dao.countToday(today)
    suspend fun insert(appointment: Appointment) = dao.insert(appointment)
    suspend fun update(appointment: Appointment) = dao.update(appointment)
    suspend fun delete(appointment: Appointment) = dao.delete(appointment)
    suspend fun updateStatus(id: Long, status: AppointmentStatus) = dao.updateStatus(id, status)
}
