package com.example.qlsk.ui.doctor

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qlsk.QLSKApplication
import com.example.qlsk.R
import com.example.qlsk.data.repository.AppointmentRepository
import com.example.qlsk.data.repository.DoctorRepository
import com.example.qlsk.databinding.ActivityDoctorDetailBinding
import com.example.qlsk.utils.ImageUtils
import kotlinx.coroutines.launch

class DoctorDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoctorDetailBinding
    private lateinit var doctorRepo: DoctorRepository
    private lateinit var appointmentRepo: AppointmentRepository
    private lateinit var appointmentAdapter: DoctorAppointmentAdapter
    private var doctorId: Long = -1L
    private var readOnly: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        doctorId = intent.getLongExtra("DOCTOR_ID", -1L)
        readOnly = intent.getBooleanExtra("READ_ONLY", false)
        if (doctorId == -1L) { finish(); return }

        val db = (application as QLSKApplication).database
        doctorRepo      = DoctorRepository(db.doctorDao())
        appointmentRepo = AppointmentRepository(db.appointmentDao())

        setupAppointmentList()
        loadDoctor()
        observeAppointments()
    }

    private fun setupAppointmentList() {
        appointmentAdapter = DoctorAppointmentAdapter()
        binding.rvAppointments.adapter = appointmentAdapter
        binding.rvAppointments.layoutManager = LinearLayoutManager(this)
        binding.rvAppointments.addItemDecoration(
            DividerItemDecoration(this, LinearLayoutManager.VERTICAL).also { div ->
                getDrawable(R.drawable.divider_patient)?.let { div.setDrawable(it) }
            }
        )
    }

    private fun loadDoctor() {
        lifecycleScope.launch {
            val doctor = doctorRepo.getById(doctorId) ?: return@launch
            runOnUiThread {
                binding.tvName.text       = "BS ${doctor.fullName}"
                binding.tvSpecialty.text  = doctor.specialty
                binding.tvExperience.text = "${doctor.experience} năm kinh nghiệm chuyên khoa"
                binding.tvPhone.text      = doctor.phone
                binding.tvEmail.text      = doctor.email.ifEmpty { "—" }
                binding.tvDob.text        = "Ngày sinh: ${doctor.dateOfBirth.ifEmpty { "—" }}"
                binding.tvStartDate.text  = "Công tác từ ${doctor.startDate.ifEmpty { "—" }}"
                ImageUtils.loadAvatar(this@DoctorDetailActivity, doctor.avatarPath, binding.ivAvatar)

                if (readOnly) {
                    binding.bannerReadOnly.visibility = View.VISIBLE
                    binding.btnEdit.visibility        = View.GONE
                } else {
                    binding.bannerReadOnly.visibility = View.GONE
                    binding.btnEdit.visibility        = View.VISIBLE
                    binding.btnEdit.setOnClickListener {
                        startActivity(
                            Intent(this@DoctorDetailActivity, AddEditDoctorActivity::class.java)
                                .putExtra("DOCTOR_ID", doctorId)
                        )
                    }
                }
            }
        }
    }

    private fun observeAppointments() {
        appointmentRepo.getByDoctor(doctorId).observe(this) { list ->
            appointmentAdapter.submitList(list)
            val count = list.size
            binding.tvAppointmentHeader.text = "LỊCH KHÁM PHỤ TRÁCH ($count)"
            binding.tvNoAppointments.visibility = if (count == 0) View.VISIBLE else View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        loadDoctor()
    }
}
