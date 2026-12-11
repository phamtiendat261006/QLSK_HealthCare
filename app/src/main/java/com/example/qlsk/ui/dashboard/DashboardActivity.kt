package com.example.qlsk.ui.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qlsk.R
import com.example.qlsk.QLSKApplication
import com.example.qlsk.data.repository.AppointmentRepository
import com.example.qlsk.data.repository.DoctorRepository
import com.example.qlsk.data.repository.PatientRepository
import com.example.qlsk.databinding.ActivityDashboardBinding
import com.example.qlsk.databinding.DialogRequestBinding
import com.example.qlsk.databinding.DialogRequestListBinding
import com.example.qlsk.ui.doctor.DoctorDetailActivity
import com.example.qlsk.ui.login.LoginActivity
import com.example.qlsk.ui.patient.PatientDetailActivity
import com.example.qlsk.utils.DateUtils
import kotlinx.coroutines.launch

// Màn hình trang chủ công khai — không cần đăng nhập để xem
// Đây là màn hình đầu tiên khi mở ứng dụng
class DashboardActivity : AppCompatActivity() {

    // Dùng để truy cập các thành phần giao diện
    private lateinit var binding: ActivityDashboardBinding

    // Các kho dữ liệu để lấy thông tin từ cơ sở dữ liệu
    private lateinit var patientRepo: PatientRepository       // Dữ liệu bệnh nhân
    private lateinit var doctorRepo: DoctorRepository         // Dữ liệu bác sĩ
    private lateinit var appointmentRepo: AppointmentRepository // Dữ liệu lịch khám

    // Bộ hiển thị danh sách bác sĩ và bệnh nhân
    private lateinit var doctorAdapter: DashboardDoctorAdapter
    private lateinit var patientAdapter: DashboardPatientAdapter

    // Danh sách yêu cầu
    // Có sẵn 2 yêu cầu mẫu để minh họa
    private val requestList = mutableListOf(
        RequestItem(
            name    = "Nguyễn Thị Hoa",
            contact = "hoa.nguyen@gmail.com",
            content = "Tôi muốn đặt lịch khám da liễu cho con gái 8 tuổi, bé bị nổi mẩn đỏ ở mặt."
        ),
        RequestItem(
            name    = "Trần Văn Bình",
            contact = "0912345678",
            content = "Nhờ tư vấn về lịch khám tim mạch định kỳ cho người cao tuổi (68 tuổi)."
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Gắn giao diện với màn hình
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Khởi tạo các kho dữ liệu từ cơ sở dữ liệu của ứng dụng
        val db = (application as QLSKApplication).database
        patientRepo     = PatientRepository(db.patientDao())
        doctorRepo      = DoctorRepository(db.doctorDao())
        appointmentRepo = AppointmentRepository(db.appointmentDao())

        setupAdapters()        // Cài đặt danh sách bác sĩ và bệnh nhân
        setupClickListeners()  // Gán sự kiện bấm cho các nút
        observeData()          // Lắng nghe thay đổi dữ liệu để tự cập nhật giao diện
        loadStats()            // Tải số liệu thống kê lên 3 ô số
        updateRequestCountLabel() // Cập nhật số lượng yêu cầu liên hệ trên nút

        // Điều chỉnh header xuống đúng vị trí, tránh bị che bởi thanh trạng thái của điện thoại
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val chieuCaoThanhTrangThai = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.layoutHeader.setPadding(
                binding.layoutHeader.paddingLeft,
                chieuCaoThanhTrangThai + (12 * resources.displayMetrics.density).toInt(),
                binding.layoutHeader.paddingRight,
                binding.layoutHeader.paddingBottom
            )
            insets
        }
    }

