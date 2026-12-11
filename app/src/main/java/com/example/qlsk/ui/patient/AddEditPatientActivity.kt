package com.example.qlsk.ui.patient

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.qlsk.QLSKApplication
import com.example.qlsk.R
import com.example.qlsk.data.model.Patient
import com.example.qlsk.data.repository.PatientRepository
import com.example.qlsk.databinding.ActivityAddEditPatientBinding
import com.example.qlsk.utils.DateUtils
import com.example.qlsk.utils.ImageUtils
import com.example.qlsk.utils.ValidationUtils
import kotlinx.coroutines.launch
import java.util.Calendar

class AddEditPatientActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditPatientBinding
    private lateinit var repository: PatientRepository
    private var editPatient: Patient? = null
    private var selectedImagePath: String? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val path = ImageUtils.copyToInternalStorage(this, it, "avatars")
            selectedImagePath = path ?: it.toString()
            Glide.with(this).load(path ?: it).circleCrop().into(binding.ivAvatar)
            clearPresetBorder()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditPatientBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = PatientRepository((application as QLSKApplication).database.patientDao())

        val patientId = intent.getLongExtra("PATIENT_ID", -1L)
        val isEdit = patientId != -1L

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.title = if (isEdit) "Sửa bệnh nhân" else "Thêm bệnh nhân"

        if (isEdit) {
            lifecycleScope.launch {
                editPatient = repository.getById(patientId)
                runOnUiThread { editPatient?.let { fillForm(it) } }
            }
        }

        setupAvatarPresets()

        binding.btnPickDate.setOnClickListener { showDatePicker() }
        binding.etDateOfBirth.setOnClickListener { showDatePicker() }
        binding.btnSave.setOnClickListener   { savePatient() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun setupAvatarPresets() {
        binding.ivPickGallery.setOnClickListener { imagePickerLauncher.launch("image/*") }
    }

    private fun clearPresetBorder() {}

    private fun fillForm(p: Patient) {
        binding.etFullName.setText(p.fullName)
        binding.etDateOfBirth.setText(p.dateOfBirth)
        binding.etPhone.setText(p.phone)
        binding.etAddress.setText(p.address)
        binding.etEmail.setText(p.email)
        when (p.gender) {
            "Nam"  -> binding.rbMale.isChecked   = true
            "Nữ"   -> binding.rbFemale.isChecked = true
            else   -> binding.rbOther.isChecked  = true
        }
        if (p.avatarPath.isNotEmpty()) ImageUtils.loadAvatar(this, p.avatarPath, binding.ivAvatar)
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d -> binding.etDateOfBirth.setText("%02d/%02d/%04d".format(d, m + 1, y)) },
            cal.get(Calendar.YEAR) - 30,
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun savePatient() {
        val name    = binding.etFullName.text.toString().trim()
        val dob     = binding.etDateOfBirth.text.toString().trim()
        val phone   = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val email   = binding.etEmail.text.toString().trim()
        val gender  = when {
            binding.rbFemale.isChecked -> "Nữ"
            binding.rbOther.isChecked  -> "Khác"
            else                       -> "Nam"
        }

        var hasError = false
        if (name.isEmpty()) { binding.tilFullName.error = "Vui lòng nhập họ tên"; hasError = true }
        else binding.tilFullName.error = null
        if (dob.isEmpty()) { binding.tilDateOfBirth.error = "Vui lòng chọn ngày sinh"; hasError = true }
        else if (!DateUtils.isValidDate(dob)) { binding.tilDateOfBirth.error = "Ngày không hợp lệ"; hasError = true }
        else binding.tilDateOfBirth.error = null
        if (phone.isEmpty()) { binding.tilPhone.error = "Vui lòng nhập SĐT"; hasError = true }
        else if (!ValidationUtils.isValidPhone(phone)) { binding.tilPhone.error = "SĐT không hợp lệ"; hasError = true }
        else binding.tilPhone.error = null
        if (email.isNotEmpty() && !ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.error = "Email không hợp lệ"; hasError = true
        } else binding.tilEmail.error = null
        if (hasError) return

        val avatarPath = selectedImagePath ?: editPatient?.avatarPath ?: ""
        lifecycleScope.launch {
            if (editPatient != null) {
                repository.update(editPatient!!.copy(
                    fullName = name, dateOfBirth = dob, gender = gender,
                    phone = phone, address = address, email = email, avatarPath = avatarPath))
                runOnUiThread { Toast.makeText(this@AddEditPatientActivity, "Đã cập nhật", Toast.LENGTH_SHORT).show() }
            } else {
                repository.insert(Patient(
                    fullName = name, dateOfBirth = dob, gender = gender,
                    phone = phone, address = address, email = email, avatarPath = avatarPath))
                runOnUiThread { Toast.makeText(this@AddEditPatientActivity, "Đã thêm bệnh nhân", Toast.LENGTH_SHORT).show() }
            }
            finish()
        }
    }
}
