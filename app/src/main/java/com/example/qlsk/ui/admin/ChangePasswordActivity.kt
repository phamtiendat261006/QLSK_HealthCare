package com.example.qlsk.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.data.repository.AdminRepository
import com.example.qlsk.databinding.ActivityChangePasswordBinding
import com.example.qlsk.ui.login.LoginActivity
import kotlinx.coroutines.launch

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChangePasswordBinding
    private lateinit var repository: AdminRepository
    private var targetAdminId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        repository = AdminRepository((application as QLSKApplication).database.adminDao())

        targetAdminId = intent.getLongExtra("ADMIN_ID", -1L)
        if (targetAdminId == -1L) targetAdminId = LoginActivity.getLoggedAdminId(this)

        binding.btnSave.setOnClickListener   { changePassword() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun changePassword() {
        val currentPass = binding.etCurrentPassword.text.toString().trim()
        val newPass     = binding.etNewPassword.text.toString().trim()
        val confirmPass = binding.etConfirmPassword.text.toString().trim()
        var hasError = false

        if (currentPass.isEmpty()) { binding.tilCurrentPassword.error = "Nhập mật khẩu hiện tại"; hasError = true }
        else binding.tilCurrentPassword.error = null

        if (newPass.isEmpty()) { binding.tilNewPassword.error = "Nhập mật khẩu mới"; hasError = true }
        else if (newPass.length < 6) { binding.tilNewPassword.error = "Mật khẩu tối thiểu 6 ký tự"; hasError = true }
        else binding.tilNewPassword.error = null

        if (confirmPass.isEmpty()) { binding.tilConfirmPassword.error = "Xác nhận mật khẩu"; hasError = true }
        else if (newPass != confirmPass) { binding.tilConfirmPassword.error = "Mật khẩu xác nhận không khớp"; hasError = true }
        else binding.tilConfirmPassword.error = null

        if (hasError) return

        lifecycleScope.launch {
            val admin = repository.getById(targetAdminId)
            if (admin == null) {
                runOnUiThread { Toast.makeText(this@ChangePasswordActivity, "Không tìm thấy tài khoản", Toast.LENGTH_SHORT).show() }
                return@launch
            }
            if (admin.password != currentPass) {
                runOnUiThread { binding.tilCurrentPassword.error = "Mật khẩu hiện tại không đúng" }
                return@launch
            }
            repository.update(admin.copy(password = newPass))
            runOnUiThread {
                Toast.makeText(this@ChangePasswordActivity, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
