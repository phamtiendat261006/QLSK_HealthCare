package com.example.qlsk.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.qlsk.data.model.Admin

/** DAO truy cập bảng admins */
@Dao
interface AdminDao {

    /** Lấy tất cả admin đang active, sắp xếp theo tên */
    @Query("SELECT * FROM admins WHERE isActive = 1 ORDER BY fullName ASC")
    fun getAllAdmins(): LiveData<List<Admin>>

    @Query("SELECT * FROM admins WHERE id = :id")
    suspend fun getById(id: Long): Admin?

    @Query("SELECT * FROM admins WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): Admin?

    /** Xác thực đăng nhập — trả null nếu sai */
    @Query("SELECT * FROM admins WHERE username = :username AND password = :password AND isActive = 1 LIMIT 1")
    suspend fun login(username: String, password: String): Admin?

    /** ABORT nếu username trùng */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(admin: Admin): Long

    @Update
    suspend fun update(admin: Admin)

    @Delete
    suspend fun delete(admin: Admin)

    /** Đếm admin đang active — dùng để chặn xóa admin cuối cùng */
    @Query("SELECT COUNT(*) FROM admins WHERE isActive = 1")
    suspend fun countActive(): Int
}
