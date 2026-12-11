package com.example.qlsk.ui.medicalrecord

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
import com.example.qlsk.data.model.MedicalRecordWithDetails
import com.example.qlsk.data.repository.MedicalRecordRepository
import com.example.qlsk.databinding.ActivityMedicalRecordListBinding
import kotlinx.coroutines.launch

class MedicalRecordListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicalRecordListBinding
    private lateinit var repository: MedicalRecordRepository
    private lateinit var adapter: MedicalRecordAdapter
    private var allRecords: List<MedicalRecordWithDetails> = emptyList()
    private var currentQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedicalRecordListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        repository = MedicalRecordRepository((application as QLSKApplication).database.medicalRecordDao())

        adapter = MedicalRecordAdapter(
            onItemClick   = { startActivity(Intent(this, MedicalRecordDetailActivity::class.java).putExtra("RECORD_ID", it.record.id)) },
            onEditClick   = { startActivity(Intent(this, AddEditMedicalRecordActivity::class.java).putExtra("RECORD_ID", it.record.id)) },
            onDeleteClick = { confirmDelete(it) }
        )
        binding.recyclerView.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { binding.swipeRefresh.isRefreshing = false }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) = Unit
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) { currentQuery = s.toString(); applyFilter() }
        })

        repository.allWithDetails.observe(this) { list ->
            allRecords = list
            applyFilter()
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.menu_medical_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_add_record) {
            startActivity(Intent(this, AddEditMedicalRecordActivity::class.java))
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun applyFilter() {
        val filtered = if (currentQuery.isBlank()) allRecords
        else allRecords.filter {
            it.patient.fullName.contains(currentQuery, ignoreCase = true) ||
            it.record.diagnosis.contains(currentQuery, ignoreCase = true) ||
            it.record.symptoms.contains(currentQuery, ignoreCase = true)
        }
        adapter.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.tvListLabel.text = "Danh sách bệnh án (${filtered.size}/${allRecords.size})"
    }

    private fun confirmDelete(item: MedicalRecordWithDetails) {
        AlertDialog.Builder(this)
            .setTitle("Xóa hồ sơ bệnh án")
            .setMessage("Xóa hồ sơ của \"${item.patient.fullName}\"?")
            .setPositiveButton("Xóa") { _, _ ->
                lifecycleScope.launch { repository.delete(item.record) }
            }
            .setNegativeButton("Hủy", null).show()
    }
}