    // Hàm cài đặt danh sách bác sĩ và bệnh nhân
    private fun setupAdapters() {
        // Danh sách bác sĩ cuộn ngang — bấm vào thì xem chi tiết (chỉ đọc)
        doctorAdapter = DashboardDoctorAdapter { doctor ->
            startActivity(
                Intent(this, DoctorDetailActivity::class.java)
                    .putExtra("DOCTOR_ID", doctor.id)
                    .putExtra("READ_ONLY", true) // Chế độ chỉ đọc, không cho sửa
            )
        }
        binding.rvDoctors.adapter = doctorAdapter
        // Hiển thị theo chiều ngang
        binding.rvDoctors.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        // Danh sách bệnh nhân cuộn dọc — bấm vào thì xem chi tiết (chỉ đọc)
        patientAdapter = DashboardPatientAdapter { patient ->
            startActivity(
                Intent(this, PatientDetailActivity::class.java)
                    .putExtra("PATIENT_ID", patient.id)
                    .putExtra("READ_ONLY", true) // Chế độ chỉ đọc, không cho sửa
            )
        }
        binding.rvPatients.adapter = patientAdapter
        binding.rvPatients.layoutManager = LinearLayoutManager(this)
        // Thêm đường kẻ phân cách giữa các dòng bệnh nhân
        binding.rvPatients.addItemDecoration(
            androidx.recyclerview.widget.DividerItemDecoration(this, LinearLayoutManager.VERTICAL).also { div ->
                getDrawable(R.drawable.divider_patient)?.let { div.setDrawable(it) }
            }
        )
    }

