package com.example.qlsk.ui.appointment

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qlsk.R
import com.example.qlsk.data.model.AppointmentStatus
import com.example.qlsk.data.model.AppointmentWithDetails
import com.example.qlsk.databinding.ItemAppointmentBinding

class AppointmentAdapter(
    private val onItemClick:   (AppointmentWithDetails) -> Unit,
    private val onEditClick:   (AppointmentWithDetails) -> Unit,
    private val onDeleteClick: (AppointmentWithDetails) -> Unit,
    private val readOnly: Boolean = false
) : ListAdapter<AppointmentWithDetails, AppointmentAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<AppointmentWithDetails>() {
            override fun areItemsTheSame(a: AppointmentWithDetails, b: AppointmentWithDetails) =
                a.appointment.id == b.appointment.id
            override fun areContentsTheSame(a: AppointmentWithDetails, b: AppointmentWithDetails) =
                a == b
        }
    }

    inner class VH(private val b: ItemAppointmentBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: AppointmentWithDetails) {
            val appt = item.appointment

            // Giờ • Ngày
            b.tvDate.text = "${appt.appointmentTime} • ${appt.appointmentDate}"

            // Phòng
            if (appt.room.isNotEmpty()) {
                b.tvRoom.visibility = View.VISIBLE
                b.tvRoom.text = "P.${appt.room}"
            } else {
                b.tvRoom.visibility = View.GONE
            }

            // Badge trạng thái
            b.tvStatus.text = appt.status.label
            when (appt.status) {
                AppointmentStatus.WAITING -> {
                    b.tvStatus.setBackgroundResource(R.drawable.bg_status_waiting)
                    b.tvStatus.setTextColor(Color.parseColor("#F57F17"))
                }
                AppointmentStatus.IN_PROGRESS -> {
                    b.tvStatus.setBackgroundResource(R.drawable.bg_status_in_progress)
                    b.tvStatus.setTextColor(Color.parseColor("#1565C0"))
                }
                AppointmentStatus.DONE -> {
                    b.tvStatus.setBackgroundResource(R.drawable.bg_status_done)
                    b.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
                }
            }

            // Bệnh nhân
            b.tvPatient.text      = item.patient.fullName
            b.tvPatientPhone.text = "(${item.patient.phone})"

            // Bác sĩ + chuyên khoa
            b.tvDoctor.text = "${item.doctor.fullName} [${item.doctor.specialty}]"

            // Ghi chú
            if (appt.note.isNotEmpty()) {
                b.tvNote.visibility = View.VISIBLE
                b.tvNote.text = "Ghi chú: ${appt.note}"
            } else {
                b.tvNote.visibility = View.GONE
            }

            b.root.setOnClickListener { onItemClick(item) }

            if (readOnly) {
                b.btnEdit.visibility       = View.GONE
                b.btnDelete.visibility     = View.GONE
                b.dividerBtn.visibility    = View.GONE
            } else {
                b.btnEdit.visibility       = View.VISIBLE
                b.btnDelete.visibility     = View.VISIBLE
                b.dividerBtn.visibility    = View.VISIBLE
                b.btnEdit.setOnClickListener   { onEditClick(item) }
                b.btnDelete.setOnClickListener { onDeleteClick(item) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemAppointmentBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
