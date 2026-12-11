package com.example.qlsk.ui.doctor

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.qlsk.QLSKApplication
import com.example.qlsk.R
import com.example.qlsk.data.model.Doctor
import com.example.qlsk.data.repository.DoctorRepository
import com.example.qlsk.databinding.ActivityAddEditDoctorBinding
import com.example.qlsk.utils.DateUtils
import com.example.qlsk.utils.ImageUtils
import com.example.qlsk.utils.ValidationUtils
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.util.Calendar

class AddEditDoctorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditDoctorBinding
    private lateinit var repository: DoctorRepository
    private var editDoctor: Doctor? = null
    private var selectedImagePath: String? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val path = ImageUtils.copyToInternalStorage(this, it, "avatars")
            if (path != null) {
                selectedImagePath = path
                Glide.with(this).load(path).circleCrop().into(binding.ivAvatar)
            } else {
                selectedImagePath = it.toString()
                Glide.with(this).load(it).circleCrop().into(binding.ivAvatar)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditDoctorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = DoctorRepository(
            (application as QLSKApplication).database.doctorDao()
        )

        val doctorId = intent.getLongExtra("DOCTOR_ID", -1L)
        val isEdit = doctorId != -1L

        // Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.title = if (isEdit) "Sửa thông tin bác sĩ" else "Thêm bác sĩ mới"

        if (isEdit) {
            lifecycleScope.launch {
                editDoctor = repository.getById(doctorId)
                runOnUiThread { editDoctor?.let { fillForm(it) } }
            }
        }

        setupSpecialtyChips()

        binding.etDateOfBirth.setOnClickListener { showDatePicker(binding.etDateOfBirth) }
        binding.etStartDate.setOnClickListener   { showDatePicker(binding.etStartDate) }
        binding.btnSave.setOnClickListener       { saveDoctor() }
        binding.btnCancel.setOnClickListener     { finish() }
        binding.ivPickGallery.setOnClickListener { imagePickerLauncher.launch("image/*") }
    }

    private fun setupSpecialtyChips() {
        val chips = listOf(
            binding.chipNoiTongQuat to "Nội tổng quát",
            binding.chipTimMach    to "Tim mạch",
            binding.chipTaiMuiHong to "Tai Mũi Họng",
            binding.chipNhiKhoa    to "Nhi khoa",
            binding.chipDaLieu     to "Da liễu",
            binding.chipThanKinh   to "Thần kinh",
            binding.chipXuongKhop  to "Xương khớp",
        )
        chips.forEach { (chip, value) ->
            chip.setOnClickListener {
                binding.etSpecialty.setText(value)
                // Cập nhật trạng thái checked
                chips.forEach { (c, _) -> c.isChecked = false }
                chip.isChecked = true
            }
        }
    }

    private fun fillForm(d: Doctor) {
        binding.etFullName.setText(d.fullName)
        binding.etSpecialty.setText(d.specialty)
        binding.etDateOfBirth.setText(d.dateOfBirth)
        binding.etStartDate.setText(d.startDate)
        binding.etPhone.setText(d.phone)
        binding.etEmail.setText(d.email)
        binding.etExperience.setText(d.experience.toString())

        when (d.gender) {
            "Nam" -> binding.rbMale.isChecked   = true
            "Nữ"  -> binding.rbFemale.isChecked = true
        }

        if (d.avatarPath.isNotEmpty()) {
            ImageUtils.loadAvatar(this, d.avatarPath, binding.ivAvatar)
        }

        // Highlight chip chuyên khoa nếu trùng
        listOf(
            binding.chipNoiTongQuat to "Nội tổng quát",
            binding.chipTimMach    to "Tim mạch",
            binding.chipTaiMuiHong to "Tai Mũi Họng",
            binding.chipNhiKhoa    to "Nhi khoa",
            binding.chipDaLieu     to "Da liễu",
            binding.chipThanKinh   to "Thần kinh",
            binding.chipXuongKhop  to "Xương khớp",
        ).forEach { (chip, value) -> chip.isChecked = value == d.specialty }
    }

    private fun showDatePicker(target: TextInputEditText) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d -> target.setText("%02d/%02d/%04d".format(d, m + 1, y)) },
            cal.get(Calendar.YEAR) - 35,
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveDoctor() {
        val name      = binding.etFullName.text.toString().trim()
        val specialty = binding.etSpecialty.text.toString().trim()
        val dob       = binding.etDateOfBirth.text.toString().trim()
        val startDate = binding.etStartDate.text.toString().trim()
        val phone     = binding.etPhone.text.toString().trim()
        val email     = binding.etEmail.text.toString().trim()
        val expStr    = binding.etExperience.text.toString().trim()
        val gender    = if (binding.rbFemale.isChecked) "Nữ" else "Nam"

        var hasError = false
        if (name.isEmpty()) {
            binding.tilFullName.error = "Vui lòng nhập họ tên"; hasError = true
        } else binding.tilFullName.error = null

        if (specialty.isEmpty()) {
            binding.tilSpecialty.error = "Vui lòng nhập chuyên khoa"; hasError = true
        } else binding.tilSpecialty.error = null

        if (dob.isNotEmpty() && !DateUtils.isValidDate(dob)) {
            binding.tilDateOfBirth.error = "Ngày sinh không hợp lệ"; hasError = true
        } else binding.tilDateOfBirth.error = null

        if (phone.isEmpty()) {
            binding.tilPhone.error = "Vui lòng nhập SĐT"; hasError = true
        } else if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilPhone.error = "SĐT không hợp lệ"; hasError = true
        } else binding.tilPhone.error = null

        if (email.isNotEmpty() && !ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.error = "Email không hợp lệ"; hasError = true
        } else binding.tilEmail.error = null

        if (hasError) return

        val experience  = expStr.toIntOrNull() ?: 0
        val avatarPath  = selectedImagePath ?: editDoctor?.avatarPath ?: ""

        lifecycleScope.launch {
            if (editDoctor != null) {
                repository.update(
                    editDoctor!!.copy(
                        fullName = name, specialty = specialty, gender = gender,
                        dateOfBirth = dob, startDate = startDate, phone = phone,
                        email = email, experience = experience, avatarPath = avatarPath
                    )
                )
                runOnUiThread { Toast.makeText(this@AddEditDoctorActivity, "Đã cập nhật", Toast.LENGTH_SHORT).show() }
            } else {
                repository.insert(
                    Doctor(
                        fullName = name, specialty = specialty, gender = gender,
                        dateOfBirth = dob, startDate = startDate, phone = phone,
                        email = email, experience = experience, avatarPath = avatarPath
                    )
                )
                runOnUiThread { Toast.makeText(this@AddEditDoctorActivity, "Đã thêm bác sĩ", Toast.LENGTH_SHORT).show() }
            }
            finish()
        }
    }
}
