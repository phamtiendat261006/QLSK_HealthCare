package com.example.qlsk.data.repository

import com.example.qlsk.data.dao.AdminDao
import com.example.qlsk.data.model.Admin

/** Repository trung gian giữa AdminDao và UI layer */
class AdminRepository(private val dao: AdminDao) {

    val allAdmins = dao.getAllAdmins()

    suspend fun login(username: String, password: String): Admin? = dao.login(username, password)
    suspend fun getById(id: Long) = dao.getById(id)
    suspend fun getByUsername(username: String) = dao.getByUsername(username)
    suspend fun insert(admin: Admin) = dao.insert(admin)
    suspend fun update(admin: Admin) = dao.update(admin)
    suspend fun delete(admin: Admin) = dao.delete(admin)
    suspend fun countActive() = dao.countActive()
}
