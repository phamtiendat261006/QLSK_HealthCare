package com.example.qlsk.ui.appointment

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qlsk.QLSKApplication
import com.example.qlsk.data.model.AppointmentStatus
import com.example.qlsk.data.model.AppointmentWithDetails
import com.example.qlsk.data.repository.AppointmentRepository
import com.example.qlsk.databinding.ActivityAppointmentListBinding
import com.example.qlsk.utils.DateUtils
import kotlinx.coroutines.launch

/** Màn hình danh sách lịch khám — lọc theo trạng thái và ngày hôm nay */
class AppointmentListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppointmentListBinding
    private lateinit var repository: AppointmentRepository
    private lateinit var adapter: AppointmentAdapter
    private var allItems: List<AppointmentWithDetails> = emptyList()
    private var currentStatusFilter: AppointmentStatus? = null  // null = tất cả
    private var currentDateFilter = ""                           // rỗng = tất cả ngày

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppointmentListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        supportActionBar?.title = "Lịch hẹn khám bệnh"

        repository = AppointmentRepository((application as QLSKApplication).database.appointmentDao())

        adapter = AppointmentAdapter(
            onItemClick   = { item -> showStatusDialog(item) },  // Bấm item → đổi trạng thái
            onEditClick   = { item -> startActivity(Intent(this, AddEditAppointmentActivity::class.java).putExtra("APPOINTMENT_ID", item.appointment.id)) },
            onDeleteClick = { item -> confirmDelete(item) }
        )
        binding.recyclerView.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { binding.swipeRefresh.isRefreshing = false }

        // Filter chip theo trạng thái
        binding.chipAll.setOnClickListener        { currentStatusFilter = null;                            applyFilter() }
        binding.chipWaiting.setOnClickListener    { currentStatusFilter = AppointmentStatus.WAITING;      applyFilter() }
        binding.chipInProgress.setOnClickListener { currentStatusFilter = AppointmentStatus.IN_PROGRESS;  applyFilter() }
        binding.chipDone.setOnClickListener       { currentStatusFilter = AppointmentStatus.DONE;         applyFilter() }

        // Toggle lọc hôm nay
        binding.btnFilterToday.setOnClickListener {
            currentDateFilter = if (currentDateFilter.isEmpty()) DateUtils.today() else ""
            binding.btnFilterToday.isSelected = currentDateFilter.isNotEmpty()
            applyFilter()
        }

        observeAppointments()
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(com.example.qlsk.R.menu.menu_appointment_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        if (item.itemId == com.example.qlsk.R.id.action_add_appointment) {
            startActivity(Intent(this, AddEditAppointmentActivity::class.java))
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun observeAppointments() {
        repository.allWithDetails.observe(this) { list ->
            allItems = list; applyFilter()
        }
    }

    private fun applyFilter() {
        var filtered = allItems
        currentStatusFilter?.let { s -> filtered = filtered.filter { it.appointment.status == s } }
        if (currentDateFilter.isNotEmpty())
            filtered = filtered.filter { it.appointment.appointmentDate == currentDateFilter }
        adapter.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.tvListLabel.text = "Danh sách (${filtered.size}/${allItems.size})"
    }

    /** Dialog chọn trạng thái mới cho lịch khám */
    private fun showStatusDialog(item: AppointmentWithDetails) {
        val statuses = AppointmentStatus.entries.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Cập nhật trạng thái")
            .setItems(statuses.map { it.label }.toTypedArray()) { _, i ->
                lifecycleScope.launch { repository.updateStatus(item.appointment.id, statuses[i]) }
            }
            .setNegativeButton("Hủy", null).show()
    }

    private fun confirmDelete(item: AppointmentWithDetails) {
        AlertDialog.Builder(this)
            .setTitle("Xóa lịch khám")
            .setMessage("Xóa lịch khám của \"${item.patient.fullName}\" ngày ${item.appointment.appointmentDate}?")
            .setPositiveButton("Xóa") { _, _ -> lifecycleScope.launch { repository.delete(item.appointment) } }
            .setNegativeButton("Hủy", null).show()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
