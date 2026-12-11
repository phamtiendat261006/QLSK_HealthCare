package com.example.qlsk.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.data.repository.AdminRepository
import com.example.qlsk.databinding.ActivityLoginBinding
import com.example.qlsk.ui.admin.AdminDashboardActivity
import kotlinx.coroutines.launch

// Màn hình đăng nhập dành cho quản trị viên
class LoginActivity : AppCompatActivity() {

    // Dùng để truy cập các thành phần giao diện
    private lateinit var binding: ActivityLoginBinding

    // Dùng để truy cập dữ liệu tài khoản trong cơ sở dữ liệu
    private lateinit var repository: AdminRepository

    // Các tên khóa dùng để lưu thông tin đăng nhập vào bộ nhớ thiết bị
    companion object {
        private const val PREF_NAME    = "qlsk_prefs"       // Tên kho lưu trữ
        private const val KEY_REMEMBER = "remember_login"   // Có ghi nhớ đăng nhập không
        private const val KEY_USERNAME = "saved_username"   // Tên đăng nhập đã lưu
        private const val KEY_PASSWORD = "saved_password"   // Mật khẩu đã lưu
        private const val KEY_ADMIN_ID = "logged_admin_id"  // Mã quản trị viên đang đăng nhập

        // Lấy mã quản trị viên đang đăng nhập, trả về -1 nếu chưa đăng nhập
        fun getLoggedAdminId(context: Context): Long =
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getLong(KEY_ADMIN_ID, -1L)

        // Xóa thông tin đăng nhập khỏi bộ nhớ thiết bị (đăng xuất)
        fun logout(context: Context) {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
                .remove(KEY_ADMIN_ID).apply()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Gắn giao diện với màn hình
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Bấm mũi tên trên thanh tiêu đề → quay lại trang chủ
        binding.toolbarLogin.setNavigationOnClickListener { finish() }

        // Khởi tạo kho dữ liệu tài khoản
        repository = AdminRepository((application as QLSKApplication).database.adminDao())

        // Đọc thông tin đã lưu trong bộ nhớ thiết bị
        val prefs        = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val savedAdminId = prefs.getLong(KEY_ADMIN_ID, -1L)

        // Nếu đã đăng nhập từ trước → vào thẳng trang quản trị, không cần đăng nhập lại
        if (savedAdminId != -1L) { goToAdmin(); return }

        // Nếu đã tick "Ghi nhớ đăng nhập" → điền sẵn thông tin vào ô nhập liệu
        if (prefs.getBoolean(KEY_REMEMBER, false)) {
            binding.etUsername.setText(prefs.getString(KEY_USERNAME, ""))
            binding.etPassword.setText(prefs.getString(KEY_PASSWORD, ""))
            binding.cbRemember.isChecked = true
        }

        // Bấm nút đăng nhập → gọi hàm xác thực
        binding.btnLogin.setOnClickListener { attemptLogin() }

        // Bấm "Quên mật khẩu?" → hiện hộp thoại thông tin liên hệ
        binding.tvForgotPassword.setOnClickListener { showForgotPasswordDialog() }
    }

    // Hàm xử lý đăng nhập
    private fun attemptLogin() {
        // Lấy nội dung từ ô nhập liệu, bỏ khoảng trắng thừa
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Kiểm tra không để trống tên đăng nhập
        if (username.isEmpty()) { binding.tilUsername.error = "Vui lòng nhập tên đăng nhập"; return }
        binding.tilUsername.error = null

        // Kiểm tra không để trống mật khẩu
        if (password.isEmpty()) { binding.tilPassword.error = "Vui lòng nhập mật khẩu"; return }
        binding.tilPassword.error = null

        // Hiện vòng xoay chờ và khóa nút đăng nhập để tránh bấm nhiều lần
        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled     = false

        // Truy vấn cơ sở dữ liệu trên luồng nền để không làm đơ giao diện
        lifecycleScope.launch {
            // Kiểm tra tên đăng nhập và mật khẩu với dữ liệu trong cơ sở dữ liệu
            val admin = repository.login(username, password)

            // Quay về luồng chính để cập nhật giao diện
            runOnUiThread {
                // Ẩn vòng xoay, mở lại nút đăng nhập
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled     = true

                if (admin != null) {
                    // Đăng nhập thành công → lưu thông tin vào bộ nhớ thiết bị
                    val editor = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
                    editor.putLong(KEY_ADMIN_ID, admin.id)

                    if (binding.cbRemember.isChecked) {
                        // Có tick ghi nhớ → lưu tên đăng nhập và mật khẩu
                        editor.putBoolean(KEY_REMEMBER, true)
                        editor.putString(KEY_USERNAME, username)
                        editor.putString(KEY_PASSWORD, password)
                    } else {
                        // Không tick ghi nhớ → xóa thông tin đã lưu trước đó
                        editor.putBoolean(KEY_REMEMBER, false)
                        editor.remove(KEY_USERNAME)
                        editor.remove(KEY_PASSWORD)
                    }
                    editor.apply() // Lưu vào bộ nhớ thiết bị

                    // Chuyển sang trang quản trị
                    goToAdmin()
                } else {
                    // Sai tài khoản → hiện thông báo lỗi
                    Toast.makeText(this@LoginActivity, "Tên đăng nhập hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Chuyển sang trang quản trị và đóng màn hình đăng nhập
    // Đóng màn hình này để bấm quay lại không về màn hình đăng nhập nữa
    private fun goToAdmin() {
        startActivity(Intent(this, AdminDashboardActivity::class.java))
        finish()
    }

    // Hiện hộp thoại hướng dẫn khi quên mật khẩu
    private fun showForgotPasswordDialog() {
        AlertDialog.Builder(this)
            .setTitle("🔑  Quên mật khẩu?")
            .setMessage("Vui lòng liên hệ để được hỗ trợ khôi phục mật khẩu.\n\n📧 Email: 52400108@student.tdtu.edu.vn\n📞 Hotline: 0854234128")
            .setPositiveButton("Đã hiểu", null)
            .show()
    }
}
