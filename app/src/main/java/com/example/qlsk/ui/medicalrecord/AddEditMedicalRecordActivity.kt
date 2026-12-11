package com.example.qlsk.ui.medicalrecord

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.data.model.Doctor
import com.example.qlsk.data.model.MedicalRecord
import com.example.qlsk.data.model.Patient
import com.example.qlsk.data.repository.DoctorRepository
import com.example.qlsk.data.repository.MedicalRecordRepository
import com.example.qlsk.data.repository.PatientRepository
import com.example.qlsk.databinding.ActivityAddEditMedicalRecordBinding
import kotlinx.coroutines.launch
import java.util.Calendar

class AddEditMedicalRecordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditMedicalRecordBinding
    private lateinit var medicalRepo: MedicalRecordRepository
    private lateinit var patientRepo: PatientRepository
    private lateinit var doctorRepo: DoctorRepository

    private var patientList: List<Patient> = emptyList()
    private var doctorList: List<Doctor>   = emptyList()
    private var editRecord: MedicalRecord? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditMedicalRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = (application as QLSKApplication).database
        medicalRepo = MedicalRecordRepository(db.medicalRecordDao())
        patientRepo = PatientRepository(db.patientDao())
        doctorRepo  = DoctorRepository(db.doctorDao())

        val recordId        = intent.getLongExtra("RECORD_ID", -1L)
        val presetPatientId = intent.getLongExtra("PATIENT_ID", -1L)
        val isEdit          = recordId != -1L

        // Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.title = if (isEdit) "Sửa bệnh án" else "Thêm bệnh án"

        loadDropdowns(presetPatientId)

        binding.btnPickDate.setOnClickListener { showDatePicker() }
        binding.etVisitDate.setOnClickListener { showDatePicker() }
        binding.btnSave.setOnClickListener     { saveRecord() }
        binding.btnCancel.setOnClickListener   { finish() }

        if (isEdit) {
            lifecycleScope.launch {
                editRecord = medicalRepo.getById(recordId)
                runOnUiThread { editRecord?.let { fillForm(it) } }
            }
        }
    }

    private fun loadDropdowns(presetPatientId: Long) {
        patientRepo.allPatients.observe(this) { list ->
            patientList = list
            // Hiển thị: "Tên BN • SĐT: xxx • NS: dd/MM/yyyy"
            val labels = list.map { p ->
                "${p.fullName} • ${p.phone}"
            }
            binding.spinnerPatient.adapter =
                ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)

            if (presetPatientId != -1L) {
                val idx = list.indexOfFirst { it.id == presetPatientId }
                if (idx >= 0) binding.spinnerPatient.setSelection(idx)
            }
            editRecord?.let { rec ->
                val idx = list.indexOfFirst { it.id == rec.patientId }
                if (idx >= 0) binding.spinnerPatient.setSelection(idx)
            }
        }

        doctorRepo.allDoctors.observe(this) { list ->
            doctorList = list
            // Hiển thị: "BS.CKI Tên BS – Chuyên khoa"
            val labels = listOf("— Không có —") + list.map { d ->
                "${d.fullName} – ${d.specialty}"
            }
            binding.spinnerDoctor.adapter =
                ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)

            editRecord?.let { rec ->
                if (rec.doctorId != null) {
                    val idx = list.indexOfFirst { it.id == rec.doctorId }
                    if (idx >= 0) binding.spinnerDoctor.setSelection(idx + 1)
                }
            }
        }
    }

    private fun fillForm(r: MedicalRecord) {
        binding.etVisitDate.setText(r.visitDate)
        binding.etSymptoms.setText(r.symptoms)
        binding.etDiagnosis.setText(r.diagnosis)
        binding.etPrescription.setText(r.prescription)
        binding.etNote.setText(r.note)
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d -> binding.etVisitDate.setText("%02d/%02d/%04d".format(d, m + 1, y)) },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveRecord() {
        if (patientList.isEmpty()) {
            Toast.makeText(this, "Chưa có bệnh nhân nào", Toast.LENGTH_SHORT).show(); return
        }

        val date = binding.etVisitDate.text.toString().trim()
        if (date.isEmpty()) { binding.tilVisitDate.error = "Vui lòng chọn ngày khám"; return }
        binding.tilVisitDate.error = null

        val diagnosis = binding.etDiagnosis.text.toString().trim()
        if (diagnosis.isEmpty()) { binding.tilDiagnosis.error = "Vui lòng nhập chẩn đoán"; return }
        binding.tilDiagnosis.error = null

        val patientId     = patientList[binding.spinnerPatient.selectedItemPosition].id
        val doctorSpinIdx = binding.spinnerDoctor.selectedItemPosition
        val doctorId: Long? = if (doctorSpinIdx == 0) null else doctorList.getOrNull(doctorSpinIdx - 1)?.id

        val symptoms     = binding.etSymptoms.text.toString().trim()
        val prescription = binding.etPrescription.text.toString().trim()
        val note         = binding.etNote.text.toString().trim()

        lifecycleScope.launch {
            if (editRecord != null) {
                medicalRepo.update(editRecord!!.copy(
                    patientId = patientId, doctorId = doctorId, visitDate = date,
                    symptoms = symptoms, diagnosis = diagnosis,
                    prescription = prescription, note = note
                ))
                runOnUiThread { Toast.makeText(this@AddEditMedicalRecordActivity, "Đã cập nhật hồ sơ", Toast.LENGTH_SHORT).show() }
            } else {
                medicalRepo.insert(MedicalRecord(
                    patientId = patientId, doctorId = doctorId, visitDate = date,
                    symptoms = symptoms, diagnosis = diagnosis,
                    prescription = prescription, note = note
                ))
                runOnUiThread { Toast.makeText(this@AddEditMedicalRecordActivity, "Đã thêm hồ sơ", Toast.LENGTH_SHORT).show() }
            }
            finish()
        }
    }
}
