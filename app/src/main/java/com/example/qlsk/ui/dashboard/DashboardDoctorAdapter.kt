package com.example.qlsk.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qlsk.data.model.Doctor
import com.example.qlsk.databinding.ItemDashboardDoctorBinding
import com.example.qlsk.utils.ImageUtils

/** Adapter hiển thị danh sách bác sĩ theo chiều ngang trên trang chủ công khai */
class DashboardDoctorAdapter(
    private val onClick: (Doctor) -> Unit
) : ListAdapter<Doctor, DashboardDoctorAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Doctor>() {
            override fun areItemsTheSame(a: Doctor, b: Doctor) = a.id == b.id
            override fun areContentsTheSame(a: Doctor, b: Doctor) = a == b
        }
    }

    inner class VH(private val b: ItemDashboardDoctorBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(d: Doctor) {
            // Rút gọn title bác sĩ theo học hàm nếu có
            val title = when {
                d.experience >= 10 -> "ThS.BS"
                d.experience >= 5  -> "BS"
                else               -> "BS"
            }
            b.tvName.text       = "$title ${d.fullName}"
            b.tvSpecialty.text  = d.specialty
            b.tvExperience.text = "${d.experience} năm kinh nghiệm"
            ImageUtils.loadAvatar(b.ivAvatar.context, d.avatarPath, b.ivAvatar)
            b.root.setOnClickListener { onClick(d) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemDashboardDoctorBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))
}
