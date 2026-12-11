package com.example.qlsk.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qlsk.data.model.Patient
import com.example.qlsk.databinding.ItemDashboardPatientBinding
import com.example.qlsk.utils.ImageUtils

/** Adapter hiển thị danh sách bệnh nhân dạng list trên trang chủ công khai */
class DashboardPatientAdapter(
    private val onClick: (Patient) -> Unit
) : ListAdapter<Patient, DashboardPatientAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Patient>() {
            override fun areItemsTheSame(a: Patient, b: Patient) = a.id == b.id
            override fun areContentsTheSame(a: Patient, b: Patient) = a == b
        }
    }

    inner class VH(private val b: ItemDashboardPatientBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(p: Patient) {
            b.tvName.text   = p.fullName
            // Hiển thị: "Nam • NS: 01/01/1990 • 0901234567"
            val info = buildString {
                append(p.gender)
                if (p.dateOfBirth.isNotEmpty()) append(" • NS: ${p.dateOfBirth}")
                if (p.phone.isNotEmpty()) append(" • ${p.phone}")
            }
            b.tvGender.text = info
            ImageUtils.loadAvatar(b.ivAvatar.context, p.avatarPath, b.ivAvatar)
            b.root.setOnClickListener { onClick(p) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemDashboardPatientBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))
}