    // Hàm gán sự kiện bấm cho các nút trên trang chủ
    private fun setupClickListeners() {
        // Bấm "Đăng nhập quản trị" → mở màn hình đăng nhập
        binding.btnAdminLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        // Bấm "Thoát ứng dụng" → hiện hộp thoại xác nhận rồi đóng toàn bộ app
        binding.btnExit.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Thoát ứng dụng")
                .setMessage("Bạn có chắc muốn thoát?")
                .setPositiveButton("Thoát") { _, _ -> finishAffinity() }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Bấm "Gửi yêu cầu liên hệ" → hiện form nhập thông tin
        binding.btnMoreRequest.setOnClickListener { showRequestDialog() }

        // Bấm "Xem các yêu cầu đã gửi" → hiện danh sách yêu cầu
        binding.btnRequestList.setOnClickListener { showRequestListDialog() }

        // Bấm email ở footer → mở ứng dụng email của điện thoại
        binding.tvFooterEmail.setOnClickListener {
            startActivity(Intent.createChooser(
                Intent(Intent.ACTION_SENDTO).apply { data = Uri.parse("mailto:52400108@student.tdtu.edu.vn") },
                "Gửi email qua..."
            ))
        }

        // Bấm số điện thoại ở footer → mở ứng dụng gọi điện
        binding.tvFooterPhone.setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:0854234128") })
        }
    }

    // Hàm lắng nghe thay đổi dữ liệu — danh sách tự cập nhật khi có thêm/xóa/sửa
    private fun observeData() {
        // Lắng nghe danh sách bác sĩ — tự cập nhật khi có thay đổi
        doctorRepo.allDoctors.observe(this) { list ->
            doctorAdapter.submitList(list)
            // Hiện chữ "Chưa có bác sĩ" nếu danh sách trống
            binding.tvNoDoctors.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.tvDoctorCountLabel.text = "${list.size} bác sĩ"
        }

        // Lắng nghe danh sách bệnh nhân — tự cập nhật khi có thay đổi
        patientRepo.allPatients.observe(this) { list ->
            patientAdapter.submitList(list)
            // Hiện chữ "Chưa có bệnh nhân" nếu danh sách trống
            binding.tvNoPatients.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    // Hàm tải số liệu thống kê lên 3 ô số trên đầu trang
    private fun loadStats() {
        // Hiển thị ngày hôm nay trên ô lịch
        binding.tvTodayDate.text = DateUtils.today()

        // Đếm tổng số bệnh nhân
        lifecycleScope.launch {
            val tongBenhNhan = patientRepo.count()
            runOnUiThread { binding.tvPatientCount.text = tongBenhNhan.toString() }
        }

        // Đếm tổng số bác sĩ
        lifecycleScope.launch {
            val tongBacSi = doctorRepo.count()
            runOnUiThread { binding.tvDoctorCount.text = tongBacSi.toString() }
        }

        // Đếm số lịch khám trong ngày hôm nay
        lifecycleScope.launch {
            val homNay = DateUtils.today()
            val soLich = appointmentRepo.countToday(homNay)
            runOnUiThread { binding.tvTodayAppointments.text = soLich.toString() }
        }
    }

    // Cập nhật số lượng yêu cầu liên hệ trên nút xem danh sách
    private fun updateRequestCountLabel() {
        binding.btnRequestList.text =
            "Xem các yêu cầu liên hệ đã gửi (${requestList.size})"
    }

    // Mỗi khi quay lại màn hình này → tải lại số liệu thống kê
    override fun onResume() {
        super.onResume()
        loadStats()
    }

    // Hàm hiện hộp thoại form gửi yêu cầu liên hệ
    private fun showRequestDialog() {
        val dialogBinding = DialogRequestBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Gửi yêu cầu", null)
            .setNegativeButton("Hủy", null)
            .create()

        dialog.show()

        // Xử lý nút "Gửi yêu cầu" — kiểm tra dữ liệu trước khi lưu
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val hoTen   = dialogBinding.etName.text.toString().trim()
            val lienHe  = dialogBinding.etContact.text.toString().trim()
            val noiDung = dialogBinding.etContent.text.toString().trim()

            var coLoi = false

            // Kiểm tra không được để trống họ tên
            if (hoTen.isEmpty()) {
                dialogBinding.tilName.error = "Vui lòng nhập họ tên"; coLoi = true
            } else dialogBinding.tilName.error = null

            // Kiểm tra không được để trống liên hệ
            if (lienHe.isEmpty()) {
                dialogBinding.tilContact.error = "Vui lòng nhập email hoặc SĐT"; coLoi = true
            } else dialogBinding.tilContact.error = null

            // Kiểm tra không được để trống nội dung
            if (noiDung.isEmpty()) {
                dialogBinding.tilContent.error = "Vui lòng nhập nội dung"; coLoi = true
            } else dialogBinding.tilContent.error = null

            if (!coLoi) {
                dialog.dismiss()
                // Thêm yêu cầu vào danh sách trong bộ nhớ
                requestList.add(RequestItem(name = hoTen, contact = lienHe, content = noiDung))
                updateRequestCountLabel()
                showThankYouDialog() // Hiện thông báo cảm ơn
            }
        }
    }

    // Hàm hiện hộp thoại cảm ơn sau khi gửi yêu cầu thành công
    private fun showThankYouDialog() {
        AlertDialog.Builder(this)
            .setTitle("✅  Đã gửi thành công!")
            .setMessage("Cảm ơn bạn đã gửi yêu cầu!\nChúng tôi sẽ liên hệ với bạn sớm nhất có thể!")
            .setPositiveButton("Đóng", null)
            .show()
    }

    // Hàm hiện hộp thoại danh sách các yêu cầu đã gửi
    private fun showRequestListDialog() {
        val dialogBinding = DialogRequestListBinding.inflate(layoutInflater)

        if (requestList.isEmpty()) {
            // Chưa có yêu cầu nào → hiện chữ thông báo
            dialogBinding.rvRequests.visibility   = View.GONE
            dialogBinding.tvNoRequests.visibility = View.VISIBLE
        } else {
            // Có yêu cầu → hiện danh sách
            dialogBinding.rvRequests.visibility   = View.VISIBLE
            dialogBinding.tvNoRequests.visibility = View.GONE
            dialogBinding.rvRequests.adapter = RequestAdapter(requestList.toList())
            dialogBinding.rvRequests.layoutManager = LinearLayoutManager(this)
        }

        AlertDialog.Builder(this)
            .setTitle("Danh sách yêu cầu liên hệ (${requestList.size})")
            .setView(dialogBinding.root)
            .setPositiveButton("Đóng", null)
            .show()
    }
}
