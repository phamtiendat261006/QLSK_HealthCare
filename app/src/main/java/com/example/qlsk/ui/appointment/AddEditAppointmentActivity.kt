package com.example.qlsk.ui.appointment

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.data.model.Appointment
import com.example.qlsk.data.model.AppointmentStatus
import com.example.qlsk.data.model.Doctor
import com.example.qlsk.data.model.Patient
import com.example.qlsk.data.repository.AppointmentRepository
import com.example.qlsk.data.repository.DoctorRepository
import com.example.qlsk.data.repository.PatientRepository
import com.example.qlsk.databinding.ActivityAddEditAppointmentBinding
import kotlinx.coroutines.launch
import java.util.Calendar

class AddEditAppointmentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditAppointmentBinding
    private lateinit var appointmentRepo: AppointmentRepository
    private lateinit var patientRepo: PatientRepository
    private lateinit var doctorRepo: DoctorRepository

    private var patientList: List<Patient>    = emptyList()
    private var doctorList: List<Doctor>      = emptyList()
    private var editAppointment: Appointment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditAppointmentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = (application as QLSKApplication).database
        appointmentRepo = AppointmentRepository(db.appointmentDao())
        patientRepo     = PatientRepository(db.patientDao())
        doctorRepo      = DoctorRepository(db.doctorDao())

        val appointmentId = intent.getLongExtra("APPOINTMENT_ID", -1L)
        val isEdit        = appointmentId != -1L

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.title = if (isEdit) "Sửa lịch hẹn" else "Thêm lịch hẹn"

        loadDropdowns()

        binding.etDate.setOnClickListener    { showDatePicker() }
        binding.btnPickDate.setOnClickListener { showDatePicker() }
        binding.etTime.setOnClickListener    { showTimePicker() }
        binding.btnPickTime.setOnClickListener { showTimePicker() }
        binding.btnSave.setOnClickListener   { saveAppointment() }
        binding.btnCancel.setOnClickListener { finish() }

        if (isEdit) {
            lifecycleScope.launch {
                editAppointment = appointmentRepo.getById(appointmentId)
                runOnUiThread { editAppointment?.let { fillForm(it) } }
            }
        }
    }

    private fun loadDropdowns() {
        patientRepo.allPatients.observe(this) { list ->
            patientList = list
            // "Tên BN • SĐT"
            binding.spinnerPatient.adapter = ArrayAdapter(
                this, android.R.layout.simple_spinner_dropdown_item,
                list.map { "${it.fullName} • SĐT: ${it.phone}" }
            )
            editAppointment?.let { appt ->
                val idx = list.indexOfFirst { it.id == appt.patientId }
                if (idx >= 0) binding.spinnerPatient.setSelection(idx)
            }
        }
        doctorRepo.allDoctors.observe(this) { list ->
            doctorList = list
            // "ThS.BS Tên – Chuyên khoa (X năm KN)"
            binding.spinnerDoctor.adapter = ArrayAdapter(
                this, android.R.layout.simple_spinner_dropdown_item,
                list.map { "${it.fullName} – ${it.specialty} (${it.experience} năm KN)" }
            )
            editAppointment?.let { appt ->
                val idx = list.indexOfFirst { it.id == appt.doctorId }
                if (idx >= 0) binding.spinnerDoctor.setSelection(idx)
            }
        }
    }

    private fun fillForm(a: Appointment) {
        binding.etDate.setText(a.appointmentDate)
        binding.etTime.setText(a.appointmentTime)
        binding.etRoom.setText(a.room)
        binding.etNote.setText(a.note)
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d -> binding.etDate.setText("%02d/%02d/%04d".format(d, m + 1, y)) },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, h, min -> binding.etTime.setText("%02d:%02d".format(h, min)) },
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
        ).show()
    }

    private fun saveAppointment() {
        if (patientList.isEmpty() || doctorList.isEmpty()) {
            Toast.makeText(this, "Vui lòng thêm bệnh nhân và bác sĩ trước", Toast.LENGTH_SHORT).show(); return
        }

        val date = binding.etDate.text.toString().trim()
        val time = binding.etTime.text.toString().trim()
        var hasError = false
        if (date.isEmpty()) { binding.tilDate.error = "Chọn ngày khám"; hasError = true } else binding.tilDate.error = null
        if (time.isEmpty()) { binding.tilTime.error = "Chọn giờ khám";  hasError = true } else binding.tilTime.error = null
        if (hasError) return

        val patientId = patientList[binding.spinnerPatient.selectedItemPosition].id
        val doctorId  = doctorList[binding.spinnerDoctor.selectedItemPosition].id
        val room      = binding.etRoom.text.toString().trim()
        val note      = binding.etNote.text.toString().trim()
        val excludeId = editAppointment?.id ?: -1L

        lifecycleScope.launch {
            if (appointmentRepo.countConflicts(doctorId, date, time, room, excludeId) > 0) {
                runOnUiThread {
                    Toast.makeText(this@AddEditAppointmentActivity, "Bác sĩ đã có lịch khám vào giờ này tại phòng này!", Toast.LENGTH_LONG).show()
                }
                return@launch
            }
            if (editAppointment != null) {
                appointmentRepo.update(editAppointment!!.copy(
                    patientId = patientId, doctorId = doctorId,
                    appointmentDate = date, appointmentTime = time, room = room, note = note
                ))
                runOnUiThread { Toast.makeText(this@AddEditAppointmentActivity, "Đã cập nhật lịch khám", Toast.LENGTH_SHORT).show() }
            } else {
                appointmentRepo.insert(Appointment(
                    patientId = patientId, doctorId = doctorId,
                    appointmentDate = date, appointmentTime = time, room = room, note = note,
                    status = AppointmentStatus.WAITING
                ))
                runOnUiThread { Toast.makeText(this@AddEditAppointmentActivity, "Đã thêm lịch khám", Toast.LENGTH_SHORT).show() }
            }
            finish()
        }
    }
}
