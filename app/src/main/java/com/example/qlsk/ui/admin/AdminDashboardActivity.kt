package com.example.qlsk.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.utils.ImageUtils
import com.example.qlsk.QLSKApplication
import com.example.qlsk.data.repository.AdminRepository
import com.example.qlsk.data.repository.AppointmentRepository
import com.example.qlsk.data.repository.DoctorRepository
import com.example.qlsk.data.repository.PatientRepository
import com.example.qlsk.databinding.ActivityAdminDashboardBinding
import com.example.qlsk.ui.appointment.AppointmentListActivity
import com.example.qlsk.ui.dashboard.DashboardActivity
import com.example.qlsk.ui.doctor.DoctorListActivity
import com.example.qlsk.ui.login.LoginActivity
import com.example.qlsk.ui.medicalrecord.MedicalRecordListActivity
import com.example.qlsk.ui.patient.PatientListActivity
import com.example.qlsk.utils.DateUtils
import kotlinx.coroutines.launch

// Màn hình trang chủ quản trị — hiển thị sau khi đăng nhập thành công
class AdminDashboardActivity : AppCompatActivity() {

    // Dùng để truy cập các thành phần giao diện
    private lateinit var binding: ActivityAdminDashboardBinding

    // Các kho dữ liệu để truy cập cơ sở dữ liệu
    private lateinit var adminRepo: AdminRepository           // Dữ liệu tài khoản quản trị viên
    private lateinit var patientRepo: PatientRepository       // Dữ liệu bệnh nhân
    private lateinit var doctorRepo: DoctorRepository         // Dữ liệu bác sĩ
    private lateinit var appointmentRepo: AppointmentRepository // Dữ liệu lịch khám

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Gắn giao diện với màn hình
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Điều chỉnh header xuống đúng vị trí, tránh bị che bởi thanh trạng thái của điện thoại
        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutHeader) { v, insets ->
            val chieuCaoThanhTrangThai = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(
                v.paddingLeft,
                chieuCaoThanhTrangThai + (8 * resources.displayMetrics.density).toInt(),
                v.paddingRight,
                v.paddingBottom
            )
            insets
        }

        // Khởi tạo các kho dữ liệu từ cơ sở dữ liệu của ứng dụng
        val db = (application as QLSKApplication).database
        adminRepo       = AdminRepository(db.adminDao())
        patientRepo     = PatientRepository(db.patientDao())
        doctorRepo      = DoctorRepository(db.doctorDao())
        appointmentRepo = AppointmentRepository(db.appointmentDao())

        // Tải thông tin quản trị viên đang đăng nhập lên header
        loadAdminInfo()

        // Tải số liệu thống kê: tổng bệnh nhân, bác sĩ, lịch hôm nay
        loadStats()

        // Gán sự kiện bấm cho các nút chức năng
        setupClickListeners()
    }

    // Hàm tải thông tin quản trị viên đang đăng nhập lên giao diện
    private fun loadAdminInfo() {
        // Lấy mã quản trị viên đang đăng nhập từ bộ nhớ thiết bị
        val adminId = LoginActivity.getLoggedAdminId(this)

        // Truy vấn cơ sở dữ liệu trên luồng nền
        lifecycleScope.launch {
            val admin = adminRepo.getById(adminId) ?: return@launch
            runOnUiThread {
                // Hiển thị họ tên lên header
                binding.tvAdminName.text = admin.fullName.ifEmpty { "Phạm Tiến Đạt" }

                // Hiển thị @tên_đăng_nhập • email bên dưới họ tên
                val thongTinPhu = "@${admin.username}" +
                        if (admin.email.isNotEmpty()) " • ${admin.email}" else ""
                binding.tvAdminSub.text = thongTinPhu

                // Tải ảnh đại diện lên header
                ImageUtils.loadAvatar(this@AdminDashboardActivity, admin.avatarPath, binding.ivAvatar)
            }
        }
    }

    // Hàm tải số liệu thống kê lên 3 ô số trên đầu trang
    private fun loadStats() {
        // Đếm tổng số bệnh nhân
        lifecycleScope.launch {
            val tongBenhNhan = patientRepo.count()
            runOnUiThread {
                binding.tvPatientCount.text = tongBenhNhan.toString()
                binding.tvPatientSub.text   = "$tongBenhNhan hồ sơ bệnh nhân"
            }
        }

        // Đếm tổng số bác sĩ
        lifecycleScope.launch {
            val tongBacSi = doctorRepo.count()
            runOnUiThread {
                binding.tvDoctorCount.text = tongBacSi.toString()
                binding.tvDoctorSub.text   = "$tongBacSi bác sĩ chuyên khoa"
            }
        }

        // Đếm số lịch khám trong ngày hôm nay
        lifecycleScope.launch {
            val homNay = DateUtils.today()
            val soLich = appointmentRepo.countToday(homNay)
            runOnUiThread {
                binding.tvTodayCount.text     = soLich.toString()
                binding.tvAppointmentSub.text = "$soLich ca khám hôm nay"
            }
        }
    }

    // Hàm gán sự kiện bấm cho các nút chức năng
    private fun setupClickListeners() {
        // Bấm "Quản lý Bệnh nhân" → mở danh sách bệnh nhân
        binding.cardPatients.setOnClickListener {
            startActivity(Intent(this, PatientListActivity::class.java))
        }

        // Bấm "Quản lý Bác sĩ" → mở danh sách bác sĩ
        binding.cardDoctors.setOnClickListener {
            startActivity(Intent(this, DoctorListActivity::class.java))
        }

        // Bấm "Lịch hẹn khám bệnh" → mở danh sách lịch khám
        binding.cardAppointments.setOnClickListener {
            startActivity(Intent(this, AppointmentListActivity::class.java))
        }

        // Bấm "Hồ sơ Bệnh án" → mở danh sách hồ sơ bệnh án
        binding.cardMedicalRecords.setOnClickListener {
            startActivity(Intent(this, MedicalRecordListActivity::class.java))
        }

        // Bấm "Quản trị viên & Phân quyền" → mở danh sách tài khoản quản trị viên
        binding.cardAdminList.setOnClickListener {
            startActivity(Intent(this, AdminListActivity::class.java))
        }

        // Bấm "Về trang chủ công khai" → quay về trang chủ, xóa toàn bộ màn hình quản trị phía sau
        binding.cardGoHome.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            })
        }

        // Hàm xử lý đăng xuất — dùng chung cho cả nút đăng xuất trên header
        val xuLyDangXuat: () -> Unit = {
            // Hiện hộp thoại xác nhận trước khi đăng xuất
            AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất?")
                .setPositiveButton("Đăng xuất") { _, _ ->
                    // Xóa thông tin phiên đăng nhập khỏi bộ nhớ thiết bị
                    LoginActivity.logout(this)

                    // Chuyển về trang chủ công khai, xóa toàn bộ màn hình quản trị
                    startActivity(Intent(this, DashboardActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    })
                    finish()
                }
                .setNegativeButton("Hủy", null).show()
        }

        // Gán hàm đăng xuất vào nút đăng xuất trên header
        binding.btnLogout.setOnClickListener { xuLyDangXuat() }
    }

    // Mỗi khi quay lại màn hình này → tải lại số liệu và thông tin admin
    // để cập nhật nếu có thay đổi từ các màn hình khác
    override fun onResume() {
        super.onResume()
        loadStats()
        loadAdminInfo()
    }
}
