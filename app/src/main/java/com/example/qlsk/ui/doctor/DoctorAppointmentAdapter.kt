package com.example.qlsk.ui.doctor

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
import com.example.qlsk.databinding.ItemDoctorAppointmentBinding

class DoctorAppointmentAdapter :
    ListAdapter<AppointmentWithDetails, DoctorAppointmentAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<AppointmentWithDetails>() {
            override fun areItemsTheSame(a: AppointmentWithDetails, b: AppointmentWithDetails) =
                a.appointment.id == b.appointment.id
            override fun areContentsTheSame(a: AppointmentWithDetails, b: AppointmentWithDetails) =
                a == b
        }
    }

    inner class VH(private val b: ItemDoctorAppointmentBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: AppointmentWithDetails) {
            val appt = item.appointment

            // Ngày giờ • Phòng
            val room = if (appt.room.isNotEmpty()) "  P.${appt.room}" else ""
            b.tvDateTime.text = "${appt.appointmentDate} • ${appt.appointmentTime}$room"

            // Badge trạng thái
            when (appt.status) {
                AppointmentStatus.WAITING -> {
                    b.tvStatus.text = appt.status.label
                    b.tvStatus.setBackgroundResource(R.drawable.bg_status_waiting)
                    b.tvStatus.setTextColor(Color.parseColor("#F57F17"))
                }
                AppointmentStatus.IN_PROGRESS -> {
                    b.tvStatus.text = appt.status.label
                    b.tvStatus.setBackgroundResource(R.drawable.bg_status_in_progress)
                    b.tvStatus.setTextColor(Color.parseColor("#1565C0"))
                }
                AppointmentStatus.DONE -> {
                    b.tvStatus.text = appt.status.label
                    b.tvStatus.setBackgroundResource(R.drawable.bg_status_done)
                    b.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
                }
            }

            // Bệnh nhân
            b.tvPatient.text = "Bệnh nhân: ${item.patient.fullName} (${item.patient.phone})"

            // Ghi chú
            if (appt.note.isNotEmpty()) {
                b.tvNote.visibility = View.VISIBLE
                b.tvNote.text = appt.note
            } else {
                b.tvNote.visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemDoctorAppointmentBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))
}
