package com.example.qlsk.ui.medicalrecord

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.data.repository.MedicalRecordRepository
import com.example.qlsk.databinding.ActivityMedicalRecordDetailBinding
import kotlinx.coroutines.launch

class MedicalRecordDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicalRecordDetailBinding
    private lateinit var repository: MedicalRecordRepository
    private var recordId: Long    = -1L
    private var readOnly: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedicalRecordDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        recordId = intent.getLongExtra("RECORD_ID", -1L)
        readOnly = intent.getBooleanExtra("READ_ONLY", false)
        if (recordId == -1L) { finish(); return }

        repository = MedicalRecordRepository((application as QLSKApplication).database.medicalRecordDao())
        loadRecord()
    }

    private fun loadRecord() {
        lifecycleScope.launch {
            val item = repository.getByIdWithDetails(recordId) ?: return@launch
            val rec  = item.record
            runOnUiThread {
                // Ngày khám
                binding.tvVisitDate.text = "Ngày khám: ${rec.visitDate}"

                // Tiêu đề hồ sơ
                binding.tvRecordTitle.text = "Hồ sơ bệnh án #${rec.id}"

                // Bệnh nhân
                binding.tvPatientName.text  = item.patient.fullName
                binding.tvPatientInfo.text  = "Giới tính: ${item.patient.gender} • Ngày sinh: ${item.patient.dateOfBirth}"
                binding.tvPatientPhone.text = "SĐT: ${item.patient.phone}"

                // Bác sĩ
                val doc = item.doctor
                if (doc != null) {
                    binding.tvDoctorName.text     = doc.fullName
                    binding.tvDoctorSpecialty.text = "Chuyên khoa: ${doc.specialty}"
                    binding.tvDoctorPhone.text     = "SĐT: ${doc.phone}"
                } else {
                    binding.tvDoctorName.text     = "—"
                    binding.tvDoctorSpecialty.text = ""
                    binding.tvDoctorPhone.text     = ""
                }

                // Nội dung
                binding.tvDiagnosis.text    = rec.diagnosis.ifEmpty { "Chưa có chẩn đoán" }
                binding.tvSymptoms.text     = rec.symptoms.ifEmpty { "Không có triệu chứng ghi nhận" }
                binding.tvPrescription.text = rec.prescription.ifEmpty { "Không có đơn thuốc" }
                binding.tvNote.text         = rec.note.ifEmpty { "Không có ghi chú" }

                // Nút Sửa — ẩn hoàn toàn (yêu cầu xóa)
                binding.btnEdit.visibility = View.GONE
            }
        }
    }

    override fun onResume() { super.onResume(); loadRecord() }
}
