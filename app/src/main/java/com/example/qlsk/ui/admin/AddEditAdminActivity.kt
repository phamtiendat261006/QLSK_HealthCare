package com.example.qlsk.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.qlsk.QLSKApplication
import com.example.qlsk.R
import com.example.qlsk.data.model.Admin
import com.example.qlsk.data.repository.AdminRepository
import com.example.qlsk.databinding.ActivityAddEditAdminBinding
import com.example.qlsk.utils.ImageUtils
import kotlinx.coroutines.launch

class AddEditAdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditAdminBinding
    private lateinit var repository: AdminRepository
    private var editAdmin: Admin? = null
    private var selectedImagePath: String? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val path = ImageUtils.copyToInternalStorage(this, it, "avatars")
            selectedImagePath = path ?: it.toString()
            Glide.with(this).load(path ?: it).circleCrop()
                .placeholder(R.drawable.ic_person_placeholder).into(binding.ivAvatar)
            clearPresetBorder()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = AdminRepository((application as QLSKApplication).database.adminDao())

        val adminId = intent.getLongExtra("ADMIN_ID", -1L)
        val isEdit  = adminId != -1L

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.title = if (isEdit) "Sửa thông tin" else "Thêm quản trị viên"

        // Ẩn card mật khẩu khi sửa
        if (isEdit) {
            binding.cardPassword.visibility = View.GONE
            lifecycleScope.launch {
                editAdmin = repository.getById(adminId)
                runOnUiThread { editAdmin?.let { fillForm(it) } }
            }
        }

        setupAvatarPresets()
        binding.btnSave.setOnClickListener   { saveAdmin() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun setupAvatarPresets() {
        binding.ivPickGallery.setOnClickListener { imagePickerLauncher.launch("image/*") }
    }

    private fun clearPresetBorder() {}

    private fun fillForm(a: Admin) {
        binding.etFullName.setText(a.fullName)
        binding.etUsername.setText(a.username)
        binding.etEmail.setText(a.email)
        if (a.avatarPath.isNotEmpty())
            Glide.with(this).load(a.avatarPath).circleCrop()
                .placeholder(R.drawable.ic_person_placeholder).into(binding.ivAvatar)
    }

    private fun saveAdmin() {
        val fullName = binding.etFullName.text.toString().trim()
        val username = binding.etUsername.text.toString().trim()
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val isEdit   = editAdmin != null
        var hasError = false

        if (fullName.isEmpty()) { binding.tilFullName.error = "Vui lòng nhập họ tên"; hasError = true }
        else binding.tilFullName.error = null
        if (username.isEmpty()) { binding.tilUsername.error = "Vui lòng nhập tên đăng nhập"; hasError = true }
        else binding.tilUsername.error = null
        if (!isEdit && password.isEmpty()) { binding.tilPassword.error = "Vui lòng nhập mật khẩu"; hasError = true }
        else binding.tilPassword.error = null
        if (hasError) return

        val avatarPath = selectedImagePath ?: editAdmin?.avatarPath ?: ""

        lifecycleScope.launch {
            val existing = repository.getByUsername(username)
            if (existing != null && existing.id != editAdmin?.id) {
                runOnUiThread { binding.tilUsername.error = "Tên đăng nhập đã tồn tại" }
                return@launch
            }
            if (isEdit) {
                repository.update(editAdmin!!.copy(
                    fullName = fullName, username = username,
                    email = email, avatarPath = avatarPath
                ))
                runOnUiThread { Toast.makeText(this@AddEditAdminActivity, "Đã cập nhật", Toast.LENGTH_SHORT).show() }
            } else {
                repository.insert(Admin(
                    fullName = fullName, username = username,
                    password = password, email = email, avatarPath = avatarPath
                ))
                runOnUiThread { Toast.makeText(this@AddEditAdminActivity, "Đã thêm tài khoản", Toast.LENGTH_SHORT).show() }
            }
            finish()
        }
    }
}
