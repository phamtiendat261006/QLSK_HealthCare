package com.example.qlsk.ui.patient

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.R
import com.example.qlsk.data.repository.AppointmentRepository
import com.example.qlsk.data.repository.MedicalRecordRepository
import com.example.qlsk.data.repository.PatientRepository
import com.example.qlsk.databinding.ActivityPatientDetailBinding
import com.example.qlsk.ui.appointment.AppointmentAdapter
import com.example.qlsk.ui.appointment.AddEditAppointmentActivity
import com.example.qlsk.ui.medicalrecord.AddEditMedicalRecordActivity
import com.example.qlsk.ui.medicalrecord.MedicalRecordAdapter
import com.example.qlsk.ui.medicalrecord.MedicalRecordDetailActivity
import com.example.qlsk.utils.ImageUtils
import kotlinx.coroutines.launch

class PatientDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPatientDetailBinding
    private lateinit var patientRepo: PatientRepository
    private lateinit var appointmentRepo: AppointmentRepository
    private lateinit var medicalRepo: MedicalRecordRepository
    private var patientId: Long = -1L
    private var readOnly: Boolean = false

    // Track tab hiện tại: 0=lịch khám, 1=hồ sơ
    private var activeTab = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPatientDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        patientId = intent.getLongExtra("PATIENT_ID", -1L)
        readOnly  = intent.getBooleanExtra("READ_ONLY", false)
        if (patientId == -1L) { finish(); return }

        val db = (application as QLSKApplication).database
        patientRepo     = PatientRepository(db.patientDao())
        appointmentRepo = AppointmentRepository(db.appointmentDao())
        medicalRepo     = MedicalRecordRepository(db.medicalRecordDao())

        loadPatient()
        setupAdapters()
        setupTabButtons()
        // Mặc định hiện tab Lịch khám
        switchTab(0)
    }

    private fun loadPatient() {
        lifecycleScope.launch {
            val patient = patientRepo.getById(patientId) ?: return@launch
            runOnUiThread {
                binding.tvName.text    = patient.fullName
                binding.tvDob.text     = "Sinh ngày: ${patient.dateOfBirth}"
                binding.tvPhone.text   = patient.phone
                binding.tvEmail.text   = patient.email.ifEmpty { "—" }
                binding.tvAddress.text = patient.address.ifEmpty { "—" }

                // Badge giới tính
                binding.tvGender.text = patient.gender
                when (patient.gender) {
                    "Nam" -> { binding.tvGender.setBackgroundResource(R.drawable.bg_gender_tag_male);   binding.tvGender.setTextColor(Color.parseColor("#1565C0")) }
                    "Nữ"  -> { binding.tvGender.setBackgroundResource(R.drawable.bg_gender_tag_female); binding.tvGender.setTextColor(Color.parseColor("#AD1457")) }
                    else  -> { binding.tvGender.setBackgroundResource(R.drawable.bg_specialty_tag);     binding.tvGender.setTextColor(Color.parseColor("#4527A0")) }
                }

                ImageUtils.loadAvatar(this@PatientDetailActivity, patient.avatarPath, binding.ivAvatar)

                if (!readOnly) {
                    binding.btnEdit.visibility = View.VISIBLE
                    binding.btnEdit.setOnClickListener {
                        startActivity(Intent(this@PatientDetailActivity, AddEditPatientActivity::class.java)
                            .putExtra("PATIENT_ID", patientId))
                    }
                }
            }
        }
    }

    private lateinit var appointmentAdapter: AppointmentAdapter
    private lateinit var medicalAdapter: MedicalRecordAdapter

    private fun setupAdapters() {
        appointmentAdapter = AppointmentAdapter(
            onItemClick   = {},
            onEditClick   = { appt ->
                startActivity(Intent(this, AddEditAppointmentActivity::class.java)
                    .putExtra("APPOINTMENT_ID", appt.appointment.id))
            },
            onDeleteClick = { appt ->
                AlertDialog.Builder(this)
                    .setTitle("Xóa lịch khám")
                    .setMessage("Xóa lịch khám này?")
                    .setPositiveButton("Xóa") { _, _ -> lifecycleScope.launch { appointmentRepo.delete(appt.appointment) } }
                    .setNegativeButton("Hủy", null).show()
            },
            readOnly = readOnly
        )

        medicalAdapter = MedicalRecordAdapter(
            onItemClick   = { rec ->
                startActivity(Intent(this, MedicalRecordDetailActivity::class.java)
                    .putExtra("RECORD_ID", rec.record.id)
                    .putExtra("READ_ONLY", readOnly))
            },
            onEditClick   = { rec ->
                startActivity(Intent(this, AddEditMedicalRecordActivity::class.java)
                    .putExtra("RECORD_ID", rec.record.id))
            },
            onDeleteClick = { rec ->
                AlertDialog.Builder(this)
                    .setTitle("Xóa hồ sơ")
                    .setMessage("Xóa hồ sơ bệnh án này?")
                    .setPositiveButton("Xóa") { _, _ -> lifecycleScope.launch { medicalRepo.delete(rec.record) } }
                    .setNegativeButton("Hủy", null).show()
            },
            readOnly = readOnly
        )

        binding.recyclerSub.addItemDecoration(
            androidx.recyclerview.widget.DividerItemDecoration(this, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL).also { div ->
                getDrawable(R.drawable.divider_patient)?.let { div.setDrawable(it) }
            }
        )

        // Mặc định gán adapter tab 0 vào RecyclerView trước
        binding.recyclerSub.adapter = appointmentAdapter

        // Observe lịch khám: luôn submitList vào adapter, cập nhật empty nếu đang ở tab 0
        appointmentRepo.getByPatient(patientId).observe(this) { list ->
            binding.btnTabAppointment.text = "📅  Lịch khám (${list.size})"
            appointmentAdapter.submitList(list)
            if (activeTab == 0) {
                binding.tvSubEmpty.text = "Chưa có lịch khám nào cho bệnh nhân này."
                binding.tvSubEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        // Observe hồ sơ bệnh án: luôn submitList, cập nhật empty nếu đang ở tab 1
        medicalRepo.getByPatient(patientId).observe(this) { list ->
            binding.btnTabMedical.text = "📋  Hồ sơ bệnh án (${list.size})"
            medicalAdapter.submitList(list)
            if (activeTab == 1) {
                binding.tvSubEmpty.text = "Chưa có hồ sơ bệnh án nào cho bệnh nhân này."
                binding.tvSubEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun setupTabButtons() {
        binding.btnTabAppointment.setOnClickListener { switchTab(0) }
        binding.btnTabMedical.setOnClickListener     { switchTab(1) }
    }

    private fun switchTab(tab: Int) {
        activeTab = tab
        val blue  = android.content.res.ColorStateList.valueOf(Color.parseColor("#1565C0"))
        val white = android.content.res.ColorStateList.valueOf(Color.WHITE)
        val grey  = android.content.res.ColorStateList.valueOf(Color.parseColor("#BDBDBD"))

        val btnAppt    = binding.btnTabAppointment as com.google.android.material.button.MaterialButton
        val btnMedical = binding.btnTabMedical     as com.google.android.material.button.MaterialButton

        if (tab == 0) {
            btnAppt.backgroundTintList = blue;  btnAppt.setTextColor(Color.WHITE); btnAppt.setStrokeColor(blue)
            btnMedical.backgroundTintList = white; btnMedical.setTextColor(Color.parseColor("#78909C")); btnMedical.setStrokeColor(grey)
            binding.tvSectionLabel.text = "LỊCH SỬ & LỊCH HẸN SẮP TỚI"
            binding.recyclerSub.adapter = appointmentAdapter
            // Cập nhật empty state ngay lập tức dựa trên data hiện có
            val list = appointmentAdapter.currentList
            binding.tvSubEmpty.text = "Chưa có lịch khám nào cho bệnh nhân này."
            binding.tvSubEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        } else {
            btnMedical.backgroundTintList = blue;  btnMedical.setTextColor(Color.WHITE); btnMedical.setStrokeColor(blue)
            btnAppt.backgroundTintList = white; btnAppt.setTextColor(Color.parseColor("#78909C")); btnAppt.setStrokeColor(grey)
            binding.tvSectionLabel.text = "DANH SÁCH BỆNH ÁN & ĐƠN THUỐC"
            binding.recyclerSub.adapter = medicalAdapter
            val list = medicalAdapter.currentList
            binding.tvSubEmpty.text = "Chưa có hồ sơ bệnh án nào cho bệnh nhân này."
            binding.tvSubEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        loadPatient()
    }
}
