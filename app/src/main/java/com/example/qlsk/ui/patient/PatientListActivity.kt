package com.example.qlsk.ui.patient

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
import com.example.qlsk.data.model.Patient
import com.example.qlsk.data.repository.PatientRepository
import com.example.qlsk.databinding.ActivityPatientListBinding
import kotlinx.coroutines.launch

class PatientListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPatientListBinding
    private lateinit var repository: PatientRepository
    private lateinit var adapter: PatientAdapter
    private var allPatients: List<Patient> = emptyList()
    private var currentQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPatientListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        repository = PatientRepository((application as QLSKApplication).database.patientDao())

        adapter = PatientAdapter(
            onItemClick   = { startActivity(Intent(this, PatientDetailActivity::class.java).putExtra("PATIENT_ID", it.id)) },
            onEditClick   = { startActivity(Intent(this, AddEditPatientActivity::class.java).putExtra("PATIENT_ID", it.id)) },
            onDeleteClick = { confirmDelete(it) }
        )
        binding.recyclerView.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { binding.swipeRefresh.isRefreshing = false }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) = Unit
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) { currentQuery = s.toString(); applyFilter() }
        })

        observePatients()
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.menu_patient_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_add_patient) {
            startActivity(Intent(this, AddEditPatientActivity::class.java))
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun observePatients() {
        repository.allPatients.observe(this) { list ->
            allPatients = list
            applyFilter()
        }
    }

    private fun applyFilter() {
        val filtered = if (currentQuery.isBlank()) allPatients
        else allPatients.filter {
            it.fullName.contains(currentQuery, ignoreCase = true) || it.phone.contains(currentQuery)
        }
        adapter.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.tvListLabel.text = "Danh sách (${filtered.size}/${allPatients.size})"
    }

    private fun confirmDelete(patient: Patient) {
        AlertDialog.Builder(this)
            .setTitle("Xóa bệnh nhân")
            .setMessage("Bạn có chắc muốn xóa \"${patient.fullName}\"?\nCác lịch khám liên quan cũng sẽ bị xóa.")
            .setPositiveButton("Xóa") { _, _ -> lifecycleScope.launch { repository.delete(patient) } }
            .setNegativeButton("Hủy", null).show()
    }
}
