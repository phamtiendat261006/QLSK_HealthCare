package com.example.qlsk.ui.doctor

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.R
import com.example.qlsk.data.model.Doctor
import com.example.qlsk.data.repository.DoctorRepository
import com.example.qlsk.databinding.ActivityDoctorListBinding
import kotlinx.coroutines.launch

class DoctorListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoctorListBinding
    private lateinit var repository: DoctorRepository
    private lateinit var adapter: DoctorAdapter

    private var allDoctors: List<Doctor> = emptyList()
    private var currentSpecialtyFilter = ""
    private var currentQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        repository = DoctorRepository((application as QLSKApplication).database.doctorDao())

        adapter = DoctorAdapter(
            onItemClick   = { startActivity(Intent(this, DoctorDetailActivity::class.java).putExtra("DOCTOR_ID", it.id)) },
            onEditClick   = { startActivity(Intent(this, AddEditDoctorActivity::class.java).putExtra("DOCTOR_ID", it.id)) },
            onDeleteClick = { confirmDelete(it) }
        )
        binding.recyclerView.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { binding.swipeRefresh.isRefreshing = false }

        // Search box
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) { currentQuery = s.toString(); applyFilter() }
        })

        // Nút lọc
        binding.btnFilterSpecialty.setOnClickListener { showSpecialtyFilter() }

        observeDoctors()
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.menu_doctor_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_add_doctor) {
            startActivity(Intent(this, AddEditDoctorActivity::class.java))
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun observeDoctors() {
        repository.allDoctors.observe(this) { list ->
            allDoctors = list
            applyFilter()
        }
    }

    private fun applyFilter() {
        var filtered = allDoctors
        if (currentSpecialtyFilter.isNotEmpty())
            filtered = filtered.filter { it.specialty == currentSpecialtyFilter }
        if (currentQuery.isNotBlank())
            filtered = filtered.filter {
                it.fullName.contains(currentQuery, ignoreCase = true) ||
                it.specialty.contains(currentQuery, ignoreCase = true) ||
                it.phone.contains(currentQuery)
            }
        adapter.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE

        // Cập nhật label "Đội ngũ (X/Y)"
        val filterActive = currentSpecialtyFilter.isNotEmpty() || currentQuery.isNotBlank()
        binding.tvTeamLabel.text = if (filterActive)
            "Đội ngũ (${filtered.size}/${allDoctors.size})"
        else
            "Đội ngũ (${allDoctors.size}/${allDoctors.size})"
    }

    private fun showSpecialtyFilter() {
        lifecycleScope.launch {
            val specialties = repository.getAllSpecialties()
            val items = listOf("Tất cả") + specialties
            runOnUiThread {
                AlertDialog.Builder(this@DoctorListActivity)
                    .setTitle("Lọc theo chuyên khoa")
                    .setItems(items.toTypedArray()) { _, i ->
                        currentSpecialtyFilter = if (i == 0) "" else specialties[i - 1]
                        applyFilter()
                    }.show()
            }
        }
    }

    private fun confirmDelete(doctor: Doctor) {
        AlertDialog.Builder(this)
            .setTitle("Xóa bác sĩ")
            .setMessage("Bạn có chắc muốn xóa \"${doctor.fullName}\"?")
            .setPositiveButton("Xóa") { _, _ -> lifecycleScope.launch { repository.delete(doctor) } }
            .setNegativeButton("Hủy", null).show()
    }
}
