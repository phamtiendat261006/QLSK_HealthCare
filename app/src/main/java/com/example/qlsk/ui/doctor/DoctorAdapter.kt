package com.example.qlsk.ui.doctor

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qlsk.data.model.Doctor
import com.example.qlsk.databinding.ItemDoctorBinding
import com.example.qlsk.utils.ImageUtils

class DoctorAdapter(
    private val onItemClick:   (Doctor) -> Unit,
    private val onEditClick:   (Doctor) -> Unit,
    private val onDeleteClick: (Doctor) -> Unit
) : ListAdapter<Doctor, DoctorAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Doctor>() {
            override fun areItemsTheSame(a: Doctor, b: Doctor) = a.id == b.id
            override fun areContentsTheSame(a: Doctor, b: Doctor) = a == b
        }
    }

    inner class VH(private val b: ItemDoctorBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(d: Doctor) {
            b.tvName.text       = d.fullName
            b.tvSpecialty.text  = d.specialty
            b.tvExperience.text = "${d.experience} năm kinh nghiệm"
            b.tvPhone.text      = d.phone
            b.tvEmail.text      = d.email.ifEmpty { "—" }
            ImageUtils.loadAvatar(b.ivAvatar.context, d.avatarPath, b.ivAvatar)

            b.root.setOnClickListener    { onItemClick(d) }
            b.btnEdit.setOnClickListener   { onEditClick(d) }
            b.btnDelete.setOnClickListener { onDeleteClick(d) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemDoctorBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
