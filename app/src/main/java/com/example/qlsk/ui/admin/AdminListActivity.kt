package com.example.qlsk.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.R
import com.example.qlsk.data.model.Admin
import com.example.qlsk.data.repository.AdminRepository
import com.example.qlsk.databinding.ActivityAdminListBinding
import com.example.qlsk.ui.login.LoginActivity
import kotlinx.coroutines.launch

class AdminListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminListBinding
    private lateinit var repository: AdminRepository
    private lateinit var adapter: AdminAdapter
    private var currentAdminId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        currentAdminId = LoginActivity.getLoggedAdminId(this)
        repository = AdminRepository((application as QLSKApplication).database.adminDao())

        adapter = AdminAdapter(
            currentAdminId = currentAdminId,
            onEditClick = { admin ->
                if (admin.username == "admin" && admin.id != currentAdminId) {
                    Toast.makeText(this, "Bạn không có quyền thực hiện thao tác này!", Toast.LENGTH_SHORT).show()
                    return@AdminAdapter
                }
                startActivity(Intent(this, AddEditAdminActivity::class.java).putExtra("ADMIN_ID", admin.id))
            },
            onDeleteClick = { admin -> confirmDelete(admin) },
            onChangePasswordClick = { admin ->
                if (admin.username == "admin" && admin.id != currentAdminId) {
                    Toast.makeText(this, "Bạn không có quyền thực hiện thao tác này!", Toast.LENGTH_SHORT).show()
                    return@AdminAdapter
                }
                startActivity(Intent(this, ChangePasswordActivity::class.java).putExtra("ADMIN_ID", admin.id))
            }
        )
        binding.recyclerView.adapter = adapter

        repository.allAdmins.observe(this) { list ->
            adapter.submitList(list)
            binding.tvEmpty.visibility  = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.tvListLabel.text    = "Danh sách tài khoản (${list.size})"
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.menu_admin_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_add_admin) {
            startActivity(Intent(this, AddEditAdminActivity::class.java))
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun confirmDelete(admin: Admin) {
        if (admin.username == "admin") {
            Toast.makeText(this, "Không thể xóa tài khoản hệ thống admin!", Toast.LENGTH_SHORT).show(); return
        }
        if (admin.id == currentAdminId) {
            Toast.makeText(this, "Bạn không thể xóa tài khoản đang đăng nhập.", Toast.LENGTH_SHORT).show(); return
        }
        lifecycleScope.launch {
            val count = repository.countActive()
            runOnUiThread {
                if (count <= 1) {
                    Toast.makeText(this@AdminListActivity, "Phải còn ít nhất một tài khoản hoạt động.", Toast.LENGTH_SHORT).show()
                    return@runOnUiThread
                }
                AlertDialog.Builder(this@AdminListActivity)
                    .setTitle("Xóa quản trị viên")
                    .setMessage("Xóa tài khoản \"${admin.username}\"?")
                    .setPositiveButton("Xóa") { _, _ -> lifecycleScope.launch { repository.delete(admin) } }
                    .setNegativeButton("Hủy", null).show()
            }
        }
    }
}
